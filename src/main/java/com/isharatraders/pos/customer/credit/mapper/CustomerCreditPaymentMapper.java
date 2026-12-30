package com.isharatraders.pos.customer.credit.mapper;

import com.isharatraders.pos.customer.credit.dto.CustomerCreditPaymentResponse;
import com.isharatraders.pos.customer.credit.entity.CustomerCreditPayment;
import org.springframework.stereotype.Component;

@Component
public class CustomerCreditPaymentMapper {

    public CustomerCreditPaymentResponse toResponse(CustomerCreditPayment payment) {
        return new CustomerCreditPaymentResponse(
                payment.getId(),
                payment.getBusiness().getId(),
                payment.getBranch().getId(),
                payment.getCustomer().getId(),
                payment.getPaymentNumber(),
                payment.getPaymentMethod(),
                payment.getAmount(),
                payment.getReferenceNumber(),
                payment.getNotes(),
                payment.getCreatedAt()
        );
    }

}
