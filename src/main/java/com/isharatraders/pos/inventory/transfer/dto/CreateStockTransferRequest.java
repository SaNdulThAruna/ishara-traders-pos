package com.isharatraders.pos.inventory.transfer.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record CreateStockTransferRequest(

        @NotNull(message = "Destination branch ID is required")
        UUID destinationBranchId,

        @NotEmpty(message = "At least one transfer item is required")
        @Valid
        List<StockTransferItemRequest> items,

        @Size(max = 2000, message = "Notes must not exceed 2000 characters")
        String notes

) {
}
