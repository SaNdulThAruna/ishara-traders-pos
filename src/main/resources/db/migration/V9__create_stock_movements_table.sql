CREATE TABLE stock_movements
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    business_id UUID NOT NULL,
    branch_id UUID NOT NULL,
    product_id UUID NOT NULL,
    inventory_id UUID NOT NULL,

    movement_type   VARCHAR(30)    NOT NULL,
    quantity        NUMERIC(12, 3) NOT NULL,
    quantity_before NUMERIC(12, 3) NOT NULL,
    quantity_after  NUMERIC(12, 3) NOT NULL,

    reference_type  VARCHAR(30),
    reference_id UUID,

    reason          VARCHAR(255),
    notes           TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_stock_movement_business
        FOREIGN KEY (business_id) REFERENCES businesses (id),

    CONSTRAINT fk_stock_movement_branch
        FOREIGN KEY (branch_id) REFERENCES branches (id),

    CONSTRAINT fk_stock_movement_product
        FOREIGN KEY (product_id) REFERENCES products (id),

    CONSTRAINT fk_stock_movement_inventory
        FOREIGN KEY (inventory_id) REFERENCES inventories (id),

    CONSTRAINT chk_stock_movement_type
        CHECK (movement_type IN (
                                 'STOCK_IN',
                                 'STOCK_OUT',
                                 'ADJUSTMENT',
                                 'DAMAGE',
                                 'RETURN'
            )),

    CONSTRAINT chk_stock_movement_quantity
        CHECK (quantity > 0),

    CONSTRAINT chk_stock_movement_quantity_after
        CHECK (quantity_after >= 0)
);

CREATE INDEX idx_stock_movement_business_id
    ON stock_movements (business_id);

CREATE INDEX idx_stock_movement_branch_id
    ON stock_movements (branch_id);

CREATE INDEX idx_stock_movement_product_id
    ON stock_movements (product_id);

CREATE INDEX idx_stock_movement_inventory_id
    ON stock_movements (inventory_id);

CREATE INDEX idx_stock_movement_created_at
    ON stock_movements (created_at);