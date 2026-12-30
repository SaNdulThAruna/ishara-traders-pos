package com.isharatraders.pos.customer.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record CustomerResponse(

        UUID id,
        UUID businessId,
        String customerCode,
        String name,
        String phone,
        String email,
        String address,
        boolean creditEnabled,
        BigDecimal creditLimit,
        BigDecimal outstandingBalance,
        BigDecimal availableCredit,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}
