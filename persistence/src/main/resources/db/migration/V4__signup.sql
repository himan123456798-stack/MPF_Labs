ALTER TABLE users ADD COLUMN email VARCHAR(128);
ALTER TABLE users ADD COLUMN nickname VARCHAR(128);
ALTER TABLE users ADD COLUMN verified BOOLEAN DEFAULT FALSE NOT NULL;
ALTER TABLE users ADD COLUMN verification_token VARCHAR(255);

-- Preserve existing user IDs and comment foreign keys. Legacy accounts cannot log in.
UPDATE users SET email = CONCAT('legacy-', id, '@invalid.example'), nickname = username;
ALTER TABLE users ALTER COLUMN email SET NOT NULL;
ALTER TABLE users ALTER COLUMN nickname SET NOT NULL;
ALTER TABLE users ADD CONSTRAINT users_email_unique UNIQUE (email);
ALTER TABLE users ADD CONSTRAINT users_verification_token_unique UNIQUE (verification_token);
