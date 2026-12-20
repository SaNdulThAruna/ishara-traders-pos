package com.isharatraders.pos.productcategory.controller;

import com.isharatraders.pos.productcategory.dto.CreateProductCategoryRequest;
import com.isharatraders.pos.productcategory.dto.ProductCategoryResponse;
import com.isharatraders.pos.productcategory.service.ProductCategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/businesses/{businessId}/product-categories")
@RequiredArgsConstructor
public class ProductCategoryController {

    private final ProductCategoryService productCategoryService;

    @PostMapping
    public ResponseEntity<ProductCategoryResponse> createCategory(
            @PathVariable UUID businessId,
            @Valid @RequestBody CreateProductCategoryRequest request
    ) {

        ProductCategoryResponse response = productCategoryService.createCategory(businessId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{categoryId}")
    public ResponseEntity<ProductCategoryResponse> getCategoryById(
            @PathVariable UUID businessId,
            @PathVariable UUID categoryId
    ) {

        ProductCategoryResponse response = productCategoryService.getCategoryById(businessId, categoryId);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<ProductCategoryResponse>> getAllCategories(
            @PathVariable UUID businessId
    ) {

        List<ProductCategoryResponse> responses = productCategoryService.getAllCategories(businessId);

        return ResponseEntity.ok(responses);
    }

}
