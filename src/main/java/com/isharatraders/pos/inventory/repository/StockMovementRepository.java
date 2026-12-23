package com.isharatraders.pos.inventory.repository;

import com.isharatraders.pos.inventory.entity.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StockMovementRepository extends JpaRepository<StockMovement, UUID> {

    List<StockMovement> findAllByBusiness_IdAndBranch_IdOrderByCreatedAtDesc(
            UUID businessId,
            UUID branchId
    );

    List<StockMovement> findAllByInventory_IdOrderByCreatedAtDesc(
            UUID inventoryId
    );

}
