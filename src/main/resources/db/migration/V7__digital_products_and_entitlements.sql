CREATE TABLE digital_products (
 id UUID PRIMARY KEY,
 provider_user_id UUID NOT NULL REFERENCES users(id),
 store_id UUID REFERENCES stores(id),
 category_id UUID REFERENCES categories(id),
 name VARCHAR(180) NOT NULL,
 slug VARCHAR(200) NOT NULL UNIQUE,
 description TEXT,
 price NUMERIC(19,4) NOT NULL,
 currency VARCHAR(3) NOT NULL,
 status VARCHAR(24) NOT NULL,
 created_at TIMESTAMP WITH TIME ZONE NOT NULL,
 updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
 CONSTRAINT ck_digital_price CHECK (price >= 0),
 CONSTRAINT ck_digital_status CHECK (status IN ('DRAFT','ACTIVE','INACTIVE','REJECTED'))
);
CREATE INDEX ix_digital_products_public ON digital_products(status,created_at DESC);
CREATE INDEX ix_digital_products_provider ON digital_products(provider_user_id,created_at DESC);

CREATE TABLE digital_cart_items (
 id UUID PRIMARY KEY,
 cart_id UUID NOT NULL REFERENCES carts(id) ON DELETE CASCADE,
 digital_product_id UUID NOT NULL REFERENCES digital_products(id),
 quantity INTEGER NOT NULL,
 added_at TIMESTAMP WITH TIME ZONE NOT NULL,
 CONSTRAINT uq_digital_cart_product UNIQUE(cart_id,digital_product_id),
 CONSTRAINT ck_digital_cart_quantity CHECK (quantity > 0)
);

CREATE TABLE digital_assets (
 id UUID PRIMARY KEY,
 digital_product_id UUID NOT NULL REFERENCES digital_products(id) ON DELETE CASCADE,
 storage_key VARCHAR(500) NOT NULL UNIQUE,
 file_name VARCHAR(255) NOT NULL,
 mime_type VARCHAR(160) NOT NULL,
 file_size BIGINT NOT NULL,
 visibility VARCHAR(24) NOT NULL,
 created_at TIMESTAMP WITH TIME ZONE NOT NULL,
 CONSTRAINT ck_digital_asset_size CHECK (file_size >= 0),
 CONSTRAINT ck_digital_asset_visibility CHECK (visibility IN ('PUBLIC','ENTITLED'))
);
CREATE INDEX ix_digital_assets_product ON digital_assets(digital_product_id);

CREATE TABLE digital_entitlements (
 id UUID PRIMARY KEY,
 buyer_id UUID NOT NULL REFERENCES users(id),
 digital_product_id UUID NOT NULL REFERENCES digital_products(id),
 order_item_id UUID NOT NULL UNIQUE REFERENCES order_items(id),
 granted_at TIMESTAMP WITH TIME ZONE NOT NULL,
 revoked_at TIMESTAMP WITH TIME ZONE,
 CONSTRAINT uq_entitlement_buyer_product_order UNIQUE(buyer_id,digital_product_id,order_item_id)
);
CREATE INDEX ix_digital_entitlements_buyer ON digital_entitlements(buyer_id,granted_at DESC);
