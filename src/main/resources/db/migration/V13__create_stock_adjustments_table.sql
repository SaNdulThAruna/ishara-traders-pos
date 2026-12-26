CREATE TABLE stock_adjustments
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    business_id UUID NOT NULL,
    branch_id UUID NOT NULL,
    product_id UUID NOT NULL,

    direction  VARCHAR(20)    NOT NULL,
    quantity   NUMERIC(12, 3) NOT NULL,
    unit_cost  NUMERIC(12, 2),

    reason     VARCHAR(255)   NOT NULL,
    notes      TEXT,

    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_stock_adjustments_business
        FOREIGN KEY (business_id) REFERENCES businesses (id),

    CONSTRAINT fk_stock_adjustments_branch
        FOREIGN KEY (branch_id) REFERENCES branches (id),

    CONSTRAINT fk_stock_adjustments_product
        FOREIGN KEY (product_id) REFERENCES products (id),

    CONSTRAINT chk_stock_adjustments_direction
        CHECK (direction IN ('INCREASE', 'DECREASE')),

    CONSTRAINT chk_stock_adjustments_quantity
        CHECK (quantity > 0),

    CONSTRAINT chk_stock_adjustments_unit_cost
        CHECK (unit_cost IS NULL OR unit_cost >= 0)
);

CREATE INDEX idx_stock_adjustments_business_id
    ON stock_adjustments (business_id);

CREATE INDEX idx_stock_adjustments_branch_product
    ON stock_adjustments (branch_id, product_id);

CREATE INDEX idx_stock_adjustments_created_at
    ON stock_adjustments (created_at);
