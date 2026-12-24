package com.isharatraders.pos.goodsreceipt.controller;


import com.isharatraders.pos.goodsreceipt.dto.CreateGoodsReceiptRequest;
import com.isharatraders.pos.goodsreceipt.dto.GoodsReceiptResponse;
import com.isharatraders.pos.goodsreceipt.service.GoodsReceiptService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/businesses/{businessId}/goods-receipts")
@RequiredArgsConstructor
public class GoodsReceiptController {

    private final GoodsReceiptService goodsReceiptService;

    @PostMapping
    public ResponseEntity<GoodsReceiptResponse> createGoodsReceipt(
            @PathVariable UUID businessId,
            @Valid @RequestBody CreateGoodsReceiptRequest request
    ) {
        GoodsReceiptResponse response =
                goodsReceiptService.createGoodsReceipt(businessId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
