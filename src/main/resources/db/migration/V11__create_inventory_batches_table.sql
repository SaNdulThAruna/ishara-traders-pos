CREATE TABLE inventory_batches
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    business_id UUID NOT NULL,
    branch_id UUID NOT NULL,
    product_id UUID NOT NULL,
    goods_receipt_item_id UUID NOT NULL,

    batch_number       VARCHAR(100)   NOT NULL,

    received_quantity  NUMERIC(12, 3) NOT NULL,
    remaining_quantity NUMERIC(12, 3) NOT NULL,
    unit_cost          NUMERIC(12, 2) NOT NULL,

    received_at        TIMESTAMP WITH TIME ZONE NOT NULL,

    created_at         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_inventory_batches_business
        FOREIGN KEY (business_id) REFERENCES businesses (id),

    CONSTRAINT fk_inventory_batches_branch
        FOREIGN KEY (branch_id) REFERENCES branches (id),

    CONSTRAINT fk_inventory_batches_product
        FOREIGN KEY (product_id) REFERENCES products (id),

    CONSTRAINT fk_inventory_batches_goods_receipt_item
        FOREIGN KEY (goods_receipt_item_id) REFERENCES goods_receipt_items (id),

    CONSTRAINT uk_inventory_batches_batch_number
        UNIQUE (branch_id, batch_number),

    CONSTRAINT chk_inventory_batches_received_quantity
        CHECK (received_quantity > 0),

    CONSTRAINT chk_inventory_batches_remaining_quantity
        CHECK (remaining_quantity >= 0 AND remaining_quantity <= received_quantity),

    CONSTRAINT chk_inventory_batches_unit_cost
        CHECK (unit_cost >= 0)
);

CREATE INDEX idx_inventory_batches_business_id
    ON inventory_batches (business_id);

CREATE INDEX idx_inventory_batches_branch_product
    ON inventory_batches (branch_id, product_id);

CREATE INDEX idx_inventory_batches_goods_receipt_item_id
    ON inventory_batches (goods_receipt_item_id);

CREATE INDEX idx_inventory_batches_received_at
    ON inventory_batches (received_at);
