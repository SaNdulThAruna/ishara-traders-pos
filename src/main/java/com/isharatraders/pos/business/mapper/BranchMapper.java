package com.isharatraders.pos.business.mapper;

import com.isharatraders.pos.business.dto.BranchResponse;
import com.isharatraders.pos.business.dto.CreateBranchRequest;
import com.isharatraders.pos.business.entity.Branch;

public final class BranchMapper {

    private BranchMapper() {
    }

    public static Branch toEntity(CreateBranchRequest request) {

        Branch branch = new Branch();

        branch.setName(request.getName());
        branch.setCode(request.getCode());
        branch.setPhone(request.getPhone());
        branch.setAddress(request.getAddress());

        return branch;
    }

    public static BranchResponse toResponse(Branch branch) {
        BranchResponse response = new BranchResponse();

        response.setId(branch.getId());
        response.setBusinessId(branch.getBusiness().getId());
        response.setName(branch.getName());
        response.setCode(branch.getCode());
        response.setPhone(branch.getPhone());
        response.setAddress(branch.getAddress());
        response.setActive(branch.isActive());
        response.setCreatedAt(branch.getCreatedAt());
        response.setUpdatedAt(branch.getUpdatedAt());

        return response;
    }

}
