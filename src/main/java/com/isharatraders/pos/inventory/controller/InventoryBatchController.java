package com.isharatraders.pos.inventory.controller;

import com.isharatraders.pos.inventory.dto.InventoryBatchResponse;
import com.isharatraders.pos.inventory.service.InventoryBatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/businesses/{businessId}/branches/{branchId}/products/{productId}/batches")
public class InventoryBatchController {

    private final InventoryBatchService inventoryBatchService;

    @GetMapping
    public ResponseEntity<List<InventoryBatchResponse>> getBatchesByProduct(
            @PathVariable UUID businessId,
            @PathVariable UUID branchId,
            @PathVariable UUID productId
    ) {
        List<InventoryBatchResponse> responses = inventoryBatchService.getBatchesByProduct(
                businessId,
                branchId,
                productId
        );

        return ResponseEntity.ok(responses);
    }

}
