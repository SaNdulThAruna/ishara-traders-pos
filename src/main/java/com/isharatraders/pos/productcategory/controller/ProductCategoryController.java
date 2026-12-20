package com.isharatraders.pos.productcategory.controller;

import com.isharatraders.pos.productcategory.dto.CreateProductCategoryRequest;
import com.isharatraders.pos.productcategory.dto.ProductCategoryResponse;
import com.isharatraders.pos.productcategory.service.ProductCategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/businesses/{businessId}/product-categories")
@RequiredArgsConstructor
public class ProductCategoryController {

    private final ProductCategoryService productCategoryService;

    @PostMapping
    public ProductCategoryResponse createCategory(
            @PathVariable UUID businessId,
            @Valid @RequestBody CreateProductCategoryRequest request
    ) {
        return productCategoryService.createCategory(businessId, request);
    }

    @GetMapping("/{categoryId}")
    public ProductCategoryResponse getCategoryById(
            @PathVariable UUID businessId,
            @PathVariable UUID categoryId
    ) {
        return productCategoryService.getCategoryById(businessId, categoryId);
    }

    @GetMapping
    public List<ProductCategoryResponse> getAllCategories(
            @PathVariable UUID businessId
    ) {
        return productCategoryService.getAllCategories(businessId);
    }

}
