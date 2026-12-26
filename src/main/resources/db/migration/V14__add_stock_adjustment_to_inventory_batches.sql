ALTER TABLE inventory_batches
    ADD COLUMN stock_adjustment_id UUID;

ALTER TABLE inventory_batches
    ADD CONSTRAINT fk_inventory_batches_stock_adjustment
        FOREIGN KEY (stock_adjustment_id)
            REFERENCES stock_adjustments (id);

CREATE INDEX idx_inventory_batches_stock_adjustment_id
    ON inventory_batches (stock_adjustment_id);
