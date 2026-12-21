package com.isharatraders.pos.purchaseorder.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record CreatePurchaseOrderRequest(

        @NotNull(message = "Branch ID is required")
        UUID branchId,

        @NotNull(message = "Supplier ID is required")
        UUID supplierId,

        @Size(max = 1000, message = "Notes cannot exceed 1000 characters")
        String notes,

        LocalDate expectedDeliveryDate,

        @NotEmpty(message = "Purchase order must contain at least one item")
        @Valid
        List<CreatePurchaseOrderItemRequest> items

) {
}
