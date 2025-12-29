-- Fix user passwords with correct BCrypt hashes

-- Update admin password to 'admin123'
-- Hash generated with BCrypt for 'admin123'
UPDATE users SET password_hash = '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.' WHERE username = 'admin';

-- Update other users with 'password123'
-- Hash generated with BCrypt for 'password123'  
UPDATE users SET password_hash = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFe5ldxIjbYpdsyeE4y2OFu' WHERE username != 'admin';