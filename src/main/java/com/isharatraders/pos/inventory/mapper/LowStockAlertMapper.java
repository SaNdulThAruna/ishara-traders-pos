package com.isharatraders.pos.inventory.mapper;

import com.isharatraders.pos.inventory.dto.LowStockAlertResponse;
import com.isharatraders.pos.inventory.entity.Inventory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class LowStockAlertMapper {

    public LowStockAlertResponse toResponse(Inventory inventory) {

        BigDecimal currentStock = inventory.getQuantity();
        BigDecimal minimumStockLevel =
                inventory.getProduct().getMinimumStockLevel();

        BigDecimal shortageQuantity = minimumStockLevel
                .subtract(currentStock)
                .max(BigDecimal.ZERO);

        return new LowStockAlertResponse(
                inventory.getId(),
                inventory.getBranch().getId(),
                inventory.getBranch().getName(),
                inventory.getProduct().getId(),
                inventory.getProduct().getNameEnglish(),
                inventory.getProduct().getSku(),
                inventory.getProduct().getBarcode(),
                inventory.getProduct().getUnit(),
                currentStock,
                minimumStockLevel,
                shortageQuantity
        );
    }

}
