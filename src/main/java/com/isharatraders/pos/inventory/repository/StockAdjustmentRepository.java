package com.isharatraders.pos.inventory.repository;

import com.isharatraders.pos.inventory.entity.StockAdjustment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StockAdjustmentRepository extends JpaRepository<StockAdjustment, UUID> {

    List<StockAdjustment> findByBusiness_IdAndBranch_IdOrderByCreatedAtDesc(
            UUID businessId,
            UUID branchId
    );

    List<StockAdjustment> findByBranch_IdAndProduct_IdOrderByCreatedAtDesc(
            UUID branchId,
            UUID productId
    );

}
