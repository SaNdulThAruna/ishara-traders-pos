package com.isharatraders.pos.purchaseorder.repository;

import com.isharatraders.pos.purchaseorder.entity.PurchaseOrder;
import com.isharatraders.pos.purchaseorder.entity.PurchaseOrderStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT po
            FROM PurchaseOrder po
            WHERE po.id = :id
            AND po.business.id = :businessId
            """)
    Optional<PurchaseOrder> findByIdAndBusinessIdForUpdate(
            @Param("id") UUID id,
            @Param("businessId") UUID businessId
    );

    List<PurchaseOrder> findAllByBusinessIdOrderByCreatedAtDesc(
            UUID businessId
    );

    List<PurchaseOrder> findAllByBusinessIdAndStatusOrderByCreatedAtDesc(
            UUID businessId,
            PurchaseOrderStatus status
    );
}
