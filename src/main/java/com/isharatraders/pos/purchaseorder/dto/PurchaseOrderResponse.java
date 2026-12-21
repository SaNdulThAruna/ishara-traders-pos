package com.isharatraders.pos.purchaseorder.dto;

import com.isharatraders.pos.purchaseorder.entity.PurchaseOrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record PurchaseOrderResponse(

        UUID id,

        UUID businessId,

        UUID branchId,

        String branchName,

        UUID supplierId,

        String supplierName,

        String poNumber,

        PurchaseOrderStatus status,

        String currency,

        BigDecimal subtotal,

        BigDecimal totalAmount,

        String notes,

        OffsetDateTime orderedAt,

        LocalDate expectedDeliveryDate,

        List<PurchaseOrderItemResponse> items,

        OffsetDateTime createdAt,

        OffsetDateTime updatedAt

) {
}
