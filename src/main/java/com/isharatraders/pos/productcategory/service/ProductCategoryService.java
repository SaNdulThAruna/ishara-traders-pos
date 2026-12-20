package com.isharatraders.pos.productcategory.service;

import com.isharatraders.pos.business.entity.Business;
import com.isharatraders.pos.business.repository.BusinessRepository;
import com.isharatraders.pos.common.exception.BusinessException;
import com.isharatraders.pos.common.exception.ResourceNotFoundException;
import com.isharatraders.pos.productcategory.dto.CreateProductCategoryRequest;
import com.isharatraders.pos.productcategory.dto.ProductCategoryResponse;
import com.isharatraders.pos.productcategory.entity.ProductCategory;
import com.isharatraders.pos.productcategory.mapper.ProductCategoryMapper;
import com.isharatraders.pos.productcategory.repository.ProductCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductCategoryService {

    private final ProductCategoryRepository productCategoryRepository;
    private final BusinessRepository businessRepository;
    private final ProductCategoryMapper productCategoryMapper;

    @Transactional
    public ProductCategoryResponse createCategory(
            UUID businessId,
            CreateProductCategoryRequest request
    ) {

        Business business = businessRepository.findById(businessId).orElseThrow(
                () -> new ResourceNotFoundException("Business not found with ID: " + businessId)
        );

        boolean categoryExists = productCategoryRepository.existsByBusinessIdAndNameIgnoreCase(
                businessId,
                request.name()
        );

        if (categoryExists) {
            throw new BusinessException("Category already exists with name: " + request.name());
        }

        ProductCategory category = new ProductCategory();

        category.setBusiness(business);
        category.setName(request.name().trim());
        category.setDescription(request.description());
        category.setActive(true);

        ProductCategory savedCategory = productCategoryRepository.saveAndFlush(category);

        return productCategoryMapper.toResponse(savedCategory);
    }

    @Transactional(readOnly = true)
    public ProductCategoryResponse getCategoryById(
            UUID businessId,
            UUID categoryId
    ) {

        ProductCategory category =
                productCategoryRepository.findByIdAndBusinessId(
                        categoryId,
                        businessId
                ).orElseThrow(
                        () -> new ResourceNotFoundException(
                                "Product category not found with id: " + categoryId
                        )
                );

        return productCategoryMapper.toResponse(category);
    }

    @Transactional(readOnly = true)
    public List<ProductCategoryResponse> getAllCategories(
            UUID businessId
    ) {
        return productCategoryRepository.findAllByBusinessId(businessId)
                .stream()
                .map(productCategoryMapper::toResponse)
                .toList();
    }

}
