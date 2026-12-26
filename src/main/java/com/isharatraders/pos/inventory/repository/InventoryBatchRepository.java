package com.isharatraders.pos.inventory.repository;

import com.isharatraders.pos.inventory.entity.InventoryBatch;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.UUID;

public interface InventoryBatchRepository extends JpaRepository<InventoryBatch, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<InventoryBatch> findAllByBusiness_IdAndBranch_IdAndProduct_IdAndRemainingQuantityGreaterThanOrderByReceivedAtAsc(
            UUID businessId,
            UUID branchId,
            UUID productId,
            java.math.BigDecimal remainingQuantity
    );

    List<InventoryBatch> findAllByBusiness_IdAndBranch_IdAndProduct_IdOrderByReceivedAtAsc(
            UUID businessId,
            UUID branchId,
            UUID productId
    );

}
