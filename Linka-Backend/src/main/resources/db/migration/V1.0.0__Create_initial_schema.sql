-- Linka Database Schema - Initial Setup
-- Version: V1.0.0
-- Description: Initial database schema for Linka marketplace

-- Create database extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Create base table structure
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    phone_number VARCHAR(20) UNIQUE NOT NULL,
    user_type VARCHAR(20) NOT NULL CHECK (user_type IN ('INDIVIDUAL', 'BUSINESS')),
    verification_status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (verification_status IN ('PENDING', 'VERIFIED', 'REJECTED', 'UNDER_REVIEW')),
    
    -- User Profile Fields
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    display_name VARCHAR(150),
    profile_picture_url TEXT,
    
    -- Individual Verification Fields
    nin_number VARCHAR(20),
    nin_front_image_url TEXT,
    nin_back_image_url TEXT,
    liveness_image_url TEXT,
    nin_verified BOOLEAN DEFAULT FALSE,
    
    -- Business Verification Fields
    business_name VARCHAR(200),
    business_registration_number VARCHAR(50),
    business_license_url TEXT,
    business_location VARCHAR(200),
    contact_person_name VARCHAR(150),
    business_verified BOOLEAN DEFAULT FALSE,
    
    -- Location & Preferences
    preferred_location VARCHAR(200),
    default_currency VARCHAR(3) DEFAULT 'UGX',
    language_preference VARCHAR(5) DEFAULT 'en',
    
    -- Account Security
    is_phone_verified BOOLEAN DEFAULT FALSE,
    is_email_verified BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    last_login_at TIMESTAMP,
    failed_login_attempts INTEGER DEFAULT 0,
    account_locked_until TIMESTAMP,
    
    -- Audit fields
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active_audit BOOLEAN DEFAULT TRUE
);

-- Create listings table
CREATE TABLE IF NOT EXISTS listings (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    category VARCHAR(30) NOT NULL CHECK (category IN ('HOMES_LAND', 'VEHICLES', 'BODA_BODAS', 'GOODS_MORE')),
    
    -- Pricing
    price_ugx DECIMAL(15,2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'UGX',
    negotiable BOOLEAN DEFAULT TRUE,
    
    -- Location Information
    location VARCHAR(200) NOT NULL,
    specific_location VARCHAR(200),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    map_address TEXT,
    
    -- Images stored as JSON array of URLs
    image_urls TEXT[], -- PostgreSQL array for multiple images
    primary_image_url TEXT,
    
    -- Listing Status
    status VARCHAR(20) DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'SOLD', 'EXPIRED', 'DRAFT', 'PAUSED')),
    view_count INTEGER DEFAULT 0,
    favorite_count INTEGER DEFAULT 0,
    contact_count INTEGER DEFAULT 0,
    
    -- Contact Information
    show_phone_number BOOLEAN DEFAULT TRUE,
    allow_chat BOOLEAN DEFAULT TRUE,
    featured BOOLEAN DEFAULT FALSE,
    
    -- Homes & Land specific fields
    property_type VARCHAR(10) CHECK (property_type IN ('RENT', 'SALE', 'BOTH')),
    bedrooms INTEGER,
    bathrooms INTEGER,
    square_feet INTEGER,
    furnished BOOLEAN DEFAULT FALSE,
    has_parking BOOLEAN DEFAULT FALSE,
    has_security BOOLEAN DEFAULT FALSE,
    land_size INTEGER,
    deed_type VARCHAR(50),
    
    -- Vehicles specific fields
    vehicle_make VARCHAR(50),
    vehicle_model VARCHAR(50),
    vehicle_year INTEGER,
    mileage_km INTEGER,
    vehicle_condition VARCHAR(15) CHECK (vehicle_condition IN ('NEW', 'USED_GOOD', 'USED_FAIR', 'USED_POOR')),
    fuel_type VARCHAR(20),
    transmission VARCHAR(15),
    vehicle_type VARCHAR(20),
    engine_size VARCHAR(10),
    has_logbook BOOLEAN DEFAULT FALSE,
    logbook_image_url TEXT,
    
    -- Boda Boda specific fields
    boda_make VARCHAR(30),
    boda_stage VARCHAR(50),
    license_plate VARCHAR(15),
    
    -- General Goods specific fields
    goods_category VARCHAR(50),
    item_condition VARCHAR(20),
    brand VARCHAR(50),
    model VARCHAR(50),
    size VARCHAR(20),
    color VARCHAR(30),
    
    -- Payment and Availability
    payment_options TEXT,
    delivery_available BOOLEAN DEFAULT FALSE,
    meeting_location VARCHAR(200),
    availability_status VARCHAR(20) DEFAULT 'AVAILABLE' CHECK (availability_status IN ('AVAILABLE', 'RESERVED', 'SOLD')),
    
    -- Owner relationship
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    
    -- Moderation
    is_approved BOOLEAN DEFAULT FALSE,
    admin_notes TEXT,
    reported_count INTEGER DEFAULT 0,
    verified_seller BOOLEAN DEFAULT FALSE,
    
    -- Audit fields
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active_audit BOOLEAN DEFAULT TRUE
);

