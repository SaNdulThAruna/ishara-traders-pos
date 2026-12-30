package com.isharatraders.pos.product.entity;

import com.isharatraders.pos.business.entity.Business;
import com.isharatraders.pos.productcategory.entity.ProductCategory;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(
        name = "products",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_products_business_sku",
                        columnNames = {"business_id", "sku"}
                ),
                @UniqueConstraint(
                        name = "uk_products_business_barcode",
                        columnNames = {"business_id", "barcode"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_products_business_id",
                        columnList = "business_id"
                ),
                @Index(
                        name = "idx_products_category_id",
                        columnList = "category_id"
                )
        }
)
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private ProductCategory category;

    @Column(name = "name_english", nullable = false, length = 150)
    private String nameEnglish;

    @Column(name = "name_sinhala", length = 150)
    private String nameSinhala;

    @Column(length = 50)
    private String sku;

    @Column(length = 100)
    private String barcode;

    @Column(nullable = false, length = 30)
    private String unit;

    // Standard retail selling price
    @Column(name = "retail_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal retailPrice;

    // Our reduced selling price
    @Column(name = "our_price", precision = 12, scale = 2)
    private BigDecimal ourPrice;

    // Optional wholesale selling price
    @Column(name = "wholesale_price", precision = 12, scale = 2)
    private BigDecimal wholesalePrice;

    // Purchase cost from supplier/company
    @Column(name = "company_cost", precision = 12, scale = 2)
    private BigDecimal companyCost;

    @Column(name = "minimum_stock_level", nullable = false, precision = 12, scale = 3)
    private BigDecimal minimumStockLevel = BigDecimal.ZERO;

    @Column(nullable = false)
    private Boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;
}
