CREATE TABLE suppliers
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    business_id UUID NOT NULL,

    supplier_code  VARCHAR(50)  NOT NULL,
    name           VARCHAR(150) NOT NULL,

    contact_person VARCHAR(100),
    phone          VARCHAR(20),
    email          VARCHAR(150),

    address        TEXT,

    is_active      BOOLEAN      NOT NULL DEFAULT TRUE,

    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_suppliers_business
        FOREIGN KEY (business_id)
            REFERENCES businesses (id),

    CONSTRAINT uk_suppliers_business_code
        UNIQUE (business_id, supplier_code)
);

CREATE INDEX idx_suppliers_business_id
    ON suppliers (business_id);