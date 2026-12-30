package com.isharatraders.pos.customer.repository;

import com.isharatraders.pos.customer.entity.Customer;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository extends JpaRepository<Customer, UUID> {

    boolean existsByBusinessIdAndCustomerCode(
            UUID businessId,
            String customerCode
    );

    Optional<Customer> findByIdAndBusinessId(
            UUID id,
            UUID businessId
    );

    List<Customer> findAllByBusinessIdOrderByNameAsc(
            UUID businessId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT c
            FROM Customer c
            WHERE c.id = :customerId
              AND c.business.id = :businessId
            """)
    Optional<Customer> findByIdAndBusinessIdForUpdate(
            @Param("customerId") UUID customerId,
            @Param("businessId") UUID businessId
    );

}
