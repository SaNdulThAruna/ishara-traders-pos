package com.isharatraders.pos.sale;

import com.isharatraders.pos.common.exception.BusinessException;
import com.isharatraders.pos.config.PostgresTestContainerConfig;
import com.isharatraders.pos.fixture.InventoryTestFixtures;
import com.isharatraders.pos.fixture.InventoryTestFixtures.TestShop;
import com.isharatraders.pos.sale.dto.CreateSaleRequest;
import com.isharatraders.pos.sale.dto.SaleItemRequest;
import com.isharatraders.pos.sale.dto.SaleResponse;
import com.isharatraders.pos.sale.service.SaleService;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(PostgresTestContainerConfig.class)
abstract class FifoCheckoutSupport {
    // Deliberately no test-level @Transactional. Workers must see committed fixtures.
    @Autowired JdbcTemplate db;
    @Autowired SaleService sales;
    @Autowired PlatformTransactionManager manager;
    @Autowired PostgreSQLContainer container;

    InventoryTestFixtures fixtures;
    TestShop shop;
    static final OffsetDateTime FIRST = OffsetDateTime.parse("2027-01-01T08:00:00+05:30");

    @BeforeEach
    void freshShop() throws Exception {
        assertTrue(container.isRunning());
        try (var connection = db.getDataSource().getConnection()) {
            assertEquals(container.getJdbcUrl().split("[?]")[0],
                    connection.getMetaData().getURL().split("[?]")[0]);
        }
        fixtures = new InventoryTestFixtures(db);
        shop = fixtures.createShop();
    }

    UUID product(String name) {
        return fixtures.createProduct(shop, name);
    }

    UUID batch(UUID product, String quantity, String cost, int day) {
        return fixtures.createBatch(shop, product, quantity, cost, FIRST.plusDays(day));
    }

    SaleItemRequest line(UUID product, String quantity) {
        return new SaleItemRequest(product, new BigDecimal(quantity), BigDecimal.ZERO);
    }

    CreateSaleRequest cash(String label, SaleItemRequest... items) {
        return new CreateSaleRequest(shop.branchId(), null, "CASH", new BigDecimal("5000.00"),
                BigDecimal.ZERO, label, List.of(items));
    }

