package com.isharatraders.pos.inventory.service;

import com.isharatraders.pos.common.exception.ResourceNotFoundException;
import com.isharatraders.pos.inventory.dto.InventoryResponse;
import com.isharatraders.pos.inventory.entity.Inventory;
import com.isharatraders.pos.inventory.mapper.InventoryMapper;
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

}
