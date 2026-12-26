package com.isharatraders.pos.inventory.transfer.controller;

import com.isharatraders.pos.inventory.transfer.dto.CreateStockTransferRequest;
import com.isharatraders.pos.inventory.transfer.dto.StockTransferResponse;
import com.isharatraders.pos.inventory.transfer.service.StockTransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/businesses/{businessId}/branches/{sourceBranchId}/stock-transfers")
@RequiredArgsConstructor
public class StockTransferController {

    private final StockTransferService stockTransferService;

    @PostMapping
    public ResponseEntity<StockTransferResponse> createDraftTransfer(
            @PathVariable UUID businessId,
            @PathVariable UUID sourceBranchId,
            @Valid @RequestBody CreateStockTransferRequest request
    ) {
        StockTransferResponse response =
                stockTransferService.createDraftTransfer(
                        businessId,
                        sourceBranchId,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{transferId}")
    public ResponseEntity<StockTransferResponse> getTransferById(
            @PathVariable UUID businessId,
            @PathVariable UUID transferId
    ) {
        StockTransferResponse response =
                stockTransferService.getTransferById(
                        businessId,
                        transferId
                );

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{transferId}/ship")
    public ResponseEntity<StockTransferResponse> shipTransfer(
            @PathVariable UUID businessId,
            @PathVariable UUID sourceBranchId,
            @PathVariable UUID transferId
    ) {
        StockTransferResponse response =
                stockTransferService.shipTransfer(businessId, transferId);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{transferId}/receive")
    public ResponseEntity<StockTransferResponse> receiveTransfer(
            @PathVariable UUID businessId,
            @PathVariable UUID sourceBranchId,
            @PathVariable UUID transferId) {

        StockTransferResponse response =
                stockTransferService.receiveTransfer(businessId, transferId);

        return ResponseEntity.ok(response);
    }

}
