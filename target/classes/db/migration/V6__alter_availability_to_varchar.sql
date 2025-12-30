-- V6: convert maid_profiles.availability from postgres enum to varchar to match JPA string mapping

-- Note: this will preserve current values by casting to text
ALTER TABLE maid_profiles
  ALTER COLUMN availability TYPE varchar(20) USING availability::text;

ALTER TABLE maid_profiles
  ALTER COLUMN availability SET DEFAULT 'flexible';
