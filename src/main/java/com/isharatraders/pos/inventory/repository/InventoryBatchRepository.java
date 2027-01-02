package com.isharatraders.pos.inventory.repository;

import com.isharatraders.pos.inventory.entity.InventoryBatch;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface InventoryBatchRepository
        extends JpaRepository<InventoryBatch, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT b
            FROM InventoryBatch b
            WHERE b.business.id = :businessId
              AND b.branch.id = :branchId
              AND b.product.id = :productId
              AND b.remainingQuantity > :remainingQuantity
            ORDER BY
                b.receivedAt ASC,
                b.createdAt ASC,
                b.id ASC
            """)
    List<InventoryBatch> findAllByBusiness_IdAndBranch_IdAndProduct_IdAndRemainingQuantityGreaterThanOrderByReceivedAtAsc(
            @Param("businessId") UUID businessId,
            @Param("branchId") UUID branchId,
            @Param("productId") UUID productId,
            @Param("remainingQuantity") BigDecimal remainingQuantity
    );

    @Query("""
            SELECT b
            FROM InventoryBatch b
            WHERE b.business.id = :businessId
              AND b.branch.id = :branchId
              AND b.product.id = :productId
            ORDER BY
                b.receivedAt ASC,
                b.createdAt ASC,
                b.id ASC
            """)
    List<InventoryBatch> findAllByBusiness_IdAndBranch_IdAndProduct_IdOrderByReceivedAtAsc(
            @Param("businessId") UUID businessId,
            @Param("branchId") UUID branchId,
            @Param("productId") UUID productId
    );

}