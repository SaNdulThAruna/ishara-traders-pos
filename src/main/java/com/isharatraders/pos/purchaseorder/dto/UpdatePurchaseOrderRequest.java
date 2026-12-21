package com.isharatraders.pos.purchaseorder.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record UpdatePurchaseOrderRequest(
        @NotNull
        UUID branchId,

        @NotNull
        UUID supplierId,

        @Size(max = 1000)
        String notes,

        LocalDate expectedDeliveryDate,

        @NotEmpty
        @Valid
        List<CreatePurchaseOrderItemRequest> items

) {
}
