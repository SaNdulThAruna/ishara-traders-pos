package com.isharatraders.pos.business.service;

import com.isharatraders.pos.business.dto.BranchResponse;
import com.isharatraders.pos.business.dto.CreateBranchRequest;
import com.isharatraders.pos.business.entity.Branch;
import com.isharatraders.pos.business.entity.Business;
import com.isharatraders.pos.business.mapper.BranchMapper;
import com.isharatraders.pos.business.repository.BranchRepository;
import com.isharatraders.pos.business.repository.BusinessRepository;
import com.isharatraders.pos.common.exception.BusinessException;
import com.isharatraders.pos.common.exception.ResourceNotFoundException;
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

    public BranchResponse createBranch(UUID businessId, CreateBranchRequest request) {

        Business business = businessRepository.findById(businessId).orElseThrow(
                () -> new ResourceNotFoundException("Business not found with ID: " + businessId)
        );

        if (branchRepository.existsByBusiness_IdAndCode(businessId, request.getCode())) {
            throw new BusinessException(
                    "Branch code already exists for this business: " + request.getCode()
            );
        }


        Branch branch = BranchMapper.toEntity(request);
        branch.setBusiness(business);

        Branch savedBranch = branchRepository.save(branch);

        return BranchMapper.toResponse(savedBranch);
    }

    @Transactional(readOnly = true)
    public BranchResponse getBranchById(UUID branchId) {

        Branch branch = branchRepository.findById(branchId).orElseThrow(
                () -> new ResourceNotFoundException("Branch not found with ID: " + branchId)
        );
        return BranchMapper.toResponse(branch);

    }

    @Transactional(readOnly = true)
    public List<BranchResponse> getBranchesByBusinessId(UUID businessId) {
        if (!businessRepository.existsById(businessId)) {
            throw new ResourceNotFoundException("Business not found with ID: " + businessId);
        }

        return branchRepository.findByBusiness_Id(businessId)
                .stream()
                .map(BranchMapper::toResponse)
                .toList();
    }

}
