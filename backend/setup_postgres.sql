-- CreatorRise PostgreSQL Database Initialization Script
-- Run with: psql -U postgres -f setup_postgres.sql

-- 1. Create database
CREATE DATABASE creatorrise_db WITH OWNER postgres ENCODING 'UTF8';

-- 2. Connect to database
\c creatorrise_db;

-- 3. Grant schema permissions
GRANT ALL PRIVILEGES ON DATABASE creatorrise_db TO postgres;
GRANT ALL ON SCHEMA public TO postgres;

-- Verification
SELECT current_database(), current_user;
