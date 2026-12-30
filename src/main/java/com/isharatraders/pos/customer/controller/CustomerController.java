package com.isharatraders.pos.customer.controller;

import com.isharatraders.pos.customer.dto.CreateCustomerRequest;
import com.isharatraders.pos.customer.dto.CustomerResponse;
import com.isharatraders.pos.customer.dto.UpdateCustomerCreditLimitRequest;
import com.isharatraders.pos.customer.dto.UpdateCustomerRequest;
import com.isharatraders.pos.customer.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/api/v1/businesses/{businessId}/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(
            @PathVariable UUID businessId,
            @Valid @RequestBody CreateCustomerRequest request
    ) {

        CustomerResponse customer = customerService.createCustomer(businessId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(customer);

    }

    @GetMapping("/{customerId}")
    public ResponseEntity<CustomerResponse> getCustomer(
            @PathVariable UUID businessId,
            @PathVariable UUID customerId
    ) {
        CustomerResponse customer = customerService.getCustomer(businessId, customerId);
        return ResponseEntity.ok(customer);
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers(
            @PathVariable UUID businessId
    ) {
        List<CustomerResponse> customers = customerService.getAllCustomers(businessId);
        return ResponseEntity.ok(customers);
    }

    @PutMapping("/{customerId}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable UUID businessId,
            @PathVariable UUID customerId,
            @Valid @RequestBody UpdateCustomerRequest request
    ) {

        CustomerResponse customerResponse = customerService.updateCustomer(
                businessId,
                customerId,
                request
        );
        return ResponseEntity.ok(customerResponse);
    }

    @PatchMapping("/{customerId}/credit-limit")
    public ResponseEntity<CustomerResponse> updateCustomerCreditLimit(
            @PathVariable UUID businessId,
            @PathVariable UUID customerId,
            @Valid @RequestBody UpdateCustomerCreditLimitRequest request
    ) {
        CustomerResponse customerResponse =
                customerService.updateCustomerCreditLimit(
                        businessId,
                        customerId,
                        request
                );

        return ResponseEntity.ok(customerResponse);
    }

}
