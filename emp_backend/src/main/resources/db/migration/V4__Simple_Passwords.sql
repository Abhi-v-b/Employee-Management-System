-- Temporarily use simple passwords for testing
-- Note: This is only for development/testing purposes

-- Update admin with a simple password hash for 'admin'
-- This is the BCrypt hash for 'admin' with strength 4 (faster for testing)
UPDATE users SET password_hash = '$2a$04$EhRyIOiKXZwbBZaYqcLAuOz5QAfeVaC/rEfsYHpIVspQNYOHUuWQm' WHERE username = 'admin';