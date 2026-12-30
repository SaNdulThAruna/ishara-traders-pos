package com.isharatraders.pos.customer.credit.controller;

import com.isharatraders.pos.customer.credit.dto.CreateCustomerCreditPaymentRequest;
import com.isharatraders.pos.customer.credit.dto.CustomerCreditPaymentAllocationResponse;
import com.isharatraders.pos.customer.credit.dto.CustomerCreditPaymentResponse;
import com.isharatraders.pos.customer.credit.dto.CustomerCreditStatementEntryResponse;
import com.isharatraders.pos.customer.credit.service.CustomerCreditPaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customer-credit-payments")
@RequiredArgsConstructor
public class CustomerCreditPaymentController {

    private final CustomerCreditPaymentService customerCreditPaymentService;

    @PostMapping
    public ResponseEntity<CustomerCreditPaymentResponse> createCreditPayment(
            @Valid @RequestBody CreateCustomerCreditPaymentRequest request
    ) {
        CustomerCreditPaymentResponse response =
                customerCreditPaymentService.createCreditPayment(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @GetMapping("/businesses/{businessId}/customers/{customerId}")
    public ResponseEntity<List<CustomerCreditPaymentResponse>> getCustomerCreditPaymentHistory(
            @PathVariable UUID businessId,
            @PathVariable UUID customerId
    ) {
        List<CustomerCreditPaymentResponse> response =
                customerCreditPaymentService.getCustomerCreditPaymentHistory(
                        businessId,
                        customerId
                );

        return ResponseEntity.ok(response);
    }


    @GetMapping("/{paymentId}/allocations")
    public ResponseEntity<List<CustomerCreditPaymentAllocationResponse>> getPaymentAllocations(
            @PathVariable UUID paymentId
    ) {
        List<CustomerCreditPaymentAllocationResponse> response =
                customerCreditPaymentService.getPaymentAllocations(paymentId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/businesses/{businessId}/branches/{branchId}/customers/{customerId}/statement")
    public ResponseEntity<List<CustomerCreditStatementEntryResponse>> getCustomerCreditStatement(
            @PathVariable UUID businessId,
            @PathVariable UUID branchId,
            @PathVariable UUID customerId
    ) {
        List<CustomerCreditStatementEntryResponse> response =
                customerCreditPaymentService.getCustomerCreditStatement(
                        businessId,
                        branchId,
                        customerId
                );

        return ResponseEntity.ok(response);
    }

}
