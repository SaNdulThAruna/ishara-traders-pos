package com.isharatraders.pos.purchaseorder.repository;

import com.isharatraders.pos.purchaseorder.entity.PurchaseOrderItem;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PurchaseOrderItemRepository extends JpaRepository<PurchaseOrderItem, UUID> {

    List<PurchaseOrderItem> findAllByPurchaseOrderId(UUID purchaseOrderId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PurchaseOrderItem> findByIdAndPurchaseOrderId(
            UUID id,
            UUID purchaseOrderId
    );

}
