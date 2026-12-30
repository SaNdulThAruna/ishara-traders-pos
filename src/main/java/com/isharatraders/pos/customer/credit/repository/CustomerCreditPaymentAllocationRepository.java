package com.isharatraders.pos.customer.credit.repository;

import com.isharatraders.pos.customer.credit.entity.CustomerCreditPaymentAllocation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CustomerCreditPaymentAllocationRepository
        extends JpaRepository<CustomerCreditPaymentAllocation, UUID> {

    List<CustomerCreditPaymentAllocation> findByCreditPaymentId(UUID creditPaymentId);

    List<CustomerCreditPaymentAllocation> findBySaleId(UUID saleId);

}
