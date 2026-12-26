package com.isharatraders.pos.inventory.service;

import com.isharatraders.pos.inventory.dto.InventoryBatchResponse;
import com.isharatraders.pos.inventory.entity.InventoryBatch;
import com.isharatraders.pos.inventory.mapper.InventoryBatchMapper;
import com.isharatraders.pos.inventory.repository.InventoryBatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InventoryBatchService {

    private final InventoryBatchRepository inventoryBatchRepository;
    private final InventoryBatchMapper inventoryBatchMapper;

    public List<InventoryBatchResponse> getBatchesByProduct(
            UUID businessId,
            UUID branchId,
            UUID productId
    ) {
        return inventoryBatchRepository
                .findAllByBusiness_IdAndBranch_IdAndProduct_IdOrderByReceivedAtAsc(
                        businessId,
                        branchId,
                        productId
                )
                .stream()
                .map(inventoryBatchMapper::toResponse)
                .toList();
    }

    @Transactional
    public void deductStockFIFO(
            UUID businessId,
            UUID branchId,
            UUID productId,
            BigDecimal quantityToDeduct
    ) {
        if (quantityToDeduct == null || quantityToDeduct.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Quantity to deduct must be greater than zero");
        }

        List<InventoryBatch> batches =
                inventoryBatchRepository
                        .findAllByBusiness_IdAndBranch_IdAndProduct_IdAndRemainingQuantityGreaterThanOrderByReceivedAtAsc(
                                businessId,
                                branchId,
                                productId,
                                BigDecimal.ZERO
                        );

        BigDecimal remainingToDeduct = quantityToDeduct;

        for (InventoryBatch batch : batches) {
            if (remainingToDeduct.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            BigDecimal batchAvailableQuantity = batch.getRemainingQuantity();

            BigDecimal quantityFromBatch =
                    remainingToDeduct.min(batchAvailableQuantity);

            batch.setRemainingQuantity(
                    batchAvailableQuantity.subtract(quantityFromBatch)
            );

            remainingToDeduct =
                    remainingToDeduct.subtract(quantityFromBatch);
        }

        if (remainingToDeduct.compareTo(BigDecimal.ZERO) > 0) {
            throw new IllegalArgumentException(
                    "Insufficient batch stock for product: " + productId
            );
        }

        inventoryBatchRepository.saveAll(batches);
    }

}
