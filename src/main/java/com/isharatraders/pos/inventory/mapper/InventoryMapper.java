package com.isharatraders.pos.inventory.mapper;

import com.isharatraders.pos.inventory.dto.InventoryResponse;
import com.isharatraders.pos.inventory.entity.Inventory;
import org.springframework.stereotype.Component;

@Component
public class InventoryMapper {

    public InventoryResponse toResponse(Inventory inventory) {
        return new InventoryResponse(
                inventory.getId(),
                inventory.getBusiness().getId(),
                inventory.getBranch().getId(),
                inventory.getBranch().getName(),
                inventory.getProduct().getId(),
                inventory.getProduct().getNameEnglish(),
                inventory.getProduct().getSku(),
                inventory.getProduct().getUnit(),
                inventory.getQuantity(),
                inventory.getCreatedAt(),
                inventory.getUpdatedAt()
        );
    }

}
