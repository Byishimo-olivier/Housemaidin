-- Add public key for users (for end-to-end encryption)
ALTER TABLE users ADD COLUMN public_key text;