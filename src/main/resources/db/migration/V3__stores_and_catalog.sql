CREATE TABLE stores (
    id UUID PRIMARY KEY,
    owner_user_id UUID NOT NULL REFERENCES users(id),
    name VARCHAR(150) NOT NULL,
    slug VARCHAR(180) NOT NULL UNIQUE,
    description TEXT,
    logo_url VARCHAR(2048),
    status VARCHAR(24) NOT NULL,
    contact_email VARCHAR(320),
    contact_phone VARCHAR(32),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT ck_stores_status CHECK (status IN ('DRAFT','PENDING_REVIEW','ACTIVE','SUSPENDED','REJECTED'))
);
CREATE INDEX ix_stores_owner ON stores(owner_user_id);

CREATE TABLE store_members (
    id UUID PRIMARY KEY,
    store_id UUID NOT NULL REFERENCES stores(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id),
    store_role VARCHAR(24) NOT NULL,
    status VARCHAR(16) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_store_member UNIQUE(store_id, user_id),
    CONSTRAINT ck_store_member_role CHECK (store_role IN ('OWNER','MANAGER','CATALOG')),
    CONSTRAINT ck_store_member_status CHECK (status IN ('ACTIVE','INACTIVE'))
);
CREATE INDEX ix_store_members_user ON store_members(user_id);

CREATE TABLE categories (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    slug VARCHAR(140) NOT NULL UNIQUE,
    description TEXT,
    parent_id UUID REFERENCES categories(id),
    scope VARCHAR(24) NOT NULL,
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT ck_category_scope CHECK (scope IN ('PHYSICAL','DIGITAL','SERVICE','RENTAL','SAAS'))
);
CREATE INDEX ix_categories_parent ON categories(parent_id);

CREATE TABLE physical_products (
    id UUID PRIMARY KEY,
    store_id UUID NOT NULL REFERENCES stores(id),
    category_id UUID REFERENCES categories(id),
    name VARCHAR(180) NOT NULL,
    slug VARCHAR(200) NOT NULL,
    description TEXT,
    sku VARCHAR(80),
    price NUMERIC(19,4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    stock_quantity INTEGER NOT NULL,
    status VARCHAR(24) NOT NULL,
    weight_grams INTEGER,
    length_mm INTEGER,
    width_mm INTEGER,
    height_mm INTEGER,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_product_store_slug UNIQUE(store_id, slug),
    CONSTRAINT uq_product_store_sku UNIQUE(store_id, sku),
    CONSTRAINT ck_product_price CHECK (price >= 0),
    CONSTRAINT ck_product_stock CHECK (stock_quantity >= 0),
    CONSTRAINT ck_product_status CHECK (status IN ('DRAFT','PENDING_REVIEW','ACTIVE','INACTIVE','OUT_OF_STOCK','REJECTED'))
);
CREATE INDEX ix_products_catalog ON physical_products(status, category_id, price);
CREATE INDEX ix_products_store ON physical_products(store_id);

CREATE TABLE product_media (
    id UUID PRIMARY KEY,
    product_id UUID NOT NULL REFERENCES physical_products(id) ON DELETE CASCADE,
    file_url VARCHAR(2048) NOT NULL,
    media_type VARCHAR(24) NOT NULL,
    sort_order INTEGER NOT NULL,
    alt_text VARCHAR(300),
    CONSTRAINT ck_product_media_type CHECK (media_type IN ('IMAGE','VIDEO'))
);
CREATE INDEX ix_product_media_product_order ON product_media(product_id, sort_order);
