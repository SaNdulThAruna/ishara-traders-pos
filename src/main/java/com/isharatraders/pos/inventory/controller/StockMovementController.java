package com.isharatraders.pos.inventory.controller;


import com.isharatraders.pos.inventory.dto.StockMovementResponse;
import com.isharatraders.pos.inventory.service.StockMovementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/businesses/{businessId}/inventory/branches/{branchId}/movements")
@RequiredArgsConstructor
public class StockMovementController {

    private final StockMovementService stockMovementService;

    @GetMapping
    public ResponseEntity<List<StockMovementResponse>> getMovementsByBranch(
            @PathVariable UUID businessId,
            @PathVariable UUID branchId
    ) {

        List<StockMovementResponse> response = stockMovementService.getMovementsByBranch(
                businessId,
                branchId
        );
        return ResponseEntity.ok(response);
    }

}
