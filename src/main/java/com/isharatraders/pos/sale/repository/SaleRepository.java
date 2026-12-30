package com.isharatraders.pos.sale.repository;

import com.isharatraders.pos.sale.entity.Sale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SaleRepository extends JpaRepository<Sale, UUID> {

    boolean existsByBusinessIdAndSaleNumber(UUID businessId, String saleNumber);

    Optional<Sale> findByIdAndBusinessId(UUID saleId, UUID businessId);

    List<Sale> findAllByBusinessIdOrderByCreatedAtDesc(UUID businessId);

    List<Sale> findAllByBranchIdAndBusinessIdOrderByCreatedAtDesc(
            UUID branchId,
            UUID businessId
    );

    Page<Sale> findAllByBusinessId(UUID businessId, Pageable pageable);

    Page<Sale> findAllByBranchIdAndBusinessId(
            UUID branchId,
            UUID businessId,
            Pageable pageable
    );


    @Query("""
            SELECT s
            FROM Sale s
            WHERE s.business.id = :businessId
              AND s.createdAt >= COALESCE(:fromDate, s.createdAt)
              AND s.createdAt <= COALESCE(:toDate, s.createdAt)
              AND s.paymentType = COALESCE(:paymentType, s.paymentType)
              AND s.status = COALESCE(:status, s.status)
            """)
    Page<Sale> findSalesWithFilters(
            @Param("businessId") UUID businessId,
            @Param("fromDate") OffsetDateTime fromDate,
            @Param("toDate") OffsetDateTime toDate,
            @Param("paymentType") String paymentType,
            @Param("status") String status,
            Pageable pageable
    );


    @Query("""
            SELECT s
            FROM Sale s
            WHERE s.business.id = :businessId
              AND s.branch.id = :branchId
              AND s.customer.id = :customerId
              AND s.paymentType = 'CREDIT'
              AND s.balanceDue > 0
            ORDER BY s.createdAt ASC
            """)
    List<Sale> findUnpaidCreditSalesFifo(
            @Param("businessId") UUID businessId,
            @Param("branchId") UUID branchId,
            @Param("customerId") UUID customerId
    );


    List<Sale> findByBusinessIdAndBranchIdAndCustomerIdAndPaymentTypeOrderByCreatedAtAsc(
            UUID businessId,
            UUID branchId,
            UUID customerId,
            String paymentType
    );


}
