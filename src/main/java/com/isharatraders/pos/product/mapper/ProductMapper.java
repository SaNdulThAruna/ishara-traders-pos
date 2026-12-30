package com.isharatraders.pos.product.mapper;

import com.isharatraders.pos.product.dto.ProductResponse;
import com.isharatraders.pos.product.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getBusiness().getId(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.getNameEnglish(),
                product.getNameSinhala(),
                product.getSku(),
                product.getBarcode(),
                product.getUnit(),
                product.getRetailPrice(),
                product.getOurPrice(),
                product.getWholesalePrice(),
                product.getCompanyCost(),
                product.getMinimumStockLevel(),
                product.getActive(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }

}
