package com.isharatraders.pos.product.repository;

import com.isharatraders.pos.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {

    List<Product> findAllByBusinessId(UUID businessId);

    Optional<Product> findByIdAndBusinessId(UUID id,  UUID businessId);

    boolean existsByBusinessIdAndSku(UUID businessId, String sku);

    boolean existsByBusinessIdAndBarcode(UUID businessId, String barcode);

    boolean existsByCategoryIdAndBusinessId(UUID categoryId, UUID businessId);

}
