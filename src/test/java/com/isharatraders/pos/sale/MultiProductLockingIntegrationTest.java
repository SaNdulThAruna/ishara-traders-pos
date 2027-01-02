package com.isharatraders.pos.sale;

import com.isharatraders.pos.sale.dto.SaleItemResponse;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class MultiProductLockingIntegrationTest extends FifoCheckoutSupport {

    private UUID firstLock(UUID a, UUID b) {
        return a.toString().compareTo(b.toString()) < 0 ? a : b;
    }

    @Test
    void oppositeScanOrdersPreserveBothReceiptsAndInventory() throws Exception {
        var rice = product("Rice");
        var sugar = product("Sugar");
        batch(rice, "0.500", "300", 0);
        batch(sugar, "1.875", "285.75", 0);
        var results = compete(firstLock(rice, sugar),
                cash("A", line(rice,"0.200"), line(sugar,"0.625")),
                cash("B", line(sugar,"0.625"), line(rice,"0.200")));
        var a = results.getFirst().success();
        var b = results.getLast().success();
        assertNotEquals(a.id(), b.id());
        assertEquals(List.of(rice,sugar), a.items().stream().map(SaleItemResponse::productId).toList());
        assertEquals(List.of(sugar,rice), b.items().stream().map(SaleItemResponse::productId).toList());
        for (var sale : List.of(a,b)) {
            decimal("272.25", sale.totalAmount());
            decimal("4727.75", sale.changeAmount());
            for (var item : sale.items()) {
                decimal(item.productId().equals(rice) ? "60" : "178.59375", item.totalCost());
            }
            assertEquals(2, count("""
                    SELECT COUNT(DISTINCT product_id) FROM stock_movements
                    WHERE reference_id=? AND reference_type='SALE' AND movement_type='STOCK_OUT'
                    """, sale.id()));
        }
        stock(rice, "0.100");
        stock(sugar, "0.625");
        committed(2, 4, 4, "477.18750");
    }

    @Test
    void scarceProductRollsBackTheEntireLosingBasket() throws Exception {
        var rice = product("Rice");
        var sugar = product("Sugar");
        batch(rice, "5", "280", 0);
        batch(sugar, "1", "220", 0);
        var winner = oneWinner(compete(firstLock(rice,sugar),
                cash("A", line(rice,"2"), line(sugar,"1")),
                cash("B", line(sugar,"1"), line(rice,"2"))));
        decimal("990", winner.totalAmount());
        stock(rice, "3");
        stock(sugar, "0");
        committed(1, 2, 2, "780");
    }

    @Test
    void duplicateAndReversedLinesShareTheSameInventoryRow() throws Exception {
        var rice = product("Rice");
        var sugar = product("Sugar");
        batch(rice, "4", "280", 0);
        batch(sugar, "2", "220", 0);
        var results = compete(firstLock(rice,sugar),
                cash("A", line(rice,"1"), line(sugar,"1"), line(rice,"1")),
                cash("B", line(sugar,"1"), line(rice,"2")));
        assertEquals(3, results.getFirst().success().items().size());
        assertEquals(2, results.getLast().success().items().size());
        stock(rice, "0");
        stock(sugar, "0");
        committed(2, 5, 5, "1560");
    }
}
