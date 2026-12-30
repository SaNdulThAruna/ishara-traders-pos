package com.isharatraders.pos.product.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateProductRequest(

        @NotNull(message = "Category ID is required")
        UUID categoryId,

        @NotBlank(message = "English product name is required")
        @Size(max = 150, message = "English product name must not exceed 150 characters")
        String nameEnglish,

        @Size(max = 150, message = "Sinhala product name must not exceed 150 characters")
        String nameSinhala,

        @Size(max = 50, message = "SKU must not exceed 50 characters")
        String sku,

        @Size(max = 100, message = "Barcode must not exceed 100 characters")
        String barcode,

        @NotBlank(message = "Unit is required")
        @Size(max = 30, message = "Unit must not exceed 30 characters")
        String unit,

        @NotNull(message = "Retail price is required")
        @DecimalMin(value = "0.00", message = "Retail price must be zero or greater")
        BigDecimal retailPrice,

        @DecimalMin(value = "0.00", message = "Our price must be zero or greater")
        BigDecimal ourPrice,

        @DecimalMin(value = "0.00", message = "Wholesale price must be zero or greater")
        BigDecimal wholesalePrice,

        @DecimalMin(value = "0.00", message = "Company cost must be zero or greater")
        BigDecimal companyCost,

        @DecimalMin(value = "0.000", message = "Minimum stock level must be zero or greater")
        BigDecimal minimumStockLevel

) {
}
