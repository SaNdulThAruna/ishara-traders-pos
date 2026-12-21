package com.isharatraders.pos.purchaseorder.mapper;

import com.isharatraders.pos.purchaseorder.dto.PurchaseOrderItemResponse;
import com.isharatraders.pos.purchaseorder.dto.PurchaseOrderResponse;
import com.isharatraders.pos.purchaseorder.entity.PurchaseOrder;
import com.isharatraders.pos.purchaseorder.entity.PurchaseOrderItem;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PurchaseOrderMapper {

    public PurchaseOrderItemResponse toItemResponse(
            PurchaseOrderItem item
    ) {
        return new PurchaseOrderItemResponse(
                item.getId(),
                item.getProduct().getId(),
                item.getProduct().getNameEnglish(),
                item.getProduct().getSku(),
                item.getQuantity(),
                item.getUnit(),
                item.getUnitCost(),
                item.getLineTotal(),
                item.getReceivedQuantity()
        );
    }

    public PurchaseOrderResponse toResponse(
            PurchaseOrder purchaseOrder
    ) {
        List<PurchaseOrderItemResponse> itemResponses =
                purchaseOrder.getItems()
                        .stream()
                        .map(this::toItemResponse)
                        .toList();

        return new PurchaseOrderResponse(
                purchaseOrder.getId(),
                purchaseOrder.getBusiness().getId(),
                purchaseOrder.getBranch().getId(),
                purchaseOrder.getBranch().getName(),
                purchaseOrder.getSupplier().getId(),
                purchaseOrder.getSupplier().getName(),
                purchaseOrder.getPoNumber(),
                purchaseOrder.getStatus(),
                purchaseOrder.getCurrency(),
                purchaseOrder.getSubtotal(),
                purchaseOrder.getTotalAmount(),
                purchaseOrder.getNotes(),
                purchaseOrder.getOrderedAt(),
                purchaseOrder.getExpectedDeliveryDate(),
                itemResponses,
                purchaseOrder.getCreatedAt(),
                purchaseOrder.getUpdatedAt()
        );
    }

}
