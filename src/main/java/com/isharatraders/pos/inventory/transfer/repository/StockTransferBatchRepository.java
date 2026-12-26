package com.isharatraders.pos.inventory.transfer.repository;

import com.isharatraders.pos.inventory.transfer.entity.StockTransferBatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StockTransferBatchRepository extends JpaRepository<StockTransferBatch, UUID> {

    List<StockTransferBatch> findByStockTransferItemId(UUID stockTransferItemId);

}
