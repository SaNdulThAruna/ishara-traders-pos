package com.isharatraders.pos.business.service;

import com.isharatraders.pos.business.entity.Branch;
import com.isharatraders.pos.business.entity.Business;
import com.isharatraders.pos.business.repository.BranchRepository;
import com.isharatraders.pos.business.repository.BusinessRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class BranchService {

    private final BranchRepository branchRepository;
    private final BusinessRepository businessRepository;

    public Branch createBranch(UUID businessId, Branch branch) {

        Business business = businessRepository.findById(businessId).orElseThrow(
                () -> new RuntimeException("Business not found with ID: " + businessId)
        );

        if (branchRepository.existsByBusiness_IdAndCode(businessId, branch.getCode())) {
            throw new RuntimeException(
                    "Branch code already exists for this business: " + branch.getCode()
            );
        }


        branch.setBusiness(business);
        return branchRepository.save(branch);
    }

    @Transactional(readOnly = true)
    public Branch getBranchById(UUID branchId) {
        return branchRepository.findById(branchId).orElseThrow(
                () -> new RuntimeException("Branch not found with ID: " + branchId)
        );
    }

    @Transactional(readOnly = true)
    public List<Branch> getBranchesByBusiness_Id(UUID businessId) {
        return branchRepository.findByBusiness_Id(businessId);
    }

}
