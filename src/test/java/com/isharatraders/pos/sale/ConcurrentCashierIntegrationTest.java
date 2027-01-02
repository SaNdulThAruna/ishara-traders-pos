package com.isharatraders.pos.sale;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ConcurrentCashierIntegrationTest extends FifoCheckoutSupport {

    @Test
    void onlyOneCashierCanBuyTheLastThreeKilos() throws Exception {
        var rice = product("Rice");
        var id = batch(rice, "4.875", "285.75", 0);
        var winner = oneWinner(compete(rice, cash("A", line(rice,"3")), cash("B", line(rice,"3"))));
        decimal("990", winner.totalAmount());
        decimal("857.25", winner.items().getFirst().totalCost());
        stock(rice, "1.875");
        remaining(id, "1.875");
        committed(1, 1, 1, "857.25");
        assertEquals(1, count("""
                SELECT COUNT(*) FROM stock_movements WHERE reference_id=? AND reference_type='SALE'
                  AND movement_type='STOCK_OUT' AND product_id=? AND quantity=3
                  AND quantity_before=4.875 AND quantity_after=1.875
                """, winner.id(), rice));
    }

    @Test
    void bothCashiersCanBuyExactlyTheAvailableStock() throws Exception {
        var rice = product("Rice");
        batch(rice, "4", "280", 0);
        var results = compete(rice, cash("A", line(rice,"2")), cash("B", line(rice,"2")));
        assertNotEquals(results.getFirst().success().id(), results.getLast().success().id());
        stock(rice, "0");
        committed(2, 2, 2, "1120");
        assertEquals(2, count("""
                SELECT COUNT(DISTINCT quantity_before) FROM stock_movements
                WHERE product_id=? AND quantity_before IN (4,2) AND quantity=2
                  AND quantity_after=quantity_before-2
                """, rice));
    }

    @Test
    void competingSalesShareOldestBatchWithoutDoubleCountingIt() throws Exception {
        var rice = product("Rice");
        var old = batch(rice, "1.500", "300", 0);
        var recent = batch(rice, "5", "285.75", 1);
        var results = compete(rice, cash("A", line(rice,"1")), cash("B", line(rice,"1")));
        var costs = results.stream().map(Outcome::success)
                .map(s -> s.items().getFirst().totalCost()).sorted().toList();
        decimal("292.875", costs.getFirst());
        decimal("300", costs.getLast());
        remaining(old, "0");
        remaining(recent, "4.5");
        stock(rice, "4.5");
        committed(2, 2, 3, "592.875");
    }

    @Test
    void competingFractionalSalesCannotOversell() throws Exception {
        var rice = product("Rice");
        batch(rice, "0.200", "285.75", 0);
        var winner = oneWinner(compete(rice, cash("A", line(rice,"0.125")),
                cash("B", line(rice,"0.125"))));
        decimal("41.25", winner.totalAmount());
        stock(rice, "0.075");
        committed(1, 1, 1, "35.71875");
    }
}
