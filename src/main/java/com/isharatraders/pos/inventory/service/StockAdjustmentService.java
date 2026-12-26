package com.isharatraders.pos.inventory.service;

import com.isharatraders.pos.business.entity.Branch;
import com.isharatraders.pos.business.entity.Business;
import com.isharatraders.pos.business.repository.BranchRepository;
import com.isharatraders.pos.business.repository.BusinessRepository;
import com.isharatraders.pos.common.exception.BusinessException;
import com.isharatraders.pos.common.exception.ResourceNotFoundException;
import com.isharatraders.pos.inventory.dto.StockAdjustmentRequest;
import com.isharatraders.pos.inventory.dto.StockMovementResponse;
import com.isharatraders.pos.inventory.entity.*;
import com.isharatraders.pos.inventory.mapper.StockMovementMapper;
import com.isharatraders.pos.inventory.repository.InventoryBatchRepository;
import com.isharatraders.pos.inventory.repository.InventoryRepository;
import com.isharatraders.pos.inventory.repository.StockAdjustmentRepository;
import com.isharatraders.pos.inventory.repository.StockMovementRepository;
import com.isharatraders.pos.product.entity.Product;
import com.isharatraders.pos.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StockAdjustmentService {

    private final InventoryRepository inventoryRepository;
    private final InventoryBatchRepository inventoryBatchRepository;
    private final StockAdjustmentRepository stockAdjustmentRepository;
    private final StockMovementRepository stockMovementRepository;

    private final BusinessRepository businessRepository;
    private final BranchRepository branchRepository;
    private final ProductRepository productRepository;

    private final InventoryBatchService inventoryBatchService;
    private final StockMovementMapper stockMovementMapper;

    @Transactional
    public StockMovementResponse adjustStock(
            UUID businessId,
            UUID branchId,
            StockAdjustmentRequest request
    ) {

        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Business not found with id: " + businessId
                ));

        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Branch not found with id: " + branchId
                ));

        if (!branch.getBusiness().getId().equals(businessId)) {
            throw new BusinessException(
                    "Branch does not belong to the specified business"
            );
        }

        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + request.productId()
                ));

        if (!product.getBusiness().getId().equals(businessId)) {
            throw new BusinessException(
                    "Product does not belong to the specified business"
            );
        }

        BigDecimal adjustmentQuantity = request.quantity();

        if (adjustmentQuantity == null
                || adjustmentQuantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(
                    "Adjustment quantity must be greater than zero"
            );
        }

        Inventory inventory = inventoryRepository
                .findByBranch_IdAndProduct_Id(branchId, product.getId())
                .orElse(null);

        if (inventory == null
                && request.direction() == StockAdjustmentDirection.DECREASE) {
            throw new BusinessException(
                    "Insufficient stock. No inventory exists for this product."
            );
        }

        if (inventory == null) {
            inventory = new Inventory();
            inventory.setBusiness(business);
            inventory.setBranch(branch);
            inventory.setProduct(product);
            inventory.setQuantity(BigDecimal.ZERO);
        }

        BigDecimal quantityBefore = inventory.getQuantity();
        BigDecimal quantityAfter;

        BigDecimal unitCost = request.unitCost();

        if (request.direction() == StockAdjustmentDirection.INCREASE) {

            unitCost = determineUnitCost(
                    businessId,
                    branchId,
                    product.getId(),
                    request.unitCost()
            );

            quantityAfter = quantityBefore.add(adjustmentQuantity);

        } else if (request.direction() == StockAdjustmentDirection.DECREASE) {

            if (quantityBefore.compareTo(adjustmentQuantity) < 0) {
                throw new BusinessException(
                        "Insufficient stock. Current quantity: " + quantityBefore
                );
            }

            inventoryBatchService.deductStockFIFO(
                    businessId,
                    branchId,
                    product.getId(),
                    adjustmentQuantity
            );

            quantityAfter = quantityBefore.subtract(adjustmentQuantity);

        } else {
            throw new BusinessException(
                    "Invalid stock adjustment direction"
            );
        }

        StockAdjustment stockAdjustment = createStockAdjustment(
                business,
                branch,
                product,
                request,
                unitCost
        );

        if (request.direction() == StockAdjustmentDirection.INCREASE) {
            createInventoryBatch(
                    business,
                    branch,
                    product,
                    stockAdjustment,
                    adjustmentQuantity,
                    unitCost
            );
        }

        inventory.setQuantity(quantityAfter);
        inventoryRepository.saveAndFlush(inventory);

        StockMovement stockMovement = new StockMovement();

        stockMovement.setBusiness(business);
        stockMovement.setBranch(branch);
        stockMovement.setProduct(product);
        stockMovement.setInventory(inventory);

        stockMovement.setMovementType(StockMovementType.ADJUSTMENT);
        stockMovement.setQuantity(adjustmentQuantity);
        stockMovement.setQuantityBefore(quantityBefore);
        stockMovement.setQuantityAfter(quantityAfter);

        stockMovement.setReferenceType("STOCK_ADJUSTMENT");
        stockMovement.setReferenceId(stockAdjustment.getId());

        stockMovement.setReason(request.reason());
        stockMovement.setNotes(request.notes());

        StockMovement savedMovement =
                stockMovementRepository.saveAndFlush(stockMovement);

        return stockMovementMapper.toResponse(savedMovement);
    }

    private StockAdjustment createStockAdjustment(
            Business business,
            Branch branch,
            Product product,
            StockAdjustmentRequest request,
            BigDecimal unitCost
    ) {

        StockAdjustment adjustment = new StockAdjustment();

        adjustment.setBusiness(business);
        adjustment.setBranch(branch);
        adjustment.setProduct(product);

        adjustment.setDirection(request.direction());
        adjustment.setQuantity(request.quantity());
        adjustment.setUnitCost(unitCost);

        adjustment.setReason(request.reason());
        adjustment.setNotes(request.notes());

        return stockAdjustmentRepository.saveAndFlush(adjustment);
    }

    private void createInventoryBatch(
            Business business,
            Branch branch,
            Product product,
            StockAdjustment adjustment,
            BigDecimal quantity,
            BigDecimal unitCost
    ) {

        InventoryBatch batch = new InventoryBatch();

        batch.setBusiness(business);
        batch.setBranch(branch);
        batch.setProduct(product);

        batch.setGoodsReceiptItem(null);
        batch.setStockAdjustment(adjustment);

        batch.setBatchNumber("ADJ-" + adjustment.getId());

        batch.setReceivedQuantity(quantity);
        batch.setRemainingQuantity(quantity);

        batch.setUnitCost(unitCost);
        batch.setReceivedAt(OffsetDateTime.now());

        inventoryBatchRepository.save(batch);
    }

    private BigDecimal determineUnitCost(
            UUID businessId,
            UUID branchId,
            UUID productId,
            BigDecimal requestedUnitCost
    ) {

        List<InventoryBatch> batches =
                inventoryBatchRepository
                        .findAllByBusiness_IdAndBranch_IdAndProduct_IdAndRemainingQuantityGreaterThanOrderByReceivedAtAsc(
                                businessId,
                                branchId,
                                productId,
                                BigDecimal.ZERO
                        );

        BigDecimal totalQuantity = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;

        for (InventoryBatch batch : batches) {

            BigDecimal remainingQuantity = batch.getRemainingQuantity();

            totalQuantity = totalQuantity.add(remainingQuantity);

            totalCost = totalCost.add(
                    remainingQuantity.multiply(batch.getUnitCost())
            );
        }

        if (totalQuantity.compareTo(BigDecimal.ZERO) > 0) {
            return totalCost.divide(
                    totalQuantity,
                    2,
                    RoundingMode.HALF_UP
            );
        }

        if (requestedUnitCost == null) {
            throw new BusinessException(
                    "Unit cost is required when increasing stock without existing batch stock"
            );
        }

        if (requestedUnitCost.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(
                    "Unit cost must not be negative"
            );
        }

        return requestedUnitCost.setScale(2, RoundingMode.HALF_UP);
    }
}
