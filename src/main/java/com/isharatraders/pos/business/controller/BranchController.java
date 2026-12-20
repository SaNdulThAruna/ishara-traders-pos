package com.isharatraders.pos.business.controller;

import com.isharatraders.pos.business.dto.BranchResponse;
import com.isharatraders.pos.business.dto.CreateBranchRequest;
import com.isharatraders.pos.business.service.BranchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class BranchController {

    private final BranchService branchService;


    @PostMapping("/businesses/{businessId}/branches")
    public ResponseEntity<BranchResponse> createBranch(
            @PathVariable UUID businessId,
            @Valid @RequestBody CreateBranchRequest createBranchRequest) {

        BranchResponse response = branchService.createBranch(businessId, createBranchRequest);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);

    }

    @GetMapping("/businesses/{businessId}/branches")
    public ResponseEntity<List<BranchResponse>> getBranchesByBusinessId(
            @PathVariable UUID businessId)
    {
        List<BranchResponse> response = branchService.getBranchesByBusinessId(businessId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/branches/{branchId}")
    public ResponseEntity<BranchResponse> getBranchById(@PathVariable UUID branchId){
        BranchResponse response = branchService.getBranchById(branchId);
        return ResponseEntity.ok(response);
    }
}
