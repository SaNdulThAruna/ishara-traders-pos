CREATE TABLE goods_receipts
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    business_id UUID NOT NULL,
    branch_id UUID NOT NULL,
    supplier_id UUID NOT NULL,
    purchase_order_id UUID NOT NULL,

    grn_number  VARCHAR(50) NOT NULL,
    received_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    notes       TEXT,

    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_goods_receipts_business
        FOREIGN KEY (business_id) REFERENCES businesses (id),

    CONSTRAINT fk_goods_receipts_branch
        FOREIGN KEY (branch_id) REFERENCES branches (id),

    CONSTRAINT fk_goods_receipts_supplier
        FOREIGN KEY (supplier_id) REFERENCES suppliers (id),

    CONSTRAINT fk_goods_receipts_purchase_order
        FOREIGN KEY (purchase_order_id) REFERENCES purchase_orders (id),

    CONSTRAINT uk_goods_receipts_business_grn_number
        UNIQUE (business_id, grn_number)
);

CREATE INDEX idx_goods_receipts_business_id
    ON goods_receipts (business_id);

CREATE INDEX idx_goods_receipts_branch_id
    ON goods_receipts (branch_id);

CREATE INDEX idx_goods_receipts_purchase_order_id
    ON goods_receipts (purchase_order_id);


CREATE TABLE goods_receipt_items
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    goods_receipt_id UUID NOT NULL,
    purchase_order_item_id UUID NOT NULL,
    product_id UUID NOT NULL,

    received_quantity NUMERIC(12, 3) NOT NULL,
    unit_cost         NUMERIC(12, 2) NOT NULL,
    line_total        NUMERIC(14, 2) NOT NULL,

    created_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_goods_receipt_items_goods_receipt
        FOREIGN KEY (goods_receipt_id) REFERENCES goods_receipts (id),

    CONSTRAINT fk_goods_receipt_items_purchase_order_item
        FOREIGN KEY (purchase_order_item_id) REFERENCES purchase_order_items (id),

    CONSTRAINT fk_goods_receipt_items_product
        FOREIGN KEY (product_id) REFERENCES products (id),

    CONSTRAINT chk_goods_receipt_items_received_quantity
        CHECK (received_quantity > 0),

    CONSTRAINT chk_goods_receipt_items_unit_cost
        CHECK (unit_cost >= 0),

    CONSTRAINT chk_goods_receipt_items_line_total
        CHECK (line_total >= 0)
);

CREATE INDEX idx_goods_receipt_items_goods_receipt_id
    ON goods_receipt_items (goods_receipt_id);

CREATE INDEX idx_goods_receipt_items_purchase_order_item_id
    ON goods_receipt_items (purchase_order_item_id);

CREATE INDEX idx_goods_receipt_items_product_id
    ON goods_receipt_items (product_id);
