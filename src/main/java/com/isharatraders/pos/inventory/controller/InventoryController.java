package com.isharatraders.pos.inventory.controller;

import com.isharatraders.pos.inventory.dto.InventoryResponse;
import com.isharatraders.pos.inventory.dto.LowStockAlertResponse;
import com.isharatraders.pos.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/businesses/{businessId}/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/branches/{branchId}")
    public ResponseEntity<List<InventoryResponse>> getInventoriesByBranch(
            @PathVariable UUID businessId,
            @PathVariable UUID branchId
    ) {

        List<InventoryResponse> responses = inventoryService.getInventoriesByBranch(
                businessId,
                branchId
        );

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{inventoryId}")
    public ResponseEntity<InventoryResponse> getInventoryById(
            @PathVariable UUID businessId,
            @PathVariable UUID inventoryId
    ) {

        InventoryResponse response = inventoryService.getInventoryById(
                businessId,
                inventoryId
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/branches/{branchId}/low-stock")
    public ResponseEntity<List<LowStockAlertResponse>> getLowStockAlerts(
            @PathVariable UUID businessId,
            @PathVariable UUID branchId
    ) {
        List<LowStockAlertResponse> responses =
                inventoryService.getLowStockAlerts(
                        businessId,
                        branchId
                );

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/branches/{branchId}/products/{productId}")
    public ResponseEntity<InventoryResponse> getInventoryByBranchAndProduct(
            @PathVariable UUID businessId,
            @PathVariable UUID branchId,
            @PathVariable UUID productId
    ) {
        InventoryResponse response =
                inventoryService.getInventoryByBranchAndProduct(
                        businessId,
                        branchId,
                        productId
                );

        return ResponseEntity.ok(response);
    }

}
