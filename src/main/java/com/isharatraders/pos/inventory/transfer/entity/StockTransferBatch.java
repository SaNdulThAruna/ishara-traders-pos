package com.isharatraders.pos.inventory.transfer.entity;

import com.isharatraders.pos.inventory.entity.InventoryBatch;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "stock_transfer_batches")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockTransferBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stock_transfer_item_id", nullable = false)
    private StockTransferItem stockTransferItem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_inventory_batch_id", nullable = false)
    private InventoryBatch sourceInventoryBatch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_inventory_batch_id")
    private InventoryBatch destinationInventoryBatch;

    @Column(name = "transferred_quantity", nullable = false, precision = 12, scale = 3)
    private BigDecimal transferredQuantity;

    @Column(name = "unit_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitCost;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
