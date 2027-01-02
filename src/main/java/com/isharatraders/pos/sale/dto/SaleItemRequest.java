package com.isharatraders.pos.sale.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record SaleItemRequest(

        @NotNull(message = "Product ID is required")
        UUID productId,

        @NotNull(message = "Quantity is required")
        @DecimalMin(
                value = "0.001",
                message = "Quantity must be greater than zero"
        )
        @Digits(
                integer = 9,
                fraction = 3,
                message = "Quantity must have at most 9 integer digits and 3 decimal places"
        )
        BigDecimal quantity,

        @DecimalMin(
                value = "0.00",
                message = "Discount amount cannot be negative"
        )
        @Digits(
                integer = 10,
                fraction = 2,
                message = "Discount amount must have at most 10 integer digits and 2 decimal places"
        )
        BigDecimal discountAmount

) {
}