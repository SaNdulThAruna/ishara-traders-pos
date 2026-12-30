package com.isharatraders.pos.inventory.service;

import com.isharatraders.pos.business.repository.BranchRepository;
import com.isharatraders.pos.common.exception.ResourceNotFoundException;
import com.isharatraders.pos.inventory.dto.InventoryResponse;
import com.isharatraders.pos.inventory.dto.LowStockAlertResponse;
import com.isharatraders.pos.inventory.entity.Inventory;
import com.isharatraders.pos.inventory.mapper.InventoryMapper;
import com.isharatraders.pos.inventory.mapper.LowStockAlertMapper;
import com.isharatraders.pos.inventory.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryMapper inventoryMapper;
    private final BranchRepository branchRepository;
    private final LowStockAlertMapper lowStockAlertMapper;

    public List<InventoryResponse> getInventoriesByBranch(
            UUID businessId,
            UUID branchId
    ) {
        return inventoryRepository
                .findAllByBusiness_IdAndBranch_Id(businessId, branchId)
                .stream()
                .map(inventoryMapper::toResponse)
                .toList();
    }

    public InventoryResponse getInventoryById(
            UUID businessId,
            UUID inventoryId
    ) {
        Inventory inventory = inventoryRepository
                .findByIdAndBusiness_Id(inventoryId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory not found with id: " + inventoryId
                ));

        return inventoryMapper.toResponse(inventory);
    }


    public List<LowStockAlertResponse> getLowStockAlerts(
            UUID businessId,
            UUID branchId
    ) {
        branchRepository.findByIdAndBusiness_Id(branchId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Branch not found with id: " + branchId
                ));

        return inventoryRepository
                .findLowStockByBusinessAndBranch(businessId, branchId)
                .stream()
                .map(lowStockAlertMapper::toResponse)
                .toList();
    }

    public InventoryResponse getInventoryByBranchAndProduct(
            UUID businessId,
            UUID branchId,
            UUID productId
    ) {
        branchRepository.findByIdAndBusiness_Id(branchId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Branch not found with id: " + branchId
                ));

        Inventory inventory = inventoryRepository
                .findInventoryByBranch_IdAndProduct_Id(branchId, productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory not found for product id: " + productId
                                + " in branch id: " + branchId
                ));

        return inventoryMapper.toResponse(inventory);
    }

}
