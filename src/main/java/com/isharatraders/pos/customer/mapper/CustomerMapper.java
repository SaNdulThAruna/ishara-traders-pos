package com.isharatraders.pos.customer.mapper;

import com.isharatraders.pos.customer.dto.CreateCustomerRequest;
import com.isharatraders.pos.customer.dto.CustomerResponse;
import com.isharatraders.pos.customer.dto.UpdateCustomerRequest;
import com.isharatraders.pos.customer.entity.Customer;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class CustomerMapper {

    public Customer toEntity(CreateCustomerRequest request) {

        Customer customer = new Customer();

        customer.setCustomerCode(request.customerCode());
        customer.setName(request.name().trim());
        customer.setPhone(request.phone());
        customer.setEmail(request.email());
        customer.setAddress(request.address());
        customer.setCreditEnabled(request.creditEnabled());
        customer.setCreditLimit(
                request.creditLimit() != null
                        ? request.creditLimit()
                        : BigDecimal.ZERO
        );

        return customer;
    }

    public CustomerResponse toResponse(Customer customer) {

        BigDecimal availableCredit = customer.isCreditEnabled()
                ? customer.getCreditLimit()
                  .subtract(customer.getOutstandingBalance())
                : BigDecimal.ZERO;

        return new CustomerResponse(
                customer.getId(),
                customer.getBusiness().getId(),
                customer.getCustomerCode(),
                customer.getName(),
                customer.getPhone(),
                customer.getEmail(),
                customer.getAddress(),
                customer.isCreditEnabled(),
                customer.getCreditLimit(),
                customer.getOutstandingBalance(),
                availableCredit,
                customer.isActive(),
                customer.getCreatedAt(),
                customer.getUpdatedAt()
        );
    }

    public void updateEntity(
            Customer customer,
            UpdateCustomerRequest request
    ) {

        customer.setName(request.name().trim());
        customer.setPhone(request.phone());
        customer.setEmail(request.email());
        customer.setAddress(request.address());
        customer.setCreditEnabled(request.creditEnabled());

        customer.setCreditLimit(
                request.creditLimit() != null
                        ? request.creditLimit()
                        : BigDecimal.ZERO
        );
    }

}
