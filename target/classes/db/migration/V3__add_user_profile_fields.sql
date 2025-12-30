-- Add user display/profile fields used by frontend
ALTER TABLE users ADD COLUMN full_name varchar(255);
ALTER TABLE users ADD COLUMN avatar varchar(1024);
ALTER TABLE users ADD COLUMN location varchar(255);
