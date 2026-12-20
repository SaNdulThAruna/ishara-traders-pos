package com.isharatraders.pos.supplier.controller;

import com.isharatraders.pos.supplier.dto.CreateSupplierRequest;
import com.isharatraders.pos.supplier.dto.SupplierResponse;
import com.isharatraders.pos.supplier.dto.UpdateSupplierRequest;
import com.isharatraders.pos.supplier.service.SupplierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/businesses/{businessId}/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;

    @PostMapping
    public ResponseEntity<SupplierResponse> createSupplier(
            @PathVariable UUID businessId,
            @Valid @RequestBody CreateSupplierRequest request
    ) {

        SupplierResponse response = supplierService.createSupplier(businessId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{supplierId}")
    public ResponseEntity<SupplierResponse> getSupplierById(
            @PathVariable UUID businessId,
            @PathVariable UUID supplierId
    ) {

        SupplierResponse response = supplierService.getSupplier(supplierId, businessId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<SupplierResponse>> getAllSuppliers(
            @PathVariable UUID businessId
    ) {
        List<SupplierResponse> response =
                supplierService.getAllSuppliers(businessId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{supplierId}")
    public ResponseEntity<SupplierResponse> updateSupplier(
            @PathVariable UUID businessId,
            @PathVariable UUID supplierId,
            @Valid @RequestBody UpdateSupplierRequest request
    ) {

        SupplierResponse response = supplierService.updateSupplier(supplierId, businessId, request);

        return ResponseEntity.ok(response);
    }

}