-- Create conversations table
CREATE TABLE IF NOT EXISTS conversations (
    id BIGSERIAL PRIMARY KEY,
    participant1_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    participant2_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    last_message TEXT,
    last_message_at TIMESTAMP,
    participant1_unread_count INTEGER DEFAULT 0,
    participant2_unread_count INTEGER DEFAULT 0,
    participant1_archived BOOLEAN DEFAULT FALSE,
    participant2_archived BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active_audit BOOLEAN DEFAULT TRUE,
    CONSTRAINT unique_conversation UNIQUE (participant1_id, participant2_id)
);

-- Create messages table
CREATE TABLE IF NOT EXISTS messages (
    id BIGSERIAL PRIMARY KEY,
    conversation_id BIGINT NOT NULL REFERENCES conversations(id) ON DELETE CASCADE,
    sender_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    receiver_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    content VARCHAR(1000) NOT NULL,
    message_type VARCHAR(20) DEFAULT 'TEXT' CHECK (message_type IN ('TEXT', 'IMAGE', 'QUICK_REPLY', 'LOCATION')),
    is_read BOOLEAN DEFAULT FALSE,
    read_at TIMESTAMP,
    quick_reply_key VARCHAR(50),
    location_latitude DOUBLE PRECISION,
    location_longitude DOUBLE PRECISION,
    location_name VARCHAR(200),
    is_deleted_by_sender BOOLEAN DEFAULT FALSE,
    is_deleted_by_receiver BOOLEAN DEFAULT FALSE,
    edited_at TIMESTAMP,
    original_content TEXT,
    safety_reported BOOLEAN DEFAULT FALSE,
    safety_reason TEXT,
    is_system_message BOOLEAN DEFAULT FALSE,
    system_message_type VARCHAR(50),
    is_automated BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active_audit BOOLEAN DEFAULT TRUE
);

-- Create user_blocks table
CREATE TABLE IF NOT EXISTS user_blocks (
    id BIGSERIAL PRIMARY KEY,
    from_user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    to_user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    reason TEXT,
    is_permanent BOOLEAN DEFAULT TRUE,
    unblock_at TIMESTAMP,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active_audit BOOLEAN DEFAULT TRUE,
    CONSTRAINT unique_user_block UNIQUE (from_user_id, to_user_id)
);

-- Create user_favorites table
CREATE TABLE IF NOT EXISTS user_favorites (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    listing_id BIGINT NOT NULL REFERENCES listings(id) ON DELETE CASCADE,
    notes TEXT,
    reminder_date TIMESTAMP,
    alert_price DECIMAL(15,2),
    is_private BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active_audit BOOLEAN DEFAULT TRUE,
    CONSTRAINT unique_user_favorite UNIQUE (user_id, listing_id)
);

