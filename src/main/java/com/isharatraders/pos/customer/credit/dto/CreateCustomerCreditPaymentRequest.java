package com.isharatraders.pos.customer.credit.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateCustomerCreditPaymentRequest(

        @NotNull(message = "Business ID is required")
        UUID businessId,

        @NotNull(message = "Branch ID is required")
        UUID branchId,

        @NotNull(message = "Customer ID is required")
        UUID customerId,

        @NotNull(message = "Payment method is required")
        String paymentMethod,

        @NotNull(message = "Payment amount is required")
        @DecimalMin(value = "0.01", message = "Payment amount must be greater than zero")
        BigDecimal amount,

        @Size(max = 100, message = "Reference number must not exceed 100 characters")
        String referenceNumber,

        @Size(max = 500, message = "Notes must not exceed 500 characters")
        String notes

) {
}
