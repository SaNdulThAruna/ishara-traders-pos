-- V1: Create businesses table

CREATE TABLE businesses
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    name                VARCHAR(150) NOT NULL,
    registration_number VARCHAR(50),

    phone               VARCHAR(20),
    email               VARCHAR(150),
    address             TEXT,

    currency            CHAR(3)      NOT NULL DEFAULT 'LKR',

    active              BOOLEAN      NOT NULL DEFAULT TRUE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- V1: Create branches table

CREATE TABLE branches
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    business_id UUID NOT NULL,

    name    VARCHAR(150) NOT NULL,
    code    VARCHAR(20)  NOT NULL,

    phone   VARCHAR(20),
    address TEXT,

    active  BOOLEAN      NOT NULL DEFAULT TRUE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_branches_business
        FOREIGN KEY (business_id)
            REFERENCES businesses (id),

    CONSTRAINT uk_branches_business_code
        UNIQUE (business_id, code)
);

CREATE INDEX idx_branches_business_id
    ON branches (business_id);