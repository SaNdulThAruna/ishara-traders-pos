package com.isharatraders.pos.goodsreceipt.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateGoodsReceiptItemRequest(

        @NotNull(message = "Purchase order item ID is required")
        UUID purchaseOrderItemId,

        @NotNull(message = "Received quantity is required")
        @Positive(message = "Received quantity must be greater than zero")
        BigDecimal receivedQuantity

) {
}
