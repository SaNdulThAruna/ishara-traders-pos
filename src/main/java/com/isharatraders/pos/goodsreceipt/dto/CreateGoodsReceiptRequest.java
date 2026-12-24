package com.isharatraders.pos.goodsreceipt.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record CreateGoodsReceiptRequest(

        @NotNull(message = "Purchase order ID is required")
        UUID purchaseOrderId,

        @Size(max = 1000, message = "Notes must not exceed 1000 characters")
        String notes,

        @NotEmpty(message = "At least one goods receipt item is required")
        @Valid
        List<CreateGoodsReceiptItemRequest> items

) {
}
