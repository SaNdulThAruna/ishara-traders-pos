package com.isharatraders.pos.product.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        UUID businessId,
        UUID categoryId,
        String categoryName,
        String nameEnglish,
        String nameSinhala,
        String sku,
        String barcode,
        String unit,
        BigDecimal retailPrice,
        BigDecimal ourPrice,
        BigDecimal wholesalePrice,
        BigDecimal companyCost,
        BigDecimal minimumStockLevel,
        Boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
