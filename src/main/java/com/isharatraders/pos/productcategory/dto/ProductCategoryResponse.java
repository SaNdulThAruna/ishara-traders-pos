package com.isharatraders.pos.productcategory.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ProductCategoryResponse(

        UUID id,
        UUID businessId,
        String name,
        String description,
        Boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt

) {
}
