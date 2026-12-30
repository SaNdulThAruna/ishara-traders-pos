package com.isharatraders.pos.customer.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record UpdateCustomerCreditLimitRequest(

        @NotNull(message = "Credit enabled status must be provided")
        Boolean creditEnabled,

        @NotNull(message = "Credit limit must be provided")
        @DecimalMin(value = "0.00", message = "Credit limit cannot be negative")
        BigDecimal creditLimit

) {
}