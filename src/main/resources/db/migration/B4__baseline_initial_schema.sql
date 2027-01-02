-- B4: Baseline initial database schema
-- Represents the intended schema through version 4.

-- ============================================
-- BUSINESSES
-- ============================================

CREATE TABLE businesses
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    name                VARCHAR(150) NOT NULL,
    registration_number VARCHAR(50),

    phone               VARCHAR(20),
    email               VARCHAR(150),
    address             TEXT,

    currency            VARCHAR(3)   NOT NULL DEFAULT 'LKR',

    active              BOOLEAN      NOT NULL DEFAULT TRUE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);


-- ============================================
-- BRANCHES
-- ============================================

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


-- ============================================
-- PRODUCT CATEGORIES
-- ============================================

CREATE TABLE product_categories
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    business_id UUID NOT NULL,

    name        VARCHAR(100) NOT NULL,
    description TEXT,

    active      BOOLEAN      NOT NULL DEFAULT TRUE,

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