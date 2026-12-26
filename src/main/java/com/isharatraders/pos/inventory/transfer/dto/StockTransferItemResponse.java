package com.isharatraders.pos.inventory.transfer.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record StockTransferItemResponse(

        UUID id,

        UUID productId,

        String productName,

        BigDecimal requestedQuantity,

        BigDecimal shippedQuantity,

        BigDecimal receivedQuantity

) {
}
