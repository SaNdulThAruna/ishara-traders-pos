package com.isharatraders.pos.sale.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record SaleHistoryResponse(

        UUID id,
        UUID branchId,
        UUID customerId,
        String saleNumber,
        String paymentType,
        BigDecimal subtotal,
        BigDecimal discountAmount,
        BigDecimal taxAmount,
        BigDecimal totalAmount,
        BigDecimal paidAmount,
        BigDecimal changeAmount,
        BigDecimal balanceDue,
        String status,
        OffsetDateTime createdAt

) {
}
