package com.isharatraders.pos.customer.service;

import com.isharatraders.pos.business.entity.Business;
import com.isharatraders.pos.business.repository.BusinessRepository;
import com.isharatraders.pos.common.exception.BusinessException;
import com.isharatraders.pos.common.exception.ResourceNotFoundException;
import com.isharatraders.pos.customer.dto.CreateCustomerRequest;
import com.isharatraders.pos.customer.dto.CustomerResponse;
import com.isharatraders.pos.customer.dto.UpdateCustomerCreditLimitRequest;
import com.isharatraders.pos.customer.dto.UpdateCustomerRequest;
import com.isharatraders.pos.customer.entity.Customer;
import com.isharatraders.pos.customer.mapper.CustomerMapper;
import com.isharatraders.pos.customer.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final BusinessRepository businessRepository;
    private final CustomerMapper customerMapper;

    public CustomerResponse createCustomer(
            UUID businessId,
            CreateCustomerRequest request
    ) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Business not found: " + businessId
                ));

        String customerCode = request.customerCode()
                .trim()
                .toUpperCase();

        if (customerRepository.existsByBusinessIdAndCustomerCode(
                businessId,
                customerCode
        )) {
            throw new BusinessException(
                    "Customer code already exists for this business: " + customerCode
            );
        }

        BigDecimal creditLimit = request.creditLimit() == null
                ? BigDecimal.ZERO
                : request.creditLimit();

        validateCreditSettings(
                request.creditEnabled(),
                creditLimit,
                BigDecimal.ZERO
        );

        Customer customer = customerMapper.toEntity(request);
        customer.setCustomerCode(customerCode);
        customer.setBusiness(business);
        customer.setCreditLimit(creditLimit);

        Customer savedCustomer = customerRepository.saveAndFlush(customer);

        return customerMapper.toResponse(savedCustomer);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomer(
            UUID businessId,
            UUID customerId
    ) {
        Customer customer = findCustomer(businessId, customerId);

        return customerMapper.toResponse(customer);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers(UUID businessId) {
        if (!businessRepository.existsById(businessId)) {
            throw new ResourceNotFoundException(
                    "Business not found: " + businessId
            );
        }

        return customerRepository
                .findAllByBusinessIdOrderByNameAsc(businessId)
                .stream()
                .map(customerMapper::toResponse)
                .toList();
    }

    public CustomerResponse updateCustomer(
            UUID businessId,
            UUID customerId,
            UpdateCustomerRequest request
    ) {
        Customer customer = findCustomer(businessId, customerId);

        BigDecimal creditLimit = request.creditLimit() == null
                ? BigDecimal.ZERO
                : request.creditLimit();

        validateCreditSettings(
                request.creditEnabled(),
                creditLimit,
                customer.getOutstandingBalance()
        );

        customerMapper.updateEntity(customer, request);
        customer.setCreditLimit(creditLimit);

        Customer updatedCustomer = customerRepository.saveAndFlush(customer);

        return customerMapper.toResponse(updatedCustomer);
    }

    private Customer findCustomer(
            UUID businessId,
            UUID customerId
    ) {
        return customerRepository.findByIdAndBusinessId(
                        customerId,
                        businessId
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found: " + customerId
                ));
    }

    private void validateCreditSettings(
            boolean creditEnabled,
            BigDecimal creditLimit,
            BigDecimal outstandingBalance
    ) {
        if (creditLimit.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(
                    "Credit limit cannot be negative"
            );
        }

        if (creditLimit.compareTo(outstandingBalance) < 0) {
            throw new BusinessException(
                    "Credit limit cannot be less than outstanding balance"
            );
        }

        if (!creditEnabled && outstandingBalance.compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessException(
                    "Cannot disable customer credit while outstanding balance exists"
            );
        }

        if (!creditEnabled && creditLimit.compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessException(
                    "Credit limit must be zero when customer credit is disabled"
            );
        }
    }


    public CustomerResponse updateCustomerCreditLimit(
            UUID businessId,
            UUID customerId,
            UpdateCustomerCreditLimitRequest request
    ) {
        Customer customer = findCustomer(businessId, customerId);

        BigDecimal creditLimit = request.creditLimit();

        validateCreditSettings(
                request.creditEnabled(),
                creditLimit,
                customer.getOutstandingBalance()
        );

        customer.setCreditEnabled(request.creditEnabled());
        customer.setCreditLimit(creditLimit);

        Customer updatedCustomer = customerRepository.saveAndFlush(customer);

        return customerMapper.toResponse(updatedCustomer);
    }

}
