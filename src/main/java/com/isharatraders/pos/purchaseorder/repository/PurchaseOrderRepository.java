package com.isharatraders.pos.purchaseorder.repository;

import com.isharatraders.pos.purchaseorder.entity.PurchaseOrder;
import com.isharatraders.pos.purchaseorder.entity.PurchaseOrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, UUID> {

    boolean existsByBusinessIdAndPoNumber(
            UUID businessId,
            String poNumber
    );

    Optional<PurchaseOrder> findByIdAndBusinessId(
            UUID id,
            UUID businessId
    );

    List<PurchaseOrder> findAllByBusinessIdOrderByCreatedAtDesc(
            UUID businessId
    );

    List<PurchaseOrder> findAllByBusinessIdAndStatusOrderByCreatedAtDesc(
            UUID businessId,
            PurchaseOrderStatus status
    );
}
