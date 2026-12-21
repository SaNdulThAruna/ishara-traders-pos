package com.isharatraders.pos.purchaseorder.controller;

import com.isharatraders.pos.purchaseorder.dto.CreatePurchaseOrderRequest;
import com.isharatraders.pos.purchaseorder.dto.PurchaseOrderResponse;
import com.isharatraders.pos.purchaseorder.dto.UpdatePurchaseOrderRequest;
import com.isharatraders.pos.purchaseorder.entity.PurchaseOrderStatus;
import com.isharatraders.pos.purchaseorder.service.PurchaseOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/businesses/{businessId}/purchase-orders")
@RequiredArgsConstructor
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    @PostMapping
    public ResponseEntity<PurchaseOrderResponse> createPurchaseOrder(
            @PathVariable UUID businessId,
            @Valid @RequestBody CreatePurchaseOrderRequest request
    ) {

        PurchaseOrderResponse response = purchaseOrderService.createPurchaseOrder(businessId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);

    }

    @GetMapping("/{purchaseOrderId}")
    public ResponseEntity<PurchaseOrderResponse> getPurchaseOrderById(
            @PathVariable UUID businessId,
            @PathVariable UUID purchaseOrderId
    ) {
        PurchaseOrderResponse response = purchaseOrderService
                .getPurchaseOrderById(businessId, purchaseOrderId);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<PurchaseOrderResponse>> getAllPurchaseOrders(
            @PathVariable UUID businessId
    ) {
        List<PurchaseOrderResponse> response =
                purchaseOrderService.getAllPurchaseOrders(businessId);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{purchaseOrderId}/submit")
    public ResponseEntity<PurchaseOrderResponse> submitPurchaseOrder(
            @PathVariable UUID businessId,
            @PathVariable UUID purchaseOrderId
    ) {
        PurchaseOrderResponse response =
                purchaseOrderService.submitPurchaseOrder(businessId, purchaseOrderId);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{purchaseOrderId}/confirm")
    public ResponseEntity<PurchaseOrderResponse> confirmPurchaseOrder(
            @PathVariable UUID businessId,
            @PathVariable UUID purchaseOrderId
    ) {
        PurchaseOrderResponse response =
                purchaseOrderService.confirmPurchaseOrder(businessId, purchaseOrderId);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{purchaseOrderId}/cancel")
    public ResponseEntity<PurchaseOrderResponse> cancelPurchaseOrder(
            @PathVariable UUID businessId,
            @PathVariable UUID purchaseOrderId
    ) {
        PurchaseOrderResponse response =
                purchaseOrderService.cancelPurchaseOrder(businessId, purchaseOrderId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{purchaseOrderId}")
    public ResponseEntity<PurchaseOrderResponse> updatePurchaseOrder(
            @PathVariable UUID businessId,
            @PathVariable UUID purchaseOrderId,
            @Valid @RequestBody UpdatePurchaseOrderRequest request
    ) {
        PurchaseOrderResponse response =
                purchaseOrderService.updatePurchaseOrder(
                        businessId,
                        purchaseOrderId,
                        request
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<PurchaseOrderResponse>> getPurchaseOrdersByStatus(
            @PathVariable UUID businessId,
            @PathVariable PurchaseOrderStatus status
    ) {
        List<PurchaseOrderResponse> response =
                purchaseOrderService.getPurchaseOrdersByStatus(businessId, status);

        return ResponseEntity.ok(response);
    }

}
