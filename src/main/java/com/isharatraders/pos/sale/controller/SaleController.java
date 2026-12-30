package com.isharatraders.pos.sale.controller;

import com.isharatraders.pos.common.exception.BusinessException;
import com.isharatraders.pos.sale.dto.CreateSaleRequest;
import com.isharatraders.pos.sale.dto.SaleHistoryResponse;
import com.isharatraders.pos.sale.dto.SaleResponse;
import com.isharatraders.pos.sale.service.SaleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/businesses/{businessId}/sales")
@RequiredArgsConstructor
public class SaleController {

    private final SaleService saleService;

    @PostMapping
    public ResponseEntity<SaleResponse> createSale(
            @PathVariable UUID businessId,
            @Valid @RequestBody CreateSaleRequest request
    ) {

        SaleResponse sale = saleService.createSale(businessId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(sale);
    }

    @GetMapping("/{saleId}")
    public ResponseEntity<SaleResponse> getSaleById(
            @PathVariable UUID businessId,
            @PathVariable UUID saleId
    ) {

        SaleResponse sale = saleService.getSaleById(businessId, saleId);
        return ResponseEntity.ok(sale);
    }


    @GetMapping
    public ResponseEntity<Page<SaleHistoryResponse>> getSaleHistory(
            @PathVariable UUID businessId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page must be >= 0 and size must be between 1 and 100"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Page<SaleHistoryResponse> sales =
                saleService.getSaleHistory(businessId, pageable);

        return ResponseEntity.ok(sales);
    }

    @GetMapping("/branches/{branchId}")
    public ResponseEntity<Page<SaleHistoryResponse>> getBranchSaleHistory(
            @PathVariable UUID businessId,
            @PathVariable UUID branchId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        if (page < 0) {
            throw new BusinessException("Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new BusinessException("Page size must be between 1 and 100");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        return ResponseEntity.ok(
                saleService.getBranchSaleHistory(businessId, branchId, pageable)
        );
    }

    @GetMapping("/history/filter")
    public ResponseEntity<Page<SaleHistoryResponse>> getFilteredSaleHistory(
            @PathVariable UUID businessId,
            @RequestParam(required = false) OffsetDateTime fromDate,
            @RequestParam(required = false) OffsetDateTime toDate,
            @RequestParam(required = false) String paymentType,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        if (page < 0) {
            throw new BusinessException("Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new BusinessException("Page size must be between 1 and 100");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        return ResponseEntity.ok(
                saleService.getFilteredSaleHistory(
                        businessId,
                        fromDate,
                        toDate,
                        paymentType,
                        status,
                        pageable
                )
        );
    }

}
