CREATE TABLE carts (
 id UUID PRIMARY KEY,
 user_id UUID NOT NULL REFERENCES users(id),
 status VARCHAR(16) NOT NULL,
 created_at TIMESTAMP WITH TIME ZONE NOT NULL,
 updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
 CONSTRAINT ck_cart_status CHECK (status IN ('ACTIVE','CONVERTED'))
);
CREATE TABLE cart_items (
 id UUID PRIMARY KEY,
 cart_id UUID NOT NULL REFERENCES carts(id) ON DELETE CASCADE,
 product_id UUID NOT NULL REFERENCES physical_products(id),
 quantity INTEGER NOT NULL,
 added_at TIMESTAMP WITH TIME ZONE NOT NULL,
 CONSTRAINT uq_cart_product UNIQUE(cart_id,product_id),
 CONSTRAINT ck_cart_quantity CHECK (quantity > 0)
);
CREATE TABLE orders (
 id UUID PRIMARY KEY,
 order_number VARCHAR(40) NOT NULL UNIQUE,
 buyer_id UUID NOT NULL REFERENCES users(id),
 status VARCHAR(32) NOT NULL,
 subtotal NUMERIC(19,4) NOT NULL,
 delivery_fee NUMERIC(19,4) NOT NULL,
 discount_total NUMERIC(19,4) NOT NULL,
 commission_total NUMERIC(19,4) NOT NULL,
 grand_total NUMERIC(19,4) NOT NULL,
 currency VARCHAR(3) NOT NULL,
 shipping_address_snapshot TEXT,
 created_at TIMESTAMP WITH TIME ZONE NOT NULL,
 updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
 CONSTRAINT ck_order_amounts CHECK (subtotal >= 0 AND delivery_fee >= 0 AND discount_total >= 0 AND commission_total >= 0 AND grand_total >= 0),
 CONSTRAINT ck_order_status CHECK (status IN ('PENDING_PAYMENT','PAID','PROCESSING','PARTIALLY_FULFILLED','SHIPPED','READY_FOR_PICKUP','DELIVERED','COMPLETED','CANCELLED','PAYMENT_FAILED','REFUND_PENDING','REFUNDED'))
);
CREATE INDEX ix_orders_buyer_created ON orders(buyer_id,created_at DESC);
CREATE TABLE order_items (
 id UUID PRIMARY KEY,
 order_id UUID NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
 seller_store_id UUID NOT NULL,
 product_type VARCHAR(24) NOT NULL,
 product_id UUID NOT NULL,
 product_name_snapshot VARCHAR(180) NOT NULL,
 unit_price NUMERIC(19,4) NOT NULL,
 quantity INTEGER NOT NULL,
 line_total NUMERIC(19,4) NOT NULL,
 CONSTRAINT ck_order_item_amount CHECK (unit_price >= 0 AND quantity > 0 AND line_total >= 0)
);
CREATE INDEX ix_order_items_order ON order_items(order_id);
CREATE INDEX ix_order_items_store ON order_items(seller_store_id);
