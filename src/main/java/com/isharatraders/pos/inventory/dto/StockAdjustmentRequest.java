package com.isharatraders.pos.inventory.dto;

import com.isharatraders.pos.inventory.entity.StockAdjustmentDirection;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record StockAdjustmentRequest(

        @NotNull(message = "Product ID is required")
        UUID productId,

        @NotNull(message = "Adjustment direction is required")
        StockAdjustmentDirection direction,

        @NotNull(message = "Adjustment quantity is required")
        @DecimalMin(
                value = "0.001",
                message = "Adjustment quantity must be greater than zero"
        )
        BigDecimal quantity,

        @DecimalMin(
                value = "0.00",
                message = "Unit cost must not be negative"
        )
        BigDecimal unitCost,

        @NotBlank(message = "Reason is required")
        @Size(max = 255, message = "Reason must not exceed 255 characters")
        String reason,

        @Size(max = 2000, message = "Notes must not exceed 2000 characters")
        String notes

) {
}
