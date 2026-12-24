package com.isharatraders.pos.goodsreceipt.mapper;

import com.isharatraders.pos.goodsreceipt.dto.GoodsReceiptItemResponse;
import com.isharatraders.pos.goodsreceipt.dto.GoodsReceiptResponse;
import com.isharatraders.pos.goodsreceipt.entity.GoodsReceipt;
import com.isharatraders.pos.goodsreceipt.entity.GoodsReceiptItem;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GoodsReceiptMapper {

    public GoodsReceiptResponse toResponse(GoodsReceipt goodsReceipt) {

        List<GoodsReceiptItemResponse> items = goodsReceipt.getItems()
                .stream()
                .map(this::toItemResponse)
                .toList();

        return new GoodsReceiptResponse(
                goodsReceipt.getId(),
                goodsReceipt.getBusiness().getId(),
                goodsReceipt.getBranch().getId(),
                goodsReceipt.getBranch().getName(),
                goodsReceipt.getSupplier().getId(),
                goodsReceipt.getSupplier().getName(),
                goodsReceipt.getPurchaseOrder().getId(),
                goodsReceipt.getPurchaseOrder().getPoNumber(),
                goodsReceipt.getGrnNumber(),
                goodsReceipt.getReceivedAt(),
                goodsReceipt.getNotes(),
                items,
                goodsReceipt.getCreatedAt(),
                goodsReceipt.getUpdatedAt()
        );
    }

    private GoodsReceiptItemResponse toItemResponse(
            GoodsReceiptItem item
    ) {
        return new GoodsReceiptItemResponse(
                item.getId(),
                item.getPurchaseOrderItem().getId(),
                item.getProduct().getId(),
                item.getProduct().getNameEnglish(),
                item.getProduct().getSku(),
                item.getReceivedQuantity(),
                item.getUnitCost(),
                item.getLineTotal()
        );
    }

}
