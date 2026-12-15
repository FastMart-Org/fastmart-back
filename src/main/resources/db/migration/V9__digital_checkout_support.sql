ALTER TABLE order_items ALTER COLUMN seller_store_id DROP NOT NULL;
ALTER TABLE commission_records ALTER COLUMN seller_store_id DROP NOT NULL;
