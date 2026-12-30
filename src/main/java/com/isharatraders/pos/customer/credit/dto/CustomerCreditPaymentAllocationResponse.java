package com.isharatraders.pos.customer.credit.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record CustomerCreditPaymentAllocationResponse(

        UUID id,

        UUID creditPaymentId,

        UUID saleId,

        BigDecimal allocatedAmount,

        OffsetDateTime createdAt

) {
}
