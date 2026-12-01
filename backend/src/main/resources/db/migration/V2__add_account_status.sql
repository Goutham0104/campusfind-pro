-- V2: Add account_status and review audit columns to users

ALTER TABLE users ADD COLUMN IF NOT EXISTS account_status VARCHAR(20) NOT NULL DEFAULT 'APPROVED';
ALTER TABLE users ADD COLUMN IF NOT EXISTS reviewed_by VARCHAR(255);
ALTER TABLE users ADD COLUMN IF NOT EXISTS reviewed_at TIMESTAMP;
