package com.isharatraders.pos.customer.credit.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record CustomerCreditPaymentResponse(

        UUID id,

        UUID businessId,

        UUID branchId,

        UUID customerId,

        String paymentNumber,

        String paymentMethod,

        BigDecimal amount,

        String referenceNumber,

        String notes,

        OffsetDateTime createdAt

) {
}
