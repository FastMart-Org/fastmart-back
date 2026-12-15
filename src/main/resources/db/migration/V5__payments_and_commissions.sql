ALTER TABLE order_items ADD COLUMN category_id UUID;

CREATE TABLE payments (
 id UUID PRIMARY KEY,
 order_id UUID NOT NULL REFERENCES orders(id),
 buyer_id UUID NOT NULL REFERENCES users(id),
 provider VARCHAR(32) NOT NULL,
 provider_reference VARCHAR(160) NOT NULL UNIQUE,
 idempotency_key VARCHAR(160) NOT NULL,
 amount NUMERIC(19,4) NOT NULL,
 currency VARCHAR(3) NOT NULL,
 status VARCHAR(24) NOT NULL,
 initiated_at TIMESTAMP WITH TIME ZONE NOT NULL,
 confirmed_at TIMESTAMP WITH TIME ZONE,
 CONSTRAINT uq_payment_buyer_idempotency UNIQUE(buyer_id,idempotency_key),
 CONSTRAINT ck_payment_amount CHECK (amount >= 0),
 CONSTRAINT ck_payment_status CHECK (status IN ('INITIATED','PENDING','CONFIRMED','FAILED','CANCELLED','EXPIRED','REFUNDED'))
);
CREATE INDEX ix_payments_order ON payments(order_id,initiated_at DESC);

CREATE TABLE payment_events (
 id UUID PRIMARY KEY,
 payment_id UUID NOT NULL REFERENCES payments(id),
 provider VARCHAR(32) NOT NULL,
 event_type VARCHAR(40) NOT NULL,
 provider_event_id VARCHAR(160) NOT NULL UNIQUE,
 sanitized_payload TEXT NOT NULL,
 received_at TIMESTAMP WITH TIME ZONE NOT NULL,
 processed_at TIMESTAMP WITH TIME ZONE
);
CREATE INDEX ix_payment_events_payment ON payment_events(payment_id,received_at);

CREATE TABLE commission_rules (
 id UUID PRIMARY KEY,
 scope_type VARCHAR(24) NOT NULL,
 scope_key VARCHAR(120),
 rate NUMERIC(9,8),
 flat_amount NUMERIC(19,4),
 currency VARCHAR(3),
 effective_from TIMESTAMP WITH TIME ZONE NOT NULL,
 effective_to TIMESTAMP WITH TIME ZONE,
 active BOOLEAN NOT NULL,
 created_at TIMESTAMP WITH TIME ZONE NOT NULL,
 CONSTRAINT ck_commission_scope CHECK (scope_type IN ('PHYSICAL','CATEGORY')),
 CONSTRAINT ck_commission_value CHECK ((rate IS NOT NULL AND flat_amount IS NULL AND rate >= 0 AND rate <= 1) OR (flat_amount IS NOT NULL AND rate IS NULL AND flat_amount >= 0)),
 CONSTRAINT ck_commission_period CHECK (effective_to IS NULL OR effective_to > effective_from)
);
CREATE INDEX ix_commission_rules_active ON commission_rules(active,effective_from,effective_to);

CREATE TABLE commission_records (
 id UUID PRIMARY KEY,
 order_item_id UUID NOT NULL UNIQUE REFERENCES order_items(id),
 seller_store_id UUID NOT NULL,
 gross_amount NUMERIC(19,4) NOT NULL,
 commission_amount NUMERIC(19,4) NOT NULL,
 net_amount NUMERIC(19,4) NOT NULL,
 status VARCHAR(24) NOT NULL,
 created_at TIMESTAMP WITH TIME ZONE NOT NULL,
 CONSTRAINT ck_commission_record_amounts CHECK (gross_amount >= 0 AND commission_amount >= 0 AND net_amount >= 0),
 CONSTRAINT ck_commission_record_status CHECK (status IN ('ACCRUED','REVERSED','SETTLED'))
);
