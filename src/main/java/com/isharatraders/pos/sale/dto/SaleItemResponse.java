package com.isharatraders.pos.sale.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record SaleItemResponse(

        UUID id,

        UUID productId,

        String productName,

        String productSku,

        String productBarcode,

        BigDecimal quantity,

        BigDecimal unitPrice,

        BigDecimal unitCost,

        BigDecimal totalCost,

        BigDecimal discountAmount,

        BigDecimal totalAmount

) {
}