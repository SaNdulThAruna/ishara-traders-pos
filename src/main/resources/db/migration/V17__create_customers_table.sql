CREATE TABLE customers
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    business_id UUID NOT NULL,

    customer_code       VARCHAR(50)    NOT NULL,
    name                VARCHAR(150)   NOT NULL,
    phone               VARCHAR(20),
    email               VARCHAR(150),
    address             TEXT,

    credit_enabled      BOOLEAN        NOT NULL DEFAULT FALSE,
    credit_limit        NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    outstanding_balance NUMERIC(12, 2) NOT NULL DEFAULT 0.00,

    is_active           BOOLEAN        NOT NULL DEFAULT TRUE,

    created_at          TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_customers_business
        FOREIGN KEY (business_id)
            REFERENCES businesses (id),

    CONSTRAINT uk_customers_business_code
        UNIQUE (business_id, customer_code),

    CONSTRAINT chk_customers_credit_limit
        CHECK (credit_limit >= 0),

    CONSTRAINT chk_customers_outstanding_balance
        CHECK (outstanding_balance >= 0),

    CONSTRAINT chk_customers_credit_enabled_limit
        CHECK (
            credit_enabled = TRUE
                OR credit_limit = 0
            )
);

CREATE INDEX idx_customers_business_id
    ON customers (business_id);

CREATE INDEX idx_customers_business_name
    ON customers (business_id, name);
