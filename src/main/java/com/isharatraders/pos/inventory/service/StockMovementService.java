package com.isharatraders.pos.inventory.service;

import com.isharatraders.pos.inventory.dto.StockMovementResponse;
import com.isharatraders.pos.inventory.mapper.StockMovementMapper;
import com.isharatraders.pos.inventory.repository.StockMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StockMovementService {

    private final StockMovementRepository stockMovementRepository;
    private final StockMovementMapper stockMovementMapper;

    public List<StockMovementResponse> getMovementsByBranch(
            UUID businessId,
            UUID branchId
    ) {
        return stockMovementRepository
                .findAllByBusiness_IdAndBranch_IdOrderByCreatedAtDesc(
                        businessId,
                        branchId
                )
                .stream()
                .map(stockMovementMapper::toResponse)
                .toList();
    }

}
