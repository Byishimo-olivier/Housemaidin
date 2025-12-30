-- V2: Change notifications.type from enum to varchar for better compatibility
ALTER TABLE notifications ALTER COLUMN type TYPE varchar USING type::text;
-- If needed: ensure length and NOT NULL
ALTER TABLE notifications ALTER COLUMN type SET NOT NULL;