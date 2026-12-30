package com.isharatraders.pos.sale.repository;

import com.isharatraders.pos.sale.entity.SaleItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SaleItemRepository extends JpaRepository<SaleItem, UUID> {

    List<SaleItem> findAllBySaleIdOrderByCreatedAtAsc(UUID saleId);

}
