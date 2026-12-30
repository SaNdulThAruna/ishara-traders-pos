package com.isharatraders.pos.product.service;

import com.isharatraders.pos.business.entity.Business;
import com.isharatraders.pos.business.repository.BusinessRepository;
import com.isharatraders.pos.common.exception.BusinessException;
import com.isharatraders.pos.common.exception.ResourceNotFoundException;
import com.isharatraders.pos.product.dto.CreateProductRequest;
import com.isharatraders.pos.product.dto.ProductResponse;
import com.isharatraders.pos.product.entity.Product;
import com.isharatraders.pos.product.mapper.ProductMapper;
import com.isharatraders.pos.product.repository.ProductRepository;
import com.isharatraders.pos.productcategory.entity.ProductCategory;
import com.isharatraders.pos.productcategory.repository.ProductCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final BusinessRepository businessRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final ProductMapper productMapper;

    private String normalizeOptionalValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    private void validatePricing(CreateProductRequest request) {

        BigDecimal retailPrice = request.retailPrice();
        BigDecimal ourPrice = request.ourPrice();
        BigDecimal wholesalePrice = request.wholesalePrice();
        BigDecimal companyCost = request.companyCost();

        if (ourPrice != null && ourPrice.compareTo(retailPrice) > 0) {
            throw new BusinessException(
                    "Our Price cannot be greater than Retail Price"
            );
        }

        if (wholesalePrice != null && ourPrice != null
                && wholesalePrice.compareTo(ourPrice) > 0) {
            throw new BusinessException(
                    "Wholesale Price cannot be greater than Our Price"
            );
        }

        if (companyCost != null && companyCost.compareTo(retailPrice) > 0) {
            throw new BusinessException(
                    "Company Cost cannot be greater than Retail Price"
            );
        }
    }

    @Transactional
    public ProductResponse createProduct(
            UUID businessId,
            CreateProductRequest request
    ) {

        // 1. Verify business exists
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Business with id " + businessId + " not found"
                        )
                );

        // 2. Verify category belongs to the business
        ProductCategory category = productCategoryRepository
                .findByIdAndBusinessId(request.categoryId(), businessId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product category not found with ID: "
                                        + request.categoryId()
                        )
                );

        // 3. Normalize optional values
        String sku = normalizeOptionalValue(request.sku());
        String barcode = normalizeOptionalValue(request.barcode());

        // 4. Validate pricing
        validatePricing(request);

        // 5. Check duplicate SKU
        if (sku != null
                && productRepository.existsByBusinessIdAndSku(businessId, sku)) {

            throw new BusinessException(
                    "SKU already exists for this business: " + sku
            );
        }

        // 6. Check duplicate barcode
        if (barcode != null
                && productRepository.existsByBusinessIdAndBarcode(
                businessId,
                barcode
        )) {

            throw new BusinessException(
                    "Barcode already exists for this business: " + barcode
            );
        }

        // 7. Create product
        Product product = new Product();

        product.setBusiness(business);
        product.setCategory(category);
        product.setNameEnglish(request.nameEnglish());
        product.setNameSinhala(request.nameSinhala());
        product.setSku(sku);
        product.setBarcode(barcode);
        product.setUnit(request.unit());

        product.setRetailPrice(request.retailPrice());
        product.setOurPrice(request.ourPrice());
        product.setWholesalePrice(request.wholesalePrice());
        product.setCompanyCost(request.companyCost());

        product.setMinimumStockLevel(
                request.minimumStockLevel() != null
                        ? request.minimumStockLevel()
                        : BigDecimal.ZERO
        );

        product.setActive(true);

        // 8. Save and map response
        Product savedProduct = productRepository.saveAndFlush(product);

        return productMapper.toResponse(savedProduct);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(
            UUID businessId,
            UUID productId
    ) {

        Product product = productRepository
                .findByIdAndBusinessId(productId, businessId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product with id " + productId + " not found"
                        )
                );

        return productMapper.toResponse(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts(UUID businessId) {

        // Verify business exists
        if (!businessRepository.existsById(businessId)) {
            throw new ResourceNotFoundException(
                    "Business not found with ID: " + businessId
            );
        }

        // Retrieve all products for the business
        List<Product> products =
                productRepository.findAllByBusinessId(businessId);

        // Map entities to response DTOs
        return products.stream()
                .map(productMapper::toResponse)
                .toList();
    }
}
