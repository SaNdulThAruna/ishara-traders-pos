package com.isharatraders.pos.inventory.mapper;

import com.isharatraders.pos.inventory.dto.InventoryBatchResponse;
import com.isharatraders.pos.inventory.entity.InventoryBatch;
import org.springframework.stereotype.Component;

@Component
public class InventoryBatchMapper {

    public InventoryBatchResponse toResponse(InventoryBatch inventoryBatch) {

        return new InventoryBatchResponse(
                inventoryBatch.getId(),
                inventoryBatch.getBusiness().getId(),
                inventoryBatch.getBranch().getId(),
                inventoryBatch.getProduct().getId(),
                inventoryBatch.getProduct().getNameEnglish(),
                inventoryBatch.getProduct().getSku(),
                inventoryBatch.getGoodsReceiptItem() != null
                        ? inventoryBatch.getGoodsReceiptItem().getId()
                        : null,
                inventoryBatch.getBatchNumber(),
                inventoryBatch.getReceivedQuantity(),
                inventoryBatch.getRemainingQuantity(),
                inventoryBatch.getUnitCost(),
                inventoryBatch.getReceivedAt(),
                inventoryBatch.getCreatedAt()
        );

    }

}
