package com.isharatraders.pos.sale.mapper;

import com.isharatraders.pos.sale.dto.SaleItemResponse;
import com.isharatraders.pos.sale.dto.SaleResponse;
import com.isharatraders.pos.sale.entity.Sale;
import com.isharatraders.pos.sale.entity.SaleItem;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SaleMapper {

    public SaleResponse toResponse(Sale sale, List<SaleItemResponse> items) {
        return new SaleResponse(
                sale.getId(),
                sale.getBusiness().getId(),
                sale.getBranch().getId(),
                sale.getCustomer() != null ? sale.getCustomer().getId() : null,
                sale.getSaleNumber(),
                sale.getPaymentType(),
                sale.getSubtotal(),
                sale.getDiscountAmount(),
                sale.getTaxAmount(),
                sale.getTotalAmount(),
                sale.getPaidAmount(),
                sale.getChangeAmount(),
                sale.getBalanceDue(),
                sale.getStatus(),
                sale.getNotes(),
                sale.getCreatedAt(),
                items
        );
    }

    public SaleItemResponse toItemResponse(SaleItem saleItem) {

        return new SaleItemResponse(
                saleItem.getId(),
                saleItem.getProduct().getId(),
                saleItem.getProductName(),
                saleItem.getProductSku(),
                saleItem.getProductBarcode(),
                saleItem.getQuantity(),
                saleItem.getUnitPrice(),
                saleItem.getUnitCost(),
                saleItem.getTotalCost(),
                saleItem.getDiscountAmount(),
                saleItem.getTotalAmount()
        );
    }

}
