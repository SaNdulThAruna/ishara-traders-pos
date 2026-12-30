package com.isharatraders.pos.customer.credit.repository;

import com.isharatraders.pos.customer.credit.entity.CustomerCreditPayment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CustomerCreditPaymentRepository extends JpaRepository<CustomerCreditPayment, UUID> {

    List<CustomerCreditPayment> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);

    List<CustomerCreditPayment> findByBusinessIdOrderByCreatedAtDesc(UUID businessId);

    List<CustomerCreditPayment> findByBusinessIdAndCustomerIdOrderByCreatedAtDesc(
            UUID businessId,
            UUID customerId
    );

    List<CustomerCreditPayment> findByBusinessIdAndBranchIdAndCustomerIdOrderByCreatedAtAsc(
            UUID businessId,
            UUID branchId,
            UUID customerId
    );

}
