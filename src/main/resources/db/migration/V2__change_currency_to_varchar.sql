
-- V2: Change currency column from CHAR(3) to VARCHAR(3)

ALTER TABLE businesses
    ALTER COLUMN currency TYPE VARCHAR(3)
    USING currency::VARCHAR(3);
