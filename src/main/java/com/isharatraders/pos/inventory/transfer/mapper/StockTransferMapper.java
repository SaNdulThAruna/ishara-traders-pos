package com.isharatraders.pos.inventory.transfer.mapper;

import com.isharatraders.pos.inventory.transfer.dto.StockTransferItemResponse;
import com.isharatraders.pos.inventory.transfer.dto.StockTransferResponse;
import com.isharatraders.pos.inventory.transfer.entity.StockTransfer;
import com.isharatraders.pos.inventory.transfer.entity.StockTransferItem;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class StockTransferMapper {

    public StockTransferResponse toResponse(StockTransfer stockTransfer) {

        List<StockTransferItemResponse> items = stockTransfer.getItems()
                .stream()
                .map(this::toItemResponse)
                .toList();

        return new StockTransferResponse(
                stockTransfer.getId(),
                stockTransfer.getBusiness().getId(),
                stockTransfer.getSourceBranch().getId(),
                stockTransfer.getDestinationBranch().getId(),
                stockTransfer.getTransferNumber(),
                stockTransfer.getStatus(),
                stockTransfer.getNotes(),
                stockTransfer.getShippedAt(),
                stockTransfer.getReceivedAt(),
                items,
                stockTransfer.getCreatedAt(),
                stockTransfer.getUpdatedAt()
        );
    }

    private StockTransferItemResponse toItemResponse(
            StockTransferItem stockTransferItem
    ) {
        return new StockTransferItemResponse(
                stockTransferItem.getId(),
                stockTransferItem.getProduct().getId(),
                stockTransferItem.getProduct().getNameEnglish(),
                stockTransferItem.getRequestedQuantity(),
                stockTransferItem.getShippedQuantity(),
                stockTransferItem.getReceivedQuantity()
        );
    }

}
