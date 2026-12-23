package com.isharatraders.pos.inventory.repository;

import com.isharatraders.pos.inventory.entity.Inventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InventoryRepository extends JpaRepository<Inventory, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Inventory> findByBranch_IdAndProduct_Id(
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

}
