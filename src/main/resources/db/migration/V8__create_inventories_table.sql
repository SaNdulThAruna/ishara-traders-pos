CREATE TABLE inventories
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    business_id UUID NOT NULL,
    branch_id UUID NOT NULL,
    product_id UUID NOT NULL,

    quantity NUMERIC(12, 3) NOT NULL DEFAULT 0.000,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_inventory_business
        FOREIGN KEY (business_id)
            REFERENCES businesses (id),

    CONSTRAINT fk_inventory_branch
        FOREIGN KEY (branch_id)
            REFERENCES branches (id),

    CONSTRAINT fk_inventory_product
        FOREIGN KEY (product_id)
            REFERENCES products (id),

    CONSTRAINT uk_inventory_branch_product
        UNIQUE (branch_id, product_id),

    CONSTRAINT chk_inventory_quantity_non_negative
        CHECK (quantity >= 0)
);

CREATE INDEX idx_inventory_business_id
    ON inventories (business_id);

CREATE INDEX idx_inventory_branch_id
    ON inventories (branch_id);

CREATE INDEX idx_inventory_product_id
    ON inventories (product_id);
