package com.isharatraders.pos.business.repository;

import com.isharatraders.pos.business.entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BranchRepository extends JpaRepository<Branch, UUID> {

    List<Branch> findByBusiness_Id(UUID businessId);

    boolean existsByBusiness_IdAndCode(UUID businessId, String code);

    Optional<Branch> findByIdAndBusiness_Id(
            UUID id,
            UUID businessId
    );

}