-- Create verification_workflows table
CREATE TABLE IF NOT EXISTS verification_workflows (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    verification_type VARCHAR(20) NOT NULL CHECK (verification_type IN ('INDIVIDUAL', 'BUSINESS')),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'VERIFIED', 'REJECTED', 'UNDER_REVIEW')),
    
    -- NIN Verification Steps
    nin_submitted BOOLEAN DEFAULT FALSE,
    nin_front_image_url TEXT,
    nin_back_image_url TEXT,
    liveness_image_url TEXT,
    nin_verified BOOLEAN,
    nin_verification_result VARCHAR(50),
    nin_verified_at TIMESTAMP,
    nin_api_response TEXT,
    
    -- Business License Verification
    business_license_submitted BOOLEAN DEFAULT FALSE,
    business_license_url TEXT,
    ursb_registration_number VARCHAR(50),
    business_verified BOOLEAN,
    business_verification_result VARCHAR(50),
    business_verified_at TIMESTAMP,
    business_api_response TEXT,
    
    -- Admin Review
    requires_admin_review BOOLEAN DEFAULT FALSE,
    admin_review_notes TEXT,
    reviewed_by_admin_id BIGINT,
    reviewed_at TIMESTAMP,
    rejection_reason TEXT,
    
    -- API Integration Details
    verification_provider VARCHAR(50),
    provider_reference_id VARCHAR(100),
    api_call_timestamp TIMESTAMP,
    processing_time_ms BIGINT,
    retry_count INTEGER DEFAULT 0,
    last_retry_at TIMESTAMP,
    next_retry_at TIMESTAMP,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active_audit BOOLEAN DEFAULT TRUE
);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_phone ON users(phone_number);
CREATE INDEX IF NOT EXISTS idx_users_type_status ON users(user_type, verification_status);
CREATE INDEX IF NOT EXISTS idx_users_active ON users(is_active_audit);

CREATE INDEX IF NOT EXISTS idx_listings_category ON listings(category);
CREATE INDEX IF NOT EXISTS idx_listings_status ON listings(status);
CREATE INDEX IF NOT EXISTS idx_listings_location ON listings(location);
CREATE INDEX IF NOT EXISTS idx_listings_price ON listings(price_ugx);
CREATE INDEX IF NOT EXISTS idx_listings_user ON listings(user_id);
CREATE INDEX IF NOT EXISTS idx_listings_created ON listings(created_at);

CREATE INDEX IF NOT EXISTS idx_conversations_participant1 ON conversations(participant1_id);
CREATE INDEX IF NOT EXISTS idx_conversations_participant2 ON conversations(participant2_id);
CREATE INDEX IF NOT EXISTS idx_conversations_active ON conversations(is_active);

CREATE INDEX IF NOT EXISTS idx_messages_conversation ON messages(conversation_id);
CREATE INDEX IF NOT EXISTS idx_messages_sender ON messages(sender_id);
CREATE INDEX IF NOT EXISTS idx_messages_receiver ON messages(receiver_id);
CREATE INDEX IF NOT EXISTS idx_messages_created ON messages(created_at);

CREATE INDEX IF NOT EXISTS idx_verification_workflows_user ON verification_workflows(user_id);
CREATE INDEX IF NOT EXISTS idx_verification_workflows_status ON verification_workflows(status);

-- Create triggers for updated_at timestamps
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Apply triggers to all tables with updated_at
DO $$
DECLARE
    t TEXT;
BEGIN
    FOR t IN 
        SELECT table_name 
        FROM information_schema.columns 
        WHERE column_name = 'updated_at' AND table_schema = 'public'
    LOOP
        EXECUTE format('DROP TRIGGER IF EXISTS trigger_update_%s ON %s', t, t);
        EXECUTE format('CREATE TRIGGER trigger_update_%s BEFORE UPDATE ON %s FOR EACH ROW EXECUTE FUNCTION update_updated_at_column()', t, t);
    END LOOP;
END $$;