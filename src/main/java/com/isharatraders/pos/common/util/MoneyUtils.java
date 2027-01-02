package com.isharatraders.pos.common.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class MoneyUtils {

    public static final int MONEY_SCALE = 2;

    public static final int QUANTITY_SCALE = 3;

    public static final int COST_SCALE = 5;

    public static final RoundingMode ROUNDING_MODE =
            RoundingMode.HALF_UP;

    public static final BigDecimal ZERO =
            BigDecimal.ZERO.setScale(MONEY_SCALE);

    private MoneyUtils() {
    }

    public static BigDecimal roundMoney(BigDecimal amount) {

        Objects.requireNonNull(amount, "Amount cannot be null");

        return amount.setScale(
                MONEY_SCALE,
                ROUNDING_MODE
        );
    }

    public static BigDecimal calculateLineAmount(
            BigDecimal unitPrice,
            BigDecimal quantity
    ) {

        Objects.requireNonNull(
                unitPrice,
                "Unit price cannot be null"
        );

        Objects.requireNonNull(
                quantity,
                "Quantity cannot be null"
        );

        return roundMoney(
                unitPrice.multiply(quantity)
        );
    }

    public static BigDecimal calculateAverageUnitCost(
            BigDecimal totalCost,
            BigDecimal quantity
    ) {

        Objects.requireNonNull(
                totalCost,
                "Total cost cannot be null"
        );

        Objects.requireNonNull(
                quantity,
                "Quantity cannot be null"
        );

        if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        return totalCost.divide(
                quantity,
                MONEY_SCALE,
                ROUNDING_MODE
        );
    }
}