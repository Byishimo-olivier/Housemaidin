-- V1: Initial schema for House Maid Recruiting System (PostgreSQL)

-- Enum types
CREATE TYPE salary_type AS ENUM ('hourly','daily','monthly');
CREATE TYPE contract_status AS ENUM ('draft','pending','signed','active','completed','terminated');
CREATE TYPE document_type AS ENUM ('national_id','passport','certificate','license','reference','other');
CREATE TYPE verification_status AS ENUM ('pending','verified','rejected');
CREATE TYPE job_type AS ENUM ('full-time','part-time','temporary');
CREATE TYPE job_status AS ENUM ('open','closed','filled');
CREATE TYPE availability_enum AS ENUM ('full-time','part-time','flexible');
CREATE TYPE application_status AS ENUM ('pending','accepted','rejected','withdrawn');
CREATE TYPE notification_type AS ENUM ('application','message','contract','rating','verification','job_match','system');
CREATE TYPE transaction_status AS ENUM ('pending','completed','failed','refunded');
CREATE TYPE payment_method AS ENUM ('card','bank_transfer','mobile_money');
CREATE TYPE rating_category AS ENUM ('professionalism','reliability','communication','quality');
CREATE TYPE user_role_type AS ENUM ('user','admin','employer','maid');
CREATE TYPE user_type_enum AS ENUM ('employer','maid');

-- Users table (minimal, used by many FK relationships)
CREATE TABLE IF NOT EXISTS users (
  id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  email varchar(255) NOT NULL UNIQUE,
  password varchar(255) NOT NULL,
  role user_role_type NOT NULL DEFAULT 'user',
  phone varchar(20),
  user_type user_type_enum,
  profile_completed boolean DEFAULT false,
  verified boolean DEFAULT false,
  created_at timestamp NOT NULL DEFAULT now()
);

-- Analytics
CREATE TABLE analytics (
  id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  date timestamp NOT NULL,
  total_users INT DEFAULT 0,
  total_employers INT DEFAULT 0,
  total_maids INT DEFAULT 0,
  total_jobs INT DEFAULT 0,
  total_applications INT DEFAULT 0,
  total_contracts INT DEFAULT 0,
  total_revenue numeric(12,2) DEFAULT 0,
  average_rating numeric(3,2) DEFAULT 0,
  created_at timestamp NOT NULL DEFAULT now()
);

-- Contracts
CREATE TABLE contracts (
  id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  employer_id INT NOT NULL,
  maid_id INT NOT NULL,
  job_id INT,
  title varchar(255) NOT NULL,
  description text,
  start_date timestamp NOT NULL,
  end_date timestamp,
  salary numeric(10,2) NOT NULL,
  salary_type salary_type DEFAULT 'monthly',
  terms text,
  status contract_status DEFAULT 'draft',
  employer_signed_at timestamp,
  maid_signed_at timestamp,
  created_at timestamp NOT NULL DEFAULT now(),
  updated_at timestamp NOT NULL DEFAULT now()
);

-- Conversations
CREATE TABLE conversations (
  id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  user1_id INT NOT NULL,
  user2_id INT NOT NULL,
  last_message text,
  last_message_at timestamp,
  created_at timestamp NOT NULL DEFAULT now(),
  updated_at timestamp NOT NULL DEFAULT now()
);

-- Documents
CREATE TABLE documents (
  id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  user_id INT NOT NULL,
  document_type document_type NOT NULL,
  document_name varchar(255),
  document_url varchar(500) NOT NULL,
  verification_status verification_status DEFAULT 'pending',
  verification_notes text,
  verified_by INT,
  verified_at timestamp,
  created_at timestamp NOT NULL DEFAULT now(),
  updated_at timestamp NOT NULL DEFAULT now()
);

-- Employer profiles
CREATE TABLE employer_profiles (
  id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  user_id INT NOT NULL,
  company_name varchar(255),
  business_type varchar(100),
  address text,
  city varchar(100),
  country varchar(100),
  profile_image varchar(500),
  description text,
  verification_status verification_status DEFAULT 'pending',
  rating numeric(3,2) DEFAULT 0,
  total_reviews INT DEFAULT 0,
  created_at timestamp NOT NULL DEFAULT now(),
  updated_at timestamp NOT NULL DEFAULT now()
);

-- Job applications
CREATE TABLE job_applications (
  id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  job_id INT NOT NULL,
  maid_id INT NOT NULL,
  status application_status DEFAULT 'pending',
  cover_letter text,
  applied_at timestamp NOT NULL DEFAULT now(),
  responded_at timestamp,
  created_at timestamp NOT NULL DEFAULT now(),
  updated_at timestamp NOT NULL DEFAULT now()
);

