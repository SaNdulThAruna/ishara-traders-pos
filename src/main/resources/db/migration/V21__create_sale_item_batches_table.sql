-- V21: Create sale item batches for FIFO costing

CREATE TABLE sale_item_batches
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    sale_item_id UUID NOT NULL,
    inventory_batch_id UUID NOT NULL,

    quantity   NUMERIC(12, 3) NOT NULL,
    unit_cost  NUMERIC(12, 2) NOT NULL,
    total_cost NUMERIC(24, 5) GENERATED ALWAYS AS
        (quantity * unit_cost) STORED,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_sale_item_batches_sale_item
        FOREIGN KEY (sale_item_id)
            REFERENCES sale_items (id),

    CONSTRAINT fk_sale_item_batches_inventory_batch
        FOREIGN KEY (inventory_batch_id)
            REFERENCES inventory_batches (id),

    CONSTRAINT uk_sale_item_batches_item_batch
        UNIQUE (sale_item_id, inventory_batch_id),

    CONSTRAINT chk_sale_item_batches_quantity
        CHECK (quantity > 0),

    CONSTRAINT chk_sale_item_batches_unit_cost
        CHECK (unit_cost >= 0)
);

CREATE INDEX idx_sale_item_batches_inventory_batch_id
    ON sale_item_batches (inventory_batch_id);


-- Add actual FIFO cost to sale items

ALTER TABLE sale_items
    ADD COLUMN total_cost NUMERIC(24, 5);

ALTER TABLE sale_items
    ADD CONSTRAINT chk_sale_items_total_cost
        CHECK (total_cost >= 0);