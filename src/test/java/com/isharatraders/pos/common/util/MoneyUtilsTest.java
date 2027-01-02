package com.isharatraders.pos.common.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class MoneyUtilsTest {

    @Test
    @DisplayName("Should round monetary amount up using HALF_UP")
    void shouldRoundMoneyUp() {

        BigDecimal result = MoneyUtils.roundMoney(
                new BigDecimal("100.125")
        );

        assertEquals(new BigDecimal("100.13"), result);
    }

    @Test
    @DisplayName("Should round monetary amount down")
    void shouldRoundMoneyDown() {

        BigDecimal result = MoneyUtils.roundMoney(
                new BigDecimal("100.124")
        );

        assertEquals(new BigDecimal("100.12"), result);
    }

    @Test
    @DisplayName("Should preserve two decimal monetary values")
    void shouldPreserveTwoDecimalAmount() {

        BigDecimal result = MoneyUtils.roundMoney(
                new BigDecimal("250.75")
        );

        assertEquals(new BigDecimal("250.75"), result);
    }

    @Test
    @DisplayName("Should convert whole numbers to two decimal places")
    void shouldConvertWholeNumberToTwoDecimals() {

        BigDecimal result = MoneyUtils.roundMoney(
                new BigDecimal("500")
        );

        assertEquals(new BigDecimal("500.00"), result);
        assertEquals(2, result.scale());
    }

    @Test
    @DisplayName("Should calculate decimal quantity line amount")
    void shouldCalculateDecimalQuantityLineAmount() {

        BigDecimal result = MoneyUtils.calculateLineAmount(
                new BigDecimal("325.75"),
                new BigDecimal("0.125")
        );

        assertEquals(new BigDecimal("40.72"), result);
    }

    @Test
    @DisplayName("Should calculate whole quantity line amount")
    void shouldCalculateWholeQuantityLineAmount() {

        BigDecimal result = MoneyUtils.calculateLineAmount(
                new BigDecimal("330.00"),
                new BigDecimal("12.000")
        );

        assertEquals(new BigDecimal("3960.00"), result);
    }

    @Test
    @DisplayName("Should calculate zero cost line amount")
    void shouldCalculateZeroCostLineAmount() {

        BigDecimal result = MoneyUtils.calculateLineAmount(
                BigDecimal.ZERO,
                new BigDecimal("5.000")
        );

        assertEquals(new BigDecimal("0.00"), result);
    }

    @Test
    @DisplayName("Should calculate weighted average FIFO cost")
    void shouldCalculateWeightedAverageUnitCost() {

        BigDecimal result = MoneyUtils.calculateAverageUnitCost(
                new BigDecimal("3390.00000"),
                new BigDecimal("12.000")
        );

        assertEquals(new BigDecimal("282.50"), result);
    }

    @Test
    @DisplayName("Should round fractional average FIFO cost")
    void shouldRoundFractionalAverageUnitCost() {

        BigDecimal result = MoneyUtils.calculateAverageUnitCost(
                new BigDecimal("485.71875"),
                new BigDecimal("1.625")
        );

        assertEquals(new BigDecimal("298.90"), result);
    }

    @Test
    @DisplayName("Should support zero total FIFO cost")
    void shouldSupportZeroTotalCost() {

        BigDecimal result = MoneyUtils.calculateAverageUnitCost(
                BigDecimal.ZERO,
                new BigDecimal("5.000")
        );

        assertEquals(new BigDecimal("0.00"), result);
    }

    @Test
    @DisplayName("Should reject zero quantity for average cost")
    void shouldRejectZeroQuantity() {

        assertThrows(
                IllegalArgumentException.class,
                () -> MoneyUtils.calculateAverageUnitCost(
                        new BigDecimal("100.00"),
                        BigDecimal.ZERO
                )
        );
    }

    @Test
    @DisplayName("Should reject negative quantity for average cost")
    void shouldRejectNegativeQuantity() {

        assertThrows(
                IllegalArgumentException.class,
                () -> MoneyUtils.calculateAverageUnitCost(
                        new BigDecimal("100.00"),
                        new BigDecimal("-1.000")
                )
        );
    }

    @Test
    @DisplayName("Should reject null monetary amount")
    void shouldRejectNullAmount() {

        assertThrows(
                NullPointerException.class,
                () -> MoneyUtils.roundMoney(null)
        );
    }

    @Test
    @DisplayName("Should reject null unit price")
    void shouldRejectNullUnitPrice() {

        assertThrows(
                NullPointerException.class,
                () -> MoneyUtils.calculateLineAmount(
                        null,
                        BigDecimal.ONE
                )
        );
    }

    @Test
    @DisplayName("Should reject null quantity")
    void shouldRejectNullQuantity() {

        assertThrows(
                NullPointerException.class,
                () -> MoneyUtils.calculateLineAmount(
                        new BigDecimal("100.00"),
                        null
                )
        );
    }

    @Test
    @DisplayName("Should calculate subtotal from individually rounded lines")
    void shouldCalculateSubtotalFromRoundedLines() {

        BigDecimal unitPrice = new BigDecimal("325.75");
        BigDecimal quantity = new BigDecimal("0.125");

        BigDecimal lineOne =
                MoneyUtils.calculateLineAmount(unitPrice, quantity);

        BigDecimal lineTwo =
                MoneyUtils.calculateLineAmount(unitPrice, quantity);

        BigDecimal lineThree =
                MoneyUtils.calculateLineAmount(unitPrice, quantity);

        BigDecimal subtotal =
                lineOne.add(lineTwo).add(lineThree);

        assertEquals(new BigDecimal("122.16"), subtotal);
    }

    @Test
    @DisplayName("Should maintain two decimal places for monetary zero")
    void shouldMaintainMonetaryZeroScale() {

        assertEquals(new BigDecimal("0.00"), MoneyUtils.ZERO);
        assertEquals(2, MoneyUtils.ZERO.scale());
    }
}