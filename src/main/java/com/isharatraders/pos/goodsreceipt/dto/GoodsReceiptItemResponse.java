package com.isharatraders.pos.goodsreceipt.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record GoodsReceiptItemResponse(

        UUID id,

        UUID purchaseOrderItemId,

        UUID productId,

        String productName,

        String sku,

        BigDecimal receivedQuantity,

        BigDecimal unitCost,

        BigDecimal lineTotal

) {
}
