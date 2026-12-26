CREATE TABLE stock_transfers
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    business_id UUID NOT NULL,
    source_branch_id UUID NOT NULL,
    destination_branch_id UUID NOT NULL,

    transfer_number VARCHAR(50) NOT NULL,

    status          VARCHAR(20) NOT NULL DEFAULT 'DRAFT',

    notes           TEXT,

    shipped_at TIMESTAMPTZ,
    received_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_stock_transfers_business
        FOREIGN KEY (business_id)
            REFERENCES businesses (id),

    CONSTRAINT fk_stock_transfers_source_branch
        FOREIGN KEY (source_branch_id)
            REFERENCES branches (id),

    CONSTRAINT fk_stock_transfers_destination_branch
        FOREIGN KEY (destination_branch_id)
            REFERENCES branches (id),

    CONSTRAINT uk_stock_transfers_business_number
        UNIQUE (business_id, transfer_number),

    CONSTRAINT chk_stock_transfers_different_branches
        CHECK (source_branch_id <> destination_branch_id),

    CONSTRAINT chk_stock_transfers_status
        CHECK (status IN ('DRAFT', 'IN_TRANSIT', 'COMPLETED', 'CANCELLED'))
);

CREATE TABLE stock_transfer_items
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    stock_transfer_id UUID NOT NULL,
    product_id UUID NOT NULL,

    requested_quantity NUMERIC(12, 3) NOT NULL,
    shipped_quantity   NUMERIC(12, 3) NOT NULL DEFAULT 0.000,
    received_quantity  NUMERIC(12, 3) NOT NULL DEFAULT 0.000,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_stock_transfer_items_transfer
        FOREIGN KEY (stock_transfer_id)
            REFERENCES stock_transfers (id),

    CONSTRAINT fk_stock_transfer_items_product
        FOREIGN KEY (product_id)
            REFERENCES products (id),

    CONSTRAINT uk_stock_transfer_items_transfer_product
        UNIQUE (stock_transfer_id, product_id),

    CONSTRAINT chk_stock_transfer_items_requested_quantity
        CHECK (requested_quantity > 0),

    CONSTRAINT chk_stock_transfer_items_shipped_quantity
        CHECK (shipped_quantity >= 0 AND shipped_quantity <= requested_quantity),

    CONSTRAINT chk_stock_transfer_items_received_quantity
        CHECK (received_quantity >= 0 AND received_quantity <= shipped_quantity)
);

CREATE TABLE stock_transfer_batches
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    stock_transfer_item_id UUID NOT NULL,

    source_inventory_batch_id UUID NOT NULL,
    destination_inventory_batch_id UUID,

    transferred_quantity NUMERIC(12, 3) NOT NULL,
    unit_cost            NUMERIC(12, 2) NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_stock_transfer_batches_transfer_item
        FOREIGN KEY (stock_transfer_item_id)
            REFERENCES stock_transfer_items (id),

    CONSTRAINT fk_stock_transfer_batches_source_batch
        FOREIGN KEY (source_inventory_batch_id)
            REFERENCES inventory_batches (id),

    CONSTRAINT fk_stock_transfer_batches_destination_batch
        FOREIGN KEY (destination_inventory_batch_id)
            REFERENCES inventory_batches (id),

    CONSTRAINT chk_stock_transfer_batches_quantity
        CHECK (transferred_quantity > 0),

    CONSTRAINT chk_stock_transfer_batches_unit_cost
        CHECK (unit_cost >= 0)
);

CREATE INDEX idx_stock_transfers_business_id
    ON stock_transfers (business_id);

CREATE INDEX idx_stock_transfers_source_branch
    ON stock_transfers (source_branch_id);

CREATE INDEX idx_stock_transfers_destination_branch
    ON stock_transfers (destination_branch_id);

CREATE INDEX idx_stock_transfers_status
    ON stock_transfers (status);

CREATE INDEX idx_stock_transfer_items_transfer_id
    ON stock_transfer_items (stock_transfer_id);

CREATE INDEX idx_stock_transfer_items_product_id
    ON stock_transfer_items (product_id);

CREATE INDEX idx_stock_transfer_batches_transfer_item_id
    ON stock_transfer_batches (stock_transfer_item_id);

CREATE INDEX idx_stock_transfer_batches_source_batch_id
    ON stock_transfer_batches (source_inventory_batch_id);

CREATE INDEX idx_stock_transfer_batches_destination_batch_id
    ON stock_transfer_batches (destination_inventory_batch_id);