package com.isharatraders.pos.supplier.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateSupplierRequest(
        @NotBlank(message = "Supplier code must not be blank")
        @Size(max = 50, message = "Supplier code must not exceed 50 characters")
        String supplierCode,

        @NotBlank(message = "Supplier name must not be blank")
        @Size(max = 150, message = "Supplier name must not exceed 150 characters")
        String name,

        @Size(max = 100, message = "Contact person must not exceed 100 characters")
        String contactPerson,

        @Size(max = 20, message = "Phone number must not exceed 20 characters")
        String phone,

        @Email(message = "Email must be valid")
        @Size(max = 150, message = "Email must not exceed 150 characters")
        String email,

        String address
) {
}
