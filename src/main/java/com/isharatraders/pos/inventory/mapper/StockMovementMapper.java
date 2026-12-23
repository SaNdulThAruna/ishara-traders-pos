package com.isharatraders.pos.inventory.mapper;

import com.isharatraders.pos.inventory.dto.StockMovementResponse;
import com.isharatraders.pos.inventory.entity.StockMovement;
import org.springframework.stereotype.Component;

@Component
public class StockMovementMapper {

    public StockMovementResponse toResponse(StockMovement stockMovement) {
        return new StockMovementResponse(
                stockMovement.getId(),
                stockMovement.getBusiness().getId(),
                stockMovement.getBranch().getId(),
                stockMovement.getBranch().getName(),
                stockMovement.getProduct().getId(),
                stockMovement.getProduct().getNameEnglish(),
                stockMovement.getProduct().getSku(),
                stockMovement.getInventory().getId(),
                stockMovement.getMovementType(),
                stockMovement.getQuantity(),
                stockMovement.getQuantityBefore(),
                stockMovement.getQuantityAfter(),
                stockMovement.getReferenceType(),
                stockMovement.getReferenceId(),
                stockMovement.getReason(),
                stockMovement.getNotes(),
                stockMovement.getCreatedAt()
        );
    }

}
