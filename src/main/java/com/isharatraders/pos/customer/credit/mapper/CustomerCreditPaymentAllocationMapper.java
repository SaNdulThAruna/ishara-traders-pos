package com.isharatraders.pos.customer.credit.mapper;

import com.isharatraders.pos.customer.credit.dto.CustomerCreditPaymentAllocationResponse;
import com.isharatraders.pos.customer.credit.entity.CustomerCreditPaymentAllocation;
import org.springframework.stereotype.Component;

@Component
public class CustomerCreditPaymentAllocationMapper {

    public CustomerCreditPaymentAllocationResponse toResponse(
            CustomerCreditPaymentAllocation allocation
    ) {
        return new CustomerCreditPaymentAllocationResponse(
                allocation.getId(),
                allocation.getCreditPayment().getId(),
                allocation.getSale().getId(),
                allocation.getAllocatedAmount(),
                allocation.getCreatedAt()
        );
    }

}
