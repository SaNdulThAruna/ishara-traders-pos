package com.isharatraders.pos.inventory.controller;

import com.isharatraders.pos.inventory.dto.StockAdjustmentRequest;
import com.isharatraders.pos.inventory.dto.StockMovementResponse;
import com.isharatraders.pos.inventory.service.StockAdjustmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/businesses/{businessId}/inventory/branches/{branchId}/adjustments")
@RequiredArgsConstructor
public class StockAdjustmentController {

    private final StockAdjustmentService stockAdjustmentService;

    @PostMapping
    public ResponseEntity<StockMovementResponse> adjustStock(
            @PathVariable UUID businessId,
            @PathVariable UUID branchId,
            @Valid @RequestBody StockAdjustmentRequest request
    ) {
        StockMovementResponse response = stockAdjustmentService.adjustStock(businessId, branchId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

}
