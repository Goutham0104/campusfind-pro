-- V3: Align notifications table with Notification.java (recipient_id NOT NULL FK -> users(id))

ALTER TABLE notifications ADD COLUMN IF NOT EXISTS recipient_id BIGINT REFERENCES users(id);
UPDATE notifications SET recipient_id = user_id WHERE recipient_id IS NULL;
ALTER TABLE notifications ALTER COLUMN recipient_id SET NOT NULL;
ALTER TABLE notifications DROP COLUMN IF EXISTS user_id;