    void decimal(String expected, BigDecimal actual) {
        assertNotNull(actual);
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                () -> "Expected " + expected + ", got " + actual);
    }

    void stock(UUID product, String expected) {
        decimal(expected, fixtures.getInventoryQuantity(shop, product));
        decimal(expected, db.queryForObject("""
                SELECT COALESCE(SUM(remaining_quantity), 0) FROM inventory_batches
                WHERE branch_id = ? AND product_id = ?
                """, BigDecimal.class, shop.branchId(), product));
    }

    void remaining(UUID batch, String expected) {
        decimal(expected, fixtures.getBatchRemainingQuantity(batch));
    }

    int count(String sql, Object... args) {
        return db.queryForObject(sql, Integer.class, args);
    }

    void committed(int expectedSales, int expectedLines, int expectedAllocations, String cost) {
        UUID branch = shop.branchId();
        assertEquals(expectedSales, count("SELECT COUNT(*) FROM sales WHERE branch_id = ?", branch));
        assertEquals(expectedLines, count("""
                SELECT COUNT(*) FROM sale_items i JOIN sales s ON s.id = i.sale_id
                WHERE s.branch_id = ?
                """, branch));
        assertEquals(expectedLines, count("SELECT COUNT(*) FROM stock_movements WHERE branch_id = ?", branch));
        assertEquals(expectedAllocations, count("""
                SELECT COUNT(*) FROM sale_item_batches a
                JOIN inventory_batches b ON b.id = a.inventory_batch_id WHERE b.branch_id = ?
                """, branch));
        decimal(cost, db.queryForObject("""
                SELECT COALESCE(SUM(a.total_cost), 0) FROM sale_item_batches a
                JOIN inventory_batches b ON b.id = a.inventory_batch_id WHERE b.branch_id = ?
                """, BigDecimal.class, branch));
        assertEquals(0, count("""
                SELECT COUNT(*) FROM sale_items i JOIN sales s ON s.id = i.sale_id
                WHERE s.branch_id = ? AND (
                   i.quantity IS DISTINCT FROM (SELECT SUM(a.quantity) FROM sale_item_batches a WHERE a.sale_item_id=i.id)
                   OR i.total_cost IS NULL
                   OR i.total_cost IS DISTINCT FROM (SELECT SUM(a.total_cost) FROM sale_item_batches a WHERE a.sale_item_id=i.id)
                )
                """, branch), "Sale item does not reconcile with its allocations");
        assertEquals(0, count("""
                SELECT COUNT(*) FROM sale_item_batches a
                JOIN inventory_batches b ON b.id=a.inventory_batch_id
                JOIN sale_items i ON i.id=a.sale_item_id JOIN sales s ON s.id=i.sale_id
                WHERE s.branch_id=? AND (b.branch_id<>s.branch_id OR b.product_id<>i.product_id
                    OR b.business_id<>s.business_id OR b.unit_cost<>a.unit_cost)
                """, branch), "Wrong allocation source or cost");
    }

    void reject(CreateSaleRequest request, String reason) {
        BusinessException error = assertThrows(BusinessException.class,
                () -> sales.createSale(shop.businessId(), request));
        assertTrue(error.getMessage().toLowerCase(java.util.Locale.ROOT).contains(reason),
                error::getMessage);
        committed(0, 0, 0, "0");
    }

    record Outcome(SaleResponse sale, BusinessException error) {
        SaleResponse success() {
            if (error != null) throw new AssertionError("Checkout was rejected", error);
            assertNotNull(sale);
            assertEquals("COMPLETED", sale.status());
            return sale;
        }
    }

    private Outcome checkout(CreateSaleRequest request, BlockingQueue<Integer> pids) {
        try {
            SaleResponse result = new TransactionTemplate(manager).execute(status -> {
                db.execute("SET LOCAL lock_timeout = '20s'");
                pids.add(db.queryForObject("SELECT pg_backend_pid()", Integer.class));
                return sales.createSale(shop.businessId(), request);
            });
            return new Outcome(result, null);
        } catch (BusinessException ex) {
            // Catch outside execute so rollback completes before assertions.
            return new Outcome(null, ex);
        }
    }

    // Hold the first inventory row until PostgreSQL reports BOTH cashiers blocked.
    // This avoids relying on thread timing or equal application timestamps.
    List<Outcome> compete(UUID gateProduct, CreateSaleRequest a, CreateSaleRequest b) throws Exception {
        var pool = Executors.newFixedThreadPool(2);
        var pids = new LinkedBlockingQueue<Integer>();
        var tasks = new java.util.ArrayList<Future<Outcome>>();
        try {
            new TransactionTemplate(manager).executeWithoutResult(status -> {
                db.queryForObject("""
                        SELECT id FROM inventories WHERE branch_id=? AND product_id=? FOR UPDATE
                        """, UUID.class, shop.branchId(), gateProduct);
                tasks.add(pool.submit(() -> checkout(a, pids)));
                tasks.add(pool.submit(() -> checkout(b, pids)));
                try {
                    Integer first = pids.poll(5, TimeUnit.SECONDS);
                    Integer second = pids.poll(5, TimeUnit.SECONDS);
                    assertNotNull(first, "First worker did not start");
                    assertNotNull(second, "Second worker did not start. Check the connection pool.");
                    assertNotEquals(first, second);
                    long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(8);
                    while (System.nanoTime() < deadline) {
                        Boolean blocked = db.queryForObject("""
                                SELECT cardinality(pg_blocking_pids(?)) > 0
                                   AND cardinality(pg_blocking_pids(?)) > 0
                                """, Boolean.class, first, second);
                        if (Boolean.TRUE.equals(blocked)) return;
                        for (var task : tasks) {
                            if (task.isDone()) throw new AssertionError("Premature result: " + task.get());
                        }
                        Thread.sleep(25);
                    }
                    fail("PostgreSQL did not confirm both workers were waiting on locks");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new AssertionError(e);
                } catch (ExecutionException e) {
                    throw new AssertionError(e.getCause());
                }
            }); // Coordinator commits and releases the gate before waiting on futures.
            return List.of(tasks.get(0).get(30, TimeUnit.SECONDS), tasks.get(1).get(30, TimeUnit.SECONDS));
        } finally {
            pool.shutdownNow();
            assertTrue(pool.awaitTermination(25, TimeUnit.SECONDS), "Cashier workers did not finish");
        }
    }

    SaleResponse oneWinner(List<Outcome> results) {
        var winners = results.stream().filter(o -> o.error() == null).toList();
        assertEquals(1, winners.size(), results::toString);
        BusinessException error = results.stream().map(Outcome::error)
                .filter(java.util.Objects::nonNull).findFirst().orElseThrow();
        assertTrue(error.getMessage().startsWith("Insufficient stock"), error::getMessage);
        return winners.getFirst().success();
    }
}