-- Jobs
CREATE TABLE jobs (
  id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  employer_id INT NOT NULL,
  title varchar(255) NOT NULL,
  description text NOT NULL,
  requirements jsonb,
  salary_min numeric(10,2),
  salary_max numeric(10,2),
  salary_type salary_type DEFAULT 'monthly',
  location varchar(255) NOT NULL,
  city varchar(100),
  country varchar(100),
  job_type job_type DEFAULT 'full-time',
  status job_status DEFAULT 'open',
  experience_required INT DEFAULT 0,
  start_date timestamp,
  end_date timestamp,
  created_at timestamp NOT NULL DEFAULT now(),
  updated_at timestamp NOT NULL DEFAULT now()
);

-- Maid profiles
CREATE TABLE maid_profiles (
  id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  user_id INT NOT NULL,
  date_of_birth timestamp,
  experience INT DEFAULT 0,
  specializations jsonb,
  languages jsonb,
  certifications jsonb,
  profile_image varchar(500),
  bio text,
  hourly_rate numeric(8,2),
  availability availability_enum DEFAULT 'flexible',
  verification_status verification_status DEFAULT 'pending',
  background_check_status verification_status DEFAULT 'pending',
  rating numeric(3,2) DEFAULT 0,
  total_reviews INT DEFAULT 0,
  created_at timestamp NOT NULL DEFAULT now(),
  updated_at timestamp NOT NULL DEFAULT now()
);

-- Messages
CREATE TABLE messages (
  id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  conversation_id INT NOT NULL,
  sender_id INT NOT NULL,
  receiver_id INT NOT NULL,
  content text NOT NULL,
  is_read boolean DEFAULT false,
  created_at timestamp NOT NULL DEFAULT now()
);

-- Notification preferences
CREATE TABLE notification_preferences (
  id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  user_id INT NOT NULL,
  email_notifications boolean DEFAULT true,
  sms_notifications boolean DEFAULT true,
  application_notifications boolean DEFAULT true,
  message_notifications boolean DEFAULT true,
  contract_notifications boolean DEFAULT true,
  rating_notifications boolean DEFAULT true,
  job_match_notifications boolean DEFAULT true,
  created_at timestamp NOT NULL DEFAULT now(),
  updated_at timestamp NOT NULL DEFAULT now()
);
ALTER TABLE notification_preferences ADD CONSTRAINT notification_preferences_user_id_unique UNIQUE (user_id);

-- Notifications
CREATE TABLE notifications (
  id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  user_id INT NOT NULL,
  type notification_type NOT NULL,
  title varchar(255) NOT NULL,
  content text,
  related_id INT,
  is_read boolean DEFAULT false,
  created_at timestamp NOT NULL DEFAULT now()
);

-- Ratings
CREATE TABLE ratings (
  id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  from_user_id INT NOT NULL,
  to_user_id INT NOT NULL,
  contract_id INT,
  rating INT NOT NULL,
  review text,
  category rating_category,
  created_at timestamp NOT NULL DEFAULT now(),
  updated_at timestamp NOT NULL DEFAULT now()
);

-- Saved jobs
CREATE TABLE saved_jobs (
  id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  maid_id INT NOT NULL,
  job_id INT NOT NULL,
  saved_at timestamp NOT NULL DEFAULT now()
);

-- Transactions
CREATE TABLE transactions (
  id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  contract_id INT NOT NULL,
  amount numeric(10,2) NOT NULL,
  status transaction_status DEFAULT 'pending',
  payment_method payment_method,
  transaction_reference varchar(255),
  created_at timestamp NOT NULL DEFAULT now(),
  updated_at timestamp NOT NULL DEFAULT now()
);

-- Simple foreign key constraints (optional):
ALTER TABLE employer_profiles ADD CONSTRAINT fk_employer_profiles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;
ALTER TABLE maid_profiles ADD CONSTRAINT fk_maid_profiles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;
ALTER TABLE jobs ADD CONSTRAINT fk_jobs_employer FOREIGN KEY (employer_id) REFERENCES users(id) ON DELETE CASCADE;
ALTER TABLE contracts ADD CONSTRAINT fk_contracts_employer FOREIGN KEY (employer_id) REFERENCES users(id) ON DELETE CASCADE;
ALTER TABLE contracts ADD CONSTRAINT fk_contracts_maid FOREIGN KEY (maid_id) REFERENCES users(id) ON DELETE CASCADE;
ALTER TABLE job_applications ADD CONSTRAINT fk_job_applications_job FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE;
ALTER TABLE job_applications ADD CONSTRAINT fk_job_applications_maid FOREIGN KEY (maid_id) REFERENCES users(id) ON DELETE CASCADE;

-- Indexes for common queries
CREATE INDEX idx_jobs_title ON jobs USING gin (to_tsvector('english', title || ' ' || coalesce(description, '')));
CREATE INDEX idx_users_email ON users(email);

-- End of migration
