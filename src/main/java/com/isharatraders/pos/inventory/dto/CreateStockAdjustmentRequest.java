package com.isharatraders.pos.inventory.dto;

import com.isharatraders.pos.inventory.entity.StockAdjustmentDirection;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateStockAdjustmentRequest(

        @NotNull
        UUID branchId,

        @NotNull
        UUID productId,

        @NotNull
        StockAdjustmentDirection direction,

        @NotNull
        @DecimalMin(value = "0.001", inclusive = true)
        BigDecimal quantity,

        @DecimalMin(value = "0.00", inclusive = true)
        BigDecimal unitCost,

        @NotBlank
        @Size(max = 255)
        String reason,

        String notes

) {
}
