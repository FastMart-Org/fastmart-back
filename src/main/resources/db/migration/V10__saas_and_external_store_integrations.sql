ALTER TABLE service_offerings DROP CONSTRAINT ck_service_status;
ALTER TABLE service_offerings ADD CONSTRAINT ck_service_status CHECK (status IN ('DRAFT','PENDING_REVIEW','ACTIVE','INACTIVE','REJECTED'));
ALTER TABLE digital_products DROP CONSTRAINT ck_digital_status;
ALTER TABLE digital_products ADD CONSTRAINT ck_digital_status CHECK (status IN ('DRAFT','PENDING_REVIEW','ACTIVE','INACTIVE','REJECTED'));

CREATE TABLE saas_solutions (
 id UUID PRIMARY KEY,
 provider_user_id UUID NOT NULL REFERENCES users(id),
 category_id UUID REFERENCES categories(id),
 name VARCHAR(180) NOT NULL,
 slug VARCHAR(200) NOT NULL UNIQUE,
 description TEXT,
 website_url VARCHAR(2048),
 status VARCHAR(24) NOT NULL,
 created_at TIMESTAMP WITH TIME ZONE NOT NULL,
 updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
 CONSTRAINT ck_saas_solution_status CHECK (status IN ('DRAFT','PENDING_REVIEW','ACTIVE','INACTIVE','REJECTED'))
);
CREATE INDEX ix_saas_solution_public ON saas_solutions(status,created_at DESC);
CREATE INDEX ix_saas_solution_provider ON saas_solutions(provider_user_id,created_at DESC);

CREATE TABLE saas_plans (
 id UUID PRIMARY KEY,
 solution_id UUID NOT NULL REFERENCES saas_solutions(id) ON DELETE CASCADE,
 name VARCHAR(120) NOT NULL,
 description TEXT,
 price NUMERIC(19,4) NOT NULL,
 currency VARCHAR(3) NOT NULL,
 billing_interval VARCHAR(16) NOT NULL,
 features TEXT,
 active BOOLEAN NOT NULL,
 created_at TIMESTAMP WITH TIME ZONE NOT NULL,
 CONSTRAINT ck_saas_plan_price CHECK (price >= 0),
 CONSTRAINT ck_saas_plan_interval CHECK (billing_interval IN ('MONTHLY','YEARLY','ONE_TIME'))
);
CREATE INDEX ix_saas_plans_solution ON saas_plans(solution_id,active);

CREATE TABLE saas_subscriptions (
 id UUID PRIMARY KEY,
 buyer_id UUID NOT NULL REFERENCES users(id),
 plan_id UUID NOT NULL REFERENCES saas_plans(id),
 status VARCHAR(24) NOT NULL,
 start_at TIMESTAMP WITH TIME ZONE,
 current_period_start TIMESTAMP WITH TIME ZONE,
 current_period_end TIMESTAMP WITH TIME ZONE,
 external_subscription_ref VARCHAR(200),
 created_at TIMESTAMP WITH TIME ZONE NOT NULL,
 updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
 CONSTRAINT ck_saas_subscription_status CHECK (status IN ('PENDING','ACTIVE','PAST_DUE','CANCELLED','EXPIRED'))
);
CREATE INDEX ix_saas_subscriptions_buyer ON saas_subscriptions(buyer_id,created_at DESC);

CREATE TABLE external_store_connections (
 id UUID PRIMARY KEY,
 owner_user_id UUID NOT NULL REFERENCES users(id),
 platform VARCHAR(80) NOT NULL,
 store_url VARCHAR(2048) NOT NULL,
 credential_reference VARCHAR(500) NOT NULL,
 status VARCHAR(24) NOT NULL,
 connected_at TIMESTAMP WITH TIME ZONE NOT NULL,
 updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
 CONSTRAINT ck_external_connection_status CHECK (status IN ('PENDING_CONFIGURATION','ACTIVE','ERROR','DISCONNECTED'))
);
CREATE INDEX ix_external_connections_owner ON external_store_connections(owner_user_id,connected_at DESC);

CREATE TABLE external_product_mappings (
 id UUID PRIMARY KEY,
 connection_id UUID NOT NULL REFERENCES external_store_connections(id) ON DELETE CASCADE,
 external_product_id VARCHAR(200) NOT NULL,
 local_product_id UUID NOT NULL,
 last_synced_at TIMESTAMP WITH TIME ZONE,
 sync_status VARCHAR(24) NOT NULL,
 CONSTRAINT uq_external_product_mapping UNIQUE(connection_id,external_product_id),
 CONSTRAINT ck_external_mapping_status CHECK (sync_status IN ('PENDING','SYNCED','ERROR','UNMAPPED'))
);

CREATE TABLE sync_jobs (
 id UUID PRIMARY KEY,
 connection_id UUID NOT NULL REFERENCES external_store_connections(id),
 job_type VARCHAR(24) NOT NULL,
 status VARCHAR(24) NOT NULL,
 started_at TIMESTAMP WITH TIME ZONE NOT NULL,
 finished_at TIMESTAMP WITH TIME ZONE,
 error_summary VARCHAR(1000),
 CONSTRAINT ck_sync_job_type CHECK (job_type IN ('FULL','INCREMENTAL')),
 CONSTRAINT ck_sync_job_status CHECK (status IN ('PENDING','RUNNING','COMPLETED','FAILED'))
);
CREATE INDEX ix_sync_jobs_connection ON sync_jobs(connection_id,started_at DESC);
