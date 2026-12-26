package com.isharatraders.pos.inventory.transfer.dto;

import com.isharatraders.pos.inventory.transfer.entity.StockTransferStatus;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record StockTransferResponse(

        UUID id,

        UUID businessId,

        UUID sourceBranchId,

        UUID destinationBranchId,

        String transferNumber,

        StockTransferStatus status,

        String notes,

        OffsetDateTime shippedAt,

        OffsetDateTime receivedAt,

        List<StockTransferItemResponse> items,

        OffsetDateTime createdAt,

        OffsetDateTime updatedAt

) {
}
