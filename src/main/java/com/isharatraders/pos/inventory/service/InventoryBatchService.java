package com.isharatraders.pos.inventory.service;

import com.isharatraders.pos.common.exception.BusinessException;
import com.isharatraders.pos.inventory.dto.FifoBatchAllocation;
import com.isharatraders.pos.inventory.dto.FifoDeductionResult;
import com.isharatraders.pos.inventory.dto.InventoryBatchResponse;
import com.isharatraders.pos.inventory.entity.InventoryBatch;
import com.isharatraders.pos.inventory.mapper.InventoryBatchMapper;
import com.isharatraders.pos.inventory.repository.InventoryBatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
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
    public FifoDeductionResult deductStockFIFO(
            UUID businessId,
            UUID branchId,
            UUID productId,
            BigDecimal quantityToDeduct
    ) {
        if (quantityToDeduct == null
                || quantityToDeduct.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Quantity to deduct must be greater than zero"
            );
        }

        // 1. Fetch available batches in FIFO order with write locking
        List<InventoryBatch> batches =
                inventoryBatchRepository
                        .findAllByBusiness_IdAndBranch_IdAndProduct_IdAndRemainingQuantityGreaterThanOrderByReceivedAtAsc(
                                businessId,
                                branchId,
                                productId,
                                BigDecimal.ZERO
                        );

        // 2. Prepare allocation tracking
        List<FifoBatchAllocation> allocations = new ArrayList<>();

        BigDecimal remainingToDeduct = quantityToDeduct;

        // 3. Consume inventory batches in FIFO order
        for (InventoryBatch batch : batches) {

            if (remainingToDeduct.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            BigDecimal batchAvailableQuantity =
                    batch.getRemainingQuantity();

            BigDecimal quantityFromBatch =
                    remainingToDeduct.min(batchAvailableQuantity);

            // 4. Deduct quantity from the current batch
            batch.setRemainingQuantity(
                    batchAvailableQuantity.subtract(quantityFromBatch)
            );

            // 5. Capture the consumed batch and its actual purchase cost
            allocations.add(
                    new FifoBatchAllocation(
                            batch.getId(),
                            quantityFromBatch,
                            batch.getUnitCost()
                    )
            );

            // 6. Update the remaining quantity to deduct
            remainingToDeduct =
                    remainingToDeduct.subtract(quantityFromBatch);
        }

        // 7. Validate sufficient batch stock
        if (remainingToDeduct.compareTo(BigDecimal.ZERO) > 0) {

            throw new BusinessException(
                    "Insufficient batch stock for product: " + productId
            );
        }

        // 8. Return FIFO allocation details.
        // Hibernate dirty checking persists modified managed batches.
        return new FifoDeductionResult(allocations);
    }

}
