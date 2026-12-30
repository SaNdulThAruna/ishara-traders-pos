package com.isharatraders.pos.sale.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record SaleResponse(

        UUID id,

        UUID businessId,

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

        String notes,

        OffsetDateTime createdAt,

        List<SaleItemResponse> items

) {
}
