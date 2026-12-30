ALTER TABLE products
    ADD COLUMN minimum_stock_level NUMERIC(12, 3)
        NOT NULL DEFAULT 0;