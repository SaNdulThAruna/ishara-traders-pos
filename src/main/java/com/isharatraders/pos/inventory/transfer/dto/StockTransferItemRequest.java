package com.isharatraders.pos.inventory.transfer.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record StockTransferItemRequest(

        @NotNull(message = "Product ID is required")
        UUID productId,

        @NotNull(message = "Requested quantity is required")
        @DecimalMin(
                value = "0.001",
                message = "Requested quantity must be greater than zero"
        )
        BigDecimal requestedQuantity

) {
}
