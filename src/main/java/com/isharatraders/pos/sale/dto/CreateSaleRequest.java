package com.isharatraders.pos.sale.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CreateSaleRequest(

        @NotNull(message = "Branch ID is required")
        UUID branchId,

        UUID customerId,

        @NotBlank(message = "Payment type is required")
        String paymentType,

        @NotNull(message = "Paid amount is required")
        @DecimalMin(value = "0.00", message = "Paid amount cannot be negative")
        BigDecimal paidAmount,

        @DecimalMin(value = "0.00", message = "Discount amount cannot be negative")
        BigDecimal discountAmount,

        String notes,

        @NotEmpty(message = "Sale must contain at least one item")
        List<@Valid SaleItemRequest> items

) {
}
