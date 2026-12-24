package com.isharatraders.pos.goodsreceipt.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record GoodsReceiptResponse(

        UUID id,

        UUID businessId,

        UUID branchId,

        String branchName,

        UUID supplierId,

        String supplierName,

        UUID purchaseOrderId,

        String poNumber,

        String grnNumber,

        OffsetDateTime receivedAt,

        String notes,

        List<GoodsReceiptItemResponse> items,

        OffsetDateTime createdAt,

        OffsetDateTime updatedAt


) {
}
