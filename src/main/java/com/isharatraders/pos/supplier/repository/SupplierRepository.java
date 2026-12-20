package com.isharatraders.pos.supplier.repository;

import com.isharatraders.pos.supplier.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SupplierRepository extends JpaRepository<Supplier, UUID> {

    boolean existsByBusinessIdAndSupplierCode(
            UUID businessId,
            String supplierCode
    );

    Optional<Supplier> findByIdAndBusinessId(
            UUID id,
            UUID businessId
    );

    List<Supplier> findAllByBusinessIdOrderByNameAsc(
            UUID businessId
    );


}
