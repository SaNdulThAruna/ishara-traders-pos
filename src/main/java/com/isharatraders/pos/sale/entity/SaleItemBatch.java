package com.isharatraders.pos.sale.entity;

import com.isharatraders.pos.inventory.entity.InventoryBatch;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(
        name = "sale_item_batches",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_sale_item_batches_item_batch",
                        columnNames = {
                                "sale_item_id",
                                "inventory_batch_id"
                        }
                )
        },
        indexes = {
                @Index(
                        name = "idx_sale_item_batches_inventory_batch_id",
                        columnList = "inventory_batch_id"
                )
        }
)
public class SaleItemBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sale_item_id", nullable = false)
    private SaleItem saleItem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inventory_batch_id", nullable = false)
    private InventoryBatch inventoryBatch;

    @Column(
            name = "quantity",
            nullable = false,
            precision = 12,
            scale = 3
    )
    private BigDecimal quantity;

    @Column(
            name = "unit_cost",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal unitCost;

    @Setter(AccessLevel.NONE)
    @Column(
            name = "total_cost",
            precision = 24,
            scale = 5,
            insertable = false,
            updatable = false
    )
    private BigDecimal totalCost;

    @CreationTimestamp
    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private OffsetDateTime createdAt;
}