package com.isharatraders.pos.supplier.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record SupplierResponse(
        UUID id,
        UUID businessId,
        String supplierCode,
        String name,
        String contactPerson,
        String phone,
        String email,
        String address,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
