-- V19: Create customer credit payment tables

CREATE TABLE customer_credit_payments
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    business_id UUID NOT NULL,
    branch_id UUID NOT NULL,
    customer_id UUID NOT NULL,

    payment_number   VARCHAR(50)    NOT NULL,
    payment_method   VARCHAR(20)    NOT NULL,
    amount           NUMERIC(12, 2) NOT NULL,

    reference_number VARCHAR(100),
    notes            TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_customer_credit_payments_business
        FOREIGN KEY (business_id)
            REFERENCES businesses (id),

    CONSTRAINT fk_customer_credit_payments_branch
        FOREIGN KEY (branch_id)
            REFERENCES branches (id),

    CONSTRAINT fk_customer_credit_payments_customer
        FOREIGN KEY (customer_id)
            REFERENCES customers (id),

    CONSTRAINT uk_customer_credit_payments_business_number
        UNIQUE (business_id, payment_number),

    CONSTRAINT chk_customer_credit_payments_amount
        CHECK (amount > 0)
);

CREATE INDEX idx_customer_credit_payments_customer
    ON customer_credit_payments (customer_id);

CREATE INDEX idx_customer_credit_payments_business
    ON customer_credit_payments (business_id);

CREATE INDEX idx_customer_credit_payments_created_at
    ON customer_credit_payments (created_at);


-- Credit payment allocations: FIFO allocation to sales

CREATE TABLE customer_credit_payment_allocations
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    credit_payment_id UUID NOT NULL,
    sale_id UUID NOT NULL,

    allocated_amount NUMERIC(12, 2) NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_credit_payment_allocations_payment
        FOREIGN KEY (credit_payment_id)
            REFERENCES customer_credit_payments (id),

    CONSTRAINT fk_credit_payment_allocations_sale
        FOREIGN KEY (sale_id)
            REFERENCES sales (id),

    CONSTRAINT uk_credit_payment_allocations_payment_sale
        UNIQUE (credit_payment_id, sale_id),

    CONSTRAINT chk_credit_payment_allocations_amount
        CHECK (allocated_amount > 0)
);

CREATE INDEX idx_credit_payment_allocations_sale
    ON customer_credit_payment_allocations (sale_id);
