-- V4: Recreate product_categories table

CREATE TABLE product_categories
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    business_id UUID NOT NULL,

    name VARCHAR(100) NOT NULL,
    description TEXT,

    active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_product_categories_business
        FOREIGN KEY (business_id)
            REFERENCES businesses (id),

    CONSTRAINT uk_product_categories_business_name
        UNIQUE (business_id, name)
);

CREATE INDEX idx_product_categories_business_id
    ON product_categories (business_id);