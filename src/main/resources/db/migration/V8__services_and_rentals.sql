CREATE TABLE service_provider_profiles (
 id UUID PRIMARY KEY,
 user_id UUID NOT NULL UNIQUE REFERENCES users(id),
 business_name VARCHAR(150) NOT NULL,
 biography TEXT,
 contact_details VARCHAR(1000),
 status VARCHAR(24) NOT NULL,
 created_at TIMESTAMP WITH TIME ZONE NOT NULL,
 updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
 CONSTRAINT ck_service_profile_status CHECK (status IN ('ACTIVE','INACTIVE','SUSPENDED'))
);

CREATE TABLE service_offerings (
 id UUID PRIMARY KEY,
 provider_profile_id UUID NOT NULL REFERENCES service_provider_profiles(id),
 category_id UUID REFERENCES categories(id),
 title VARCHAR(180) NOT NULL,
 description TEXT,
 pricing_model VARCHAR(24) NOT NULL,
 price NUMERIC(19,4),
 currency VARCHAR(3),
 status VARCHAR(24) NOT NULL,
 created_at TIMESTAMP WITH TIME ZONE NOT NULL,
 updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
 CONSTRAINT ck_service_pricing_model CHECK (pricing_model IN ('FIXED','FROM_PRICE','QUOTE')),
 CONSTRAINT ck_service_price CHECK (price IS NULL OR price >= 0),
 CONSTRAINT ck_service_status CHECK (status IN ('DRAFT','ACTIVE','INACTIVE'))
);
CREATE INDEX ix_services_public ON service_offerings(status,created_at DESC);
CREATE INDEX ix_services_provider ON service_offerings(provider_profile_id,status);

CREATE TABLE service_requests (
 id UUID PRIMARY KEY,
 customer_id UUID NOT NULL REFERENCES users(id),
 offering_id UUID NOT NULL REFERENCES service_offerings(id),
 description TEXT NOT NULL,
 proposed_date TIMESTAMP WITH TIME ZONE,
 location VARCHAR(500),
 status VARCHAR(32) NOT NULL,
 created_at TIMESTAMP WITH TIME ZONE NOT NULL,
 updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
 CONSTRAINT ck_service_request_status CHECK (status IN ('SUBMITTED','ACCEPTED','REJECTED','AWAITING_PAYMENT','PAID','IN_PROGRESS','COMPLETED','CANCELLED'))
);
CREATE INDEX ix_service_requests_customer ON service_requests(customer_id,created_at DESC);
CREATE INDEX ix_service_requests_offering ON service_requests(offering_id,status,created_at DESC);

CREATE TABLE service_transactions (
 id UUID PRIMARY KEY,
 service_request_id UUID NOT NULL UNIQUE REFERENCES service_requests(id),
 payment_id UUID REFERENCES payments(id),
 amount NUMERIC(19,4) NOT NULL,
 commission_amount NUMERIC(19,4) NOT NULL,
 status VARCHAR(24) NOT NULL,
 created_at TIMESTAMP WITH TIME ZONE NOT NULL,
 CONSTRAINT ck_service_transaction_amounts CHECK (amount >= 0 AND commission_amount >= 0),
 CONSTRAINT ck_service_transaction_status CHECK (status IN ('PENDING','PAID','CANCELLED','REFUNDED'))
);

CREATE TABLE rental_listings (
 id UUID PRIMARY KEY,
 owner_user_id UUID NOT NULL REFERENCES users(id),
 category_id UUID REFERENCES categories(id),
 title VARCHAR(180) NOT NULL,
 description TEXT,
 location VARCHAR(500) NOT NULL,
 price NUMERIC(19,4) NOT NULL,
 currency VARCHAR(3) NOT NULL,
 pricing_period VARCHAR(16) NOT NULL,
 conditions TEXT,
 status VARCHAR(24) NOT NULL,
 published_at TIMESTAMP WITH TIME ZONE,
 expires_at TIMESTAMP WITH TIME ZONE,
 created_at TIMESTAMP WITH TIME ZONE NOT NULL,
 updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
 CONSTRAINT ck_rental_price CHECK (price >= 0),
 CONSTRAINT ck_rental_period CHECK (pricing_period IN ('DAY','WEEK','MONTH','OTHER')),
 CONSTRAINT ck_rental_status CHECK (status IN ('DRAFT','PENDING_REVIEW','PUBLISHED','PAUSED','REJECTED','EXPIRED','REMOVED'))
);
CREATE INDEX ix_rental_listings_public ON rental_listings(status,created_at DESC);
CREATE INDEX ix_rental_listings_owner ON rental_listings(owner_user_id,created_at DESC);

CREATE TABLE rental_media (
 id UUID PRIMARY KEY,
 listing_id UUID NOT NULL REFERENCES rental_listings(id) ON DELETE CASCADE,
 file_url VARCHAR(2048) NOT NULL,
 sort_order INTEGER NOT NULL
);
CREATE INDEX ix_rental_media_listing ON rental_media(listing_id,sort_order);

CREATE TABLE rental_inquiries (
 id UUID PRIMARY KEY,
 listing_id UUID NOT NULL REFERENCES rental_listings(id),
 interested_user_id UUID NOT NULL REFERENCES users(id),
 message VARCHAR(3000) NOT NULL,
 created_at TIMESTAMP WITH TIME ZONE NOT NULL,
 status VARCHAR(24) NOT NULL,
 CONSTRAINT ck_rental_inquiry_status CHECK (status IN ('SUBMITTED','CLOSED'))
);
CREATE INDEX ix_rental_inquiries_listing ON rental_inquiries(listing_id,created_at DESC);
CREATE INDEX ix_rental_inquiries_user ON rental_inquiries(interested_user_id,created_at DESC);
