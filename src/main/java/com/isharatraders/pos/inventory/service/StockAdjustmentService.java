package com.isharatraders.pos.inventory.service;


import com.isharatraders.pos.business.entity.Branch;
import com.isharatraders.pos.business.entity.Business;
import com.isharatraders.pos.business.repository.BranchRepository;
import com.isharatraders.pos.business.repository.BusinessRepository;
import com.isharatraders.pos.common.exception.BusinessException;
import com.isharatraders.pos.common.exception.ResourceNotFoundException;
import com.isharatraders.pos.inventory.dto.StockAdjustmentRequest;
import com.isharatraders.pos.inventory.dto.StockMovementResponse;
import com.isharatraders.pos.inventory.entity.Inventory;
import com.isharatraders.pos.inventory.entity.StockAdjustmentDirection;
import com.isharatraders.pos.inventory.entity.StockMovement;
import com.isharatraders.pos.inventory.entity.StockMovementType;
import com.isharatraders.pos.inventory.mapper.StockMovementMapper;
import com.isharatraders.pos.inventory.repository.InventoryRepository;
import com.isharatraders.pos.inventory.repository.StockMovementRepository;
import com.isharatraders.pos.product.entity.Product;
import com.isharatraders.pos.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StockAdjustmentService {

    private final InventoryRepository inventoryRepository;
    private final StockMovementRepository stockMovementRepository;
    private final BusinessRepository businessRepository;
    private final BranchRepository branchRepository;
    private final ProductRepository productRepository;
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

        Inventory inventory = inventoryRepository
                .findByBranch_IdAndProduct_Id(branchId, product.getId())
                .orElseGet(() -> {
                    Inventory newInventory = new Inventory();
                    newInventory.setBusiness(business);
                    newInventory.setBranch(branch);
                    newInventory.setProduct(product);
                    newInventory.setQuantity(BigDecimal.ZERO);
                    return inventoryRepository.save(newInventory);
                });

        BigDecimal quantityBefore = inventory.getQuantity();
        BigDecimal adjustmentQuantity = request.quantity();

        BigDecimal quantityAfter;

        if (request.direction() == StockAdjustmentDirection.INCREASE) {
            quantityAfter = quantityBefore.add(adjustmentQuantity);
        } else {
            quantityAfter = quantityBefore.subtract(adjustmentQuantity);
        }

        if (quantityAfter.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(
                    "Insufficient stock. Current quantity: " + quantityBefore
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
        stockMovement.setReason(request.reason());
        stockMovement.setNotes(request.notes());

        StockMovement savedMovement =
                stockMovementRepository.saveAndFlush(stockMovement);

        return stockMovementMapper.toResponse(savedMovement);

    }

}
