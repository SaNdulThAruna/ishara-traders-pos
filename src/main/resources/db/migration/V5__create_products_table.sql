-- V5: Create products table

CREATE TABLE products
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    business_id UUID NOT NULL,
    category_id UUID NOT NULL,

    name_english  VARCHAR(150)   NOT NULL,
    name_sinhala  VARCHAR(150),

    sku           VARCHAR(50),
    barcode       VARCHAR(100),

    unit          VARCHAR(30)    NOT NULL,

    selling_price NUMERIC(12, 2) NOT NULL,

    active        BOOLEAN        NOT NULL DEFAULT TRUE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_products_business
        FOREIGN KEY (business_id)
            REFERENCES businesses (id),

    CONSTRAINT fk_products_category
        FOREIGN KEY (category_id)
            REFERENCES product_categories (id),

    CONSTRAINT uk_products_business_sku
        UNIQUE (business_id, sku),

    CONSTRAINT uk_products_business_barcode
        UNIQUE (business_id, barcode),

    CONSTRAINT chk_products_selling_price
        CHECK (selling_price >= 0)
);

CREATE INDEX idx_products_business_id
    ON products (business_id);

CREATE INDEX idx_products_category_id
    ON products (category_id);