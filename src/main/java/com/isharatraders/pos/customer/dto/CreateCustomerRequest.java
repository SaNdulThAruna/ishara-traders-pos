package com.isharatraders.pos.customer.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateCustomerRequest(

        @NotBlank(message = "Customer code must not be blank")
        @Size(max = 50, message = "Customer code must not exceed 50 characters")
        String customerCode,

        @NotBlank(message = "Customer name must not be blank")
        @Size(max = 150, message = "Customer name must not exceed 150 characters")
        String name,

        @Size(max = 20, message = "Phone number must not exceed 20 characters")
        String phone,

        @Email(message = "Email must be valid")
        @Size(max = 150, message = "Email must not exceed 150 characters")
        String email,

        String address,

        boolean creditEnabled,

        @DecimalMin(value = "0.00", message = "Credit limit must not be negative")
        BigDecimal creditLimit

) {
}
