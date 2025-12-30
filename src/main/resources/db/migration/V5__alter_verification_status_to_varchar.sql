-- Flyway migration: change verification_status enum columns to varchar so JPA EnumType.STRING works cleanly
ALTER TABLE employer_profiles
  ALTER COLUMN verification_status TYPE varchar(20) USING verification_status::text;
ALTER TABLE employer_profiles
  ALTER COLUMN verification_status SET DEFAULT 'pending';

ALTER TABLE maid_profiles
  ALTER COLUMN verification_status TYPE varchar(20) USING verification_status::text;
ALTER TABLE maid_profiles
  ALTER COLUMN verification_status SET DEFAULT 'pending';

-- background_check_status was initially created as verification_status in V1; cast it to varchar as well
ALTER TABLE maid_profiles
  ALTER COLUMN background_check_status TYPE varchar(20) USING background_check_status::text;
ALTER TABLE maid_profiles
  ALTER COLUMN background_check_status SET DEFAULT 'pending';
