-- Add resume column to users for storing CV URL
ALTER TABLE users
ADD COLUMN resume text;