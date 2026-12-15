ALTER TABLE stores ADD COLUMN delivery_enabled BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE stores ADD COLUMN pickup_enabled BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE stores ADD COLUMN delivery_fee NUMERIC(19,4);
ALTER TABLE stores ADD COLUMN pickup_address_snapshot TEXT;
ALTER TABLE stores ADD CONSTRAINT ck_store_delivery_fee CHECK (delivery_fee IS NULL OR delivery_fee >= 0);

CREATE TABLE seller_orders (
 id UUID PRIMARY KEY,
 order_id UUID NOT NULL REFERENCES orders(id),
 store_id UUID NOT NULL REFERENCES stores(id),
 status VARCHAR(32) NOT NULL,
 created_at TIMESTAMP WITH TIME ZONE NOT NULL,
 updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
 CONSTRAINT uq_seller_order_store UNIQUE(order_id,store_id),
 CONSTRAINT ck_seller_order_status CHECK (status IN ('AWAITING_PAYMENT','PAID','ACCEPTED','PREPARING','READY_FOR_PICKUP','SHIPPED','DELIVERED','COMPLETED','CANCELLED'))
);
CREATE INDEX ix_seller_orders_store ON seller_orders(store_id,status,created_at DESC);

CREATE TABLE deliveries (
 id UUID PRIMARY KEY,
 seller_order_id UUID NOT NULL UNIQUE REFERENCES seller_orders(id),
 method VARCHAR(16) NOT NULL,
 provider VARCHAR(80),
 tracking_code VARCHAR(160),
 status VARCHAR(24) NOT NULL,
 fee NUMERIC(19,4) NOT NULL,
 delivery_address_snapshot TEXT,
 pickup_address_snapshot TEXT,
 estimated_at TIMESTAMP WITH TIME ZONE,
 dispatched_at TIMESTAMP WITH TIME ZONE,
 delivered_at TIMESTAMP WITH TIME ZONE,
 created_at TIMESTAMP WITH TIME ZONE NOT NULL,
 CONSTRAINT ck_delivery_method CHECK (method IN ('DELIVERY','PICKUP')),
 CONSTRAINT ck_delivery_status CHECK (status IN ('PENDING','READY_FOR_PICKUP','DISPATCHED','DELIVERED','COMPLETED','CANCELLED')),
 CONSTRAINT ck_delivery_fee CHECK (fee >= 0)
);
CREATE TABLE delivery_events (
 id UUID PRIMARY KEY,
 delivery_id UUID NOT NULL REFERENCES deliveries(id),
 status VARCHAR(24) NOT NULL,
 description VARCHAR(500),
 occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
 source VARCHAR(32) NOT NULL
);
CREATE INDEX ix_delivery_events_delivery ON delivery_events(delivery_id,occurred_at);
