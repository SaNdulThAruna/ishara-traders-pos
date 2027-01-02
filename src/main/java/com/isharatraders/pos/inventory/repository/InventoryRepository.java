package com.isharatraders.pos.inventory.repository;

import com.isharatraders.pos.inventory.entity.Inventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InventoryRepository extends JpaRepository<Inventory, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Inventory> findByBranch_IdAndProduct_Id(
            UUID branchId,
            UUID productId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT i
        FROM Inventory i
        WHERE i.business.id = :businessId
          AND i.branch.id = :branchId
          AND i.product.id IN :productIds
        ORDER BY i.product.id ASC
        """)
    List<Inventory> findAllForUpdateInProductOrder(
            @Param("businessId") UUID businessId,
            @Param("branchId") UUID branchId,
            @Param("productIds") List<UUID> productIds
    );

    Optional<Inventory> findInventoryByBranch_IdAndProduct_Id(
            UUID branchId,
            UUID productId
    );

    List<Inventory> findAllByBusiness_IdAndBranch_Id(
            UUID businessId,
            UUID branchId
    );

    Optional<Inventory> findByIdAndBusiness_Id(
            UUID inventoryId,
            UUID businessId
    );


    @Query("""
            SELECT i
            FROM Inventory i
            WHERE i.business.id = :businessId
              AND i.branch.id = :branchId
              AND i.quantity <= i.product.minimumStockLevel
              AND i.product.active = true
            ORDER BY i.quantity ASC
            """)
    List<Inventory> findLowStockByBusinessAndBranch(
            @Param("businessId") UUID businessId,
            @Param("branchId") UUID branchId
    );

}
