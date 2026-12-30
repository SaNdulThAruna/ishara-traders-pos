-- V18: Create sales table

CREATE TABLE sales
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    business_id UUID NOT NULL,
    branch_id UUID NOT NULL,
    customer_id UUID,

    sale_number     VARCHAR(50)    NOT NULL,

    payment_type    VARCHAR(20)    NOT NULL,

    subtotal        NUMERIC(12, 2) NOT NULL DEFAULT 0,
    discount_amount NUMERIC(12, 2) NOT NULL DEFAULT 0,
    tax_amount      NUMERIC(12, 2) NOT NULL DEFAULT 0,
    total_amount    NUMERIC(12, 2) NOT NULL DEFAULT 0,

    paid_amount     NUMERIC(12, 2) NOT NULL DEFAULT 0,
    change_amount   NUMERIC(12, 2) NOT NULL DEFAULT 0,
    balance_due     NUMERIC(12, 2) NOT NULL DEFAULT 0,

    status          VARCHAR(20)    NOT NULL DEFAULT 'COMPLETED',

    notes           TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_sales_business
        FOREIGN KEY (business_id)
            REFERENCES businesses (id),

    CONSTRAINT fk_sales_branch
        FOREIGN KEY (branch_id)
            REFERENCES branches (id),

    CONSTRAINT fk_sales_customer
        FOREIGN KEY (customer_id)
            REFERENCES customers (id),

    CONSTRAINT uk_sales_business_sale_number
        UNIQUE (business_id, sale_number),

    CONSTRAINT chk_sales_payment_type
        CHECK (payment_type IN ('CASH', 'CARD', 'CREDIT')),

    CONSTRAINT chk_sales_status
        CHECK (status IN ('COMPLETED', 'CANCELLED', 'REFUNDED')),

    CONSTRAINT chk_sales_amounts
        CHECK (
            subtotal >= 0
                AND discount_amount >= 0
                AND tax_amount >= 0
                AND total_amount >= 0
                AND paid_amount >= 0
                AND change_amount >= 0
                AND balance_due >= 0
            )
);

CREATE INDEX idx_sales_business_id
    ON sales (business_id);

CREATE INDEX idx_sales_branch_id
    ON sales (branch_id);

CREATE INDEX idx_sales_customer_id
    ON sales (customer_id);

CREATE INDEX idx_sales_created_at
    ON sales (created_at);


-- V18: Create sale_items table

CREATE TABLE sale_items
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    sale_id UUID NOT NULL,
    product_id UUID NOT NULL,

    product_name    VARCHAR(150)   NOT NULL,
    product_sku     VARCHAR(50),
    product_barcode VARCHAR(100),

    quantity        NUMERIC(12, 3) NOT NULL,

    unit_price      NUMERIC(12, 2) NOT NULL,
    unit_cost       NUMERIC(12, 2) NOT NULL DEFAULT 0,

    discount_amount NUMERIC(12, 2) NOT NULL DEFAULT 0,
    total_amount    NUMERIC(12, 2) NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_sale_items_sale
        FOREIGN KEY (sale_id)
            REFERENCES sales (id),

    CONSTRAINT fk_sale_items_product
        FOREIGN KEY (product_id)
            REFERENCES products (id),

    CONSTRAINT chk_sale_items_quantity
        CHECK (quantity > 0),

    CONSTRAINT chk_sale_items_prices
        CHECK (
            unit_price >= 0
                AND unit_cost >= 0
                AND discount_amount >= 0
                AND total_amount >= 0
            )
);

CREATE INDEX idx_sale_items_sale_id
    ON sale_items (sale_id);

CREATE INDEX idx_sale_items_product_id
    ON sale_items (product_id);
