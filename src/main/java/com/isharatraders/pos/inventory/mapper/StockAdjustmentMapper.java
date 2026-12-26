package com.isharatraders.pos.inventory.mapper;

import com.isharatraders.pos.inventory.dto.StockAdjustmentResponse;
import com.isharatraders.pos.inventory.entity.StockAdjustment;
import org.springframework.stereotype.Component;

@Component
public class StockAdjustmentMapper {

    public StockAdjustmentResponse toResponse(StockAdjustment stockAdjustment) {
        return new StockAdjustmentResponse(
                stockAdjustment.getId(),
                stockAdjustment.getBusiness().getId(),
                stockAdjustment.getBranch().getId(),
                stockAdjustment.getProduct().getId(),
                stockAdjustment.getDirection(),
                stockAdjustment.getQuantity(),
                stockAdjustment.getUnitCost(),
                stockAdjustment.getReason(),
                stockAdjustment.getNotes(),
                stockAdjustment.getCreatedAt()
        );
    }

}
