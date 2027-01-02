package com.isharatraders.pos.sale.repository;

import com.isharatraders.pos.sale.entity.SaleItemBatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SaleItemBatchRepository
        extends JpaRepository<SaleItemBatch, UUID> {

    List<SaleItemBatch> findAllBySaleItemIdOrderByCreatedAtAsc(
            UUID saleItemId
    );

    List<SaleItemBatch> findAllByInventoryBatchIdOrderByCreatedAtAsc(
            UUID inventoryBatchId
    );

}