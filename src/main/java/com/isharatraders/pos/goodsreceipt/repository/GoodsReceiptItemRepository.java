package com.isharatraders.pos.goodsreceipt.repository;

import com.isharatraders.pos.goodsreceipt.entity.GoodsReceiptItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface GoodsReceiptItemRepository extends JpaRepository<GoodsReceiptItem, Integer> {

    List<GoodsReceiptItem> findAllByGoodsReceiptId(UUID goodsReceiptId);

    List<GoodsReceiptItem> findAllByPurchaseOrderItemId(UUID purchaseOrderItemId);

}
