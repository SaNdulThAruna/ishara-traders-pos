package com.isharatraders.pos.product.controller;

import com.isharatraders.pos.product.dto.CreateProductRequest;
import com.isharatraders.pos.product.dto.ProductResponse;
import com.isharatraders.pos.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/businesses/{businessId}/products")
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @PathVariable UUID businessId,
            @Valid @RequestBody CreateProductRequest request
    ) {

        ProductResponse product = productService.createProduct(businessId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(product);

    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts(
            @PathVariable UUID businessId
    ) {
        List<ProductResponse> responses = productService.getAllProducts(businessId);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ProductResponse> getProductById(
            @PathVariable UUID businessId,
            @PathVariable UUID productId
    ) {
        ProductResponse response = productService.getProductById(businessId, productId);
        return ResponseEntity.ok(response);
    }

}
