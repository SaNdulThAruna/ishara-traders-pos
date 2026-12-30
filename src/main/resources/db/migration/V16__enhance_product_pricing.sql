-- V16: Enhance product pricing structure

-- Rename existing selling price to retail price.
ALTER TABLE products
    RENAME COLUMN selling_price TO retail_price;

-- Add Our Price (discounted selling price).
ALTER TABLE products
    ADD COLUMN our_price NUMERIC(12, 2);

-- Add optional wholesale price.
ALTER TABLE products
    ADD COLUMN wholesale_price NUMERIC(12, 2);

-- Add company purchase cost.
ALTER TABLE products
    ADD COLUMN company_cost NUMERIC(12, 2);

-- Rename existing constraint.
ALTER TABLE products
    RENAME CONSTRAINT chk_products_selling_price
    TO chk_products_retail_price;

-- Ensure all prices are non-negative.
ALTER TABLE products
    ADD CONSTRAINT chk_products_our_price
        CHECK (our_price IS NULL OR our_price >= 0);

ALTER TABLE products
    ADD CONSTRAINT chk_products_wholesale_price
        CHECK (wholesale_price IS NULL OR wholesale_price >= 0);

ALTER TABLE products
    ADD CONSTRAINT chk_products_company_cost
        CHECK (company_cost IS NULL OR company_cost >= 0);
