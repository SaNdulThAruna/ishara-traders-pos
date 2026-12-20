package com.isharatraders.pos.productcategory.mapper;

import com.isharatraders.pos.productcategory.dto.ProductCategoryResponse;
import com.isharatraders.pos.productcategory.entity.ProductCategory;
import org.springframework.stereotype.Component;

@Component
public class ProductCategoryMapper {

    public ProductCategoryResponse toResponse(ProductCategory category) {
        return new ProductCategoryResponse(
                category.getId(),
                category.getBusiness().getId(),
                category.getName(),
                category.getDescription(),
                category.getActive(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }

}
