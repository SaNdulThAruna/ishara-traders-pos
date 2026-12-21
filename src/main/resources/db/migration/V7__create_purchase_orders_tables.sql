CREATE TABLE purchase_orders
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    business_id UUID NOT NULL,
    branch_id UUID NOT NULL,
    supplier_id UUID NOT NULL,

    po_number              VARCHAR(50)    NOT NULL,

    status                 VARCHAR(30)    NOT NULL DEFAULT 'DRAFT',

    currency               VARCHAR(3)     NOT NULL DEFAULT 'LKR',

    subtotal               NUMERIC(14, 2) NOT NULL DEFAULT 0.00,
    total_amount           NUMERIC(14, 2) NOT NULL DEFAULT 0.00,

    notes                  TEXT,

    ordered_at             TIMESTAMP WITH TIME ZONE,
    expected_delivery_date DATE,

    created_at             TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at             TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_purchase_orders_business
        FOREIGN KEY (business_id)
            REFERENCES businesses (id),

    CONSTRAINT fk_purchase_orders_branch
        FOREIGN KEY (branch_id)
            REFERENCES branches (id),

    CONSTRAINT fk_purchase_orders_supplier
        FOREIGN KEY (supplier_id)
            REFERENCES suppliers (id),

    CONSTRAINT uk_purchase_orders_business_po_number
        UNIQUE (business_id, po_number),

    CONSTRAINT chk_purchase_orders_status
        CHECK (
            status IN (
                       'DRAFT',
                       'SUBMITTED',
                       'CONFIRMED',
                       'PARTIALLY_RECEIVED',
                       'FULLY_RECEIVED',
                       'CANCELLED'
                )
            ),

    CONSTRAINT chk_purchase_orders_amounts
        CHECK (subtotal >= 0 AND total_amount >= 0)
);


CREATE TABLE purchase_order_items
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    purchase_order_id UUID NOT NULL,
    product_id UUID NOT NULL,

    quantity          NUMERIC(12, 3) NOT NULL,
    unit_cost         NUMERIC(12, 2) NOT NULL,
    line_total        NUMERIC(14, 2) NOT NULL,

    unit              VARCHAR(30)    NOT NULL,

    received_quantity NUMERIC(12, 3) NOT NULL DEFAULT 0.000,

    created_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_purchase_order_items_purchase_order
        FOREIGN KEY (purchase_order_id)
            REFERENCES purchase_orders (id),

    CONSTRAINT fk_purchase_order_items_product
        FOREIGN KEY (product_id)
            REFERENCES products (id),

    CONSTRAINT chk_purchase_order_items_quantity
        CHECK (quantity > 0),

    CONSTRAINT chk_purchase_order_items_unit_cost
        CHECK (unit_cost >= 0),

    CONSTRAINT chk_purchase_order_items_line_total
        CHECK (line_total >= 0),

    CONSTRAINT chk_purchase_order_items_received_quantity
        CHECK (
            received_quantity >= 0
                AND received_quantity <= quantity
            )
);


CREATE INDEX idx_purchase_orders_business_id
    ON purchase_orders (business_id);

CREATE INDEX idx_purchase_orders_branch_id
    ON purchase_orders (branch_id);

CREATE INDEX idx_purchase_orders_supplier_id
    ON purchase_orders (supplier_id);

CREATE INDEX idx_purchase_orders_status
    ON purchase_orders (status);

CREATE INDEX idx_purchase_order_items_purchase_order_id
    ON purchase_order_items (purchase_order_id);

CREATE INDEX idx_purchase_order_items_product_id
    ON purchase_order_items (product_id);