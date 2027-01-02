package com.isharatraders.pos.sale;

import com.isharatraders.pos.sale.dto.CreateSaleRequest;
import com.isharatraders.pos.sale.dto.SaleItemRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

class SaleTransactionRollbackIntegrationTest extends FifoCheckoutSupport {

    @Test
    void rejectsInsufficientAggregateStock() {
        var rice = product("Rice");
        var id = batch(rice, "3.500", "300", 0);
        reject(cash("short", line(rice, "4")), "insufficient stock");
        stock(rice, "3.5");
        remaining(id, "3.5");
    }

    @Test
    void rollsBackDuplicateLineAfterFirstDeduction() {
        var rice = product("Rice");
        var id = batch(rice, "4.875", "285.75", 0);
        reject(cash("duplicate", line(rice, "3"), line(rice, "2")), "insufficient stock");
        stock(rice, "4.875");
        remaining(id, "4.875");
    }

    @Test
    void secondProductFailureRestoresBothFirstProductBatches() {
        var rice = product("Rice");
        var sugar = product("Sugar");
        var first = batch(rice, "1.500", "300", 0);
        var second = batch(rice, "5", "285.75", 1);
        var third = batch(sugar, "1", "220", 0);
        reject(cash("late failure", line(rice, "1.625"), line(sugar, "2")), "insufficient stock");
        stock(rice, "6.5");
        stock(sugar, "1");
        remaining(first, "1.500");
        remaining(second, "5");
        remaining(third, "1");
    }

    @Test
    void rollsBackWhenAggregateStockExceedsAvailableBatches() {
        var rice = product("Rice");
        var first = batch(rice, "1", "280", 0);
        var second = batch(rice, "2", "300", 1);
        // Intentionally inconsistent fixture forces the batch shortage path.
        db.update("UPDATE inventories SET quantity=4 WHERE branch_id=? AND product_id=?",
                shop.branchId(), rice);
        reject(cash("batch shortage", line(rice, "3.500")), "insufficient batch stock");
        decimal("4", fixtures.getInventoryQuantity(shop, rice));
        remaining(first, "1");
        remaining(second, "2");
    }

    @Test
    void restoresCustomerBalanceAfterFailedCreditSale() {
        UUID customer = UUID.randomUUID();
        db.update("""
                INSERT INTO customers (id, business_id, customer_code, name, credit_enabled,
                    credit_limit, outstanding_balance)
                VALUES (?, ?, 'TEST-01', 'Credit test', TRUE, 5000, 125)
                """, customer, shop.businessId());
        var rice = product("Rice");
        var id = batch(rice, "2", "280", 0);
        var request = new CreateSaleRequest(shop.branchId(), customer, "CREDIT",
                BigDecimal.ZERO, BigDecimal.ZERO, "credit rollback",
                List.of(line(rice, "1"), line(rice, "2")));
        reject(request, "insufficient stock");
        decimal("125", db.queryForObject("SELECT outstanding_balance FROM customers WHERE id=?",
                BigDecimal.class, customer));
        stock(rice, "2");
        remaining(id, "2");
    }

    @Test
    void rejectsItemDiscountAboveLineValue() {
        var rice = product("Rice");
        batch(rice, "2", "280", 0);
        reject(cash("item discount", new SaleItemRequest(rice, BigDecimal.ONE,
                new BigDecimal("330.01"))), "item discount");
        stock(rice, "2");
    }

    @Test
    void rejectsCombinedDiscountAboveSubtotal() {
        var rice = product("Rice");
        batch(rice, "2", "280", 0);
        reject(new CreateSaleRequest(shop.branchId(), null, "CASH", BigDecimal.TEN,
                new BigDecimal("320.01"), "discount",
                List.of(new SaleItemRequest(rice, BigDecimal.ONE, BigDecimal.TEN))),
                "total discount");
        stock(rice, "2");
    }

    @Test
    void successfulRetryAfterRollbackCreatesOnlyOneSale() {
        var rice = product("Rice");
        var id = batch(rice, "2", "280", 0);
        reject(cash("reject", line(rice, "1"), line(rice, "2")), "insufficient stock");
        var result = sales.createSale(shop.businessId(), cash("retry", line(rice, "2")));
        decimal("660", result.totalAmount());
        stock(rice, "0");
        remaining(id, "0");
        committed(1, 1, 1, "560");
    }
}
