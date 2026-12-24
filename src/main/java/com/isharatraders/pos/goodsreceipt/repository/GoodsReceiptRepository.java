package com.isharatraders.pos.goodsreceipt.repository;

import com.isharatraders.pos.goodsreceipt.entity.GoodsReceipt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GoodsReceiptRepository extends JpaRepository<GoodsReceipt, UUID> {

    boolean existsByBusinessIdAndGrnNumber(
            UUID businessId,
            String grnNumber
    );

    Optional<GoodsReceipt> findByIdAndBusinessId(
            UUID id,
            UUID businessId
    );

    List<GoodsReceipt> findAllByBusinessIdOrderByReceivedAtDesc(
            UUID businessId
    );

    List<GoodsReceipt> findAllByPurchaseOrderIdOrderByReceivedAtDesc(
            UUID purchaseOrderId
    );

}
