-- Cloudflare D1 Schema for RishtaNikah

-- admin_users table
CREATE TABLE IF NOT EXISTS admin_users (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    password_hash TEXT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- profiles table
CREATE TABLE IF NOT EXISTS profiles (
    id TEXT PRIMARY KEY,
    registration_no TEXT UNIQUE,
    name TEXT NOT NULL,
    gender TEXT NOT NULL,
    age INTEGER NOT NULL,
    city TEXT NOT NULL,
    caste TEXT NOT NULL,
    marital_status TEXT NOT NULL,
    education TEXT NOT NULL,
    occupation TEXT NOT NULL,
    height TEXT NOT NULL,
    phone TEXT NOT NULL,
    photo_url TEXT,
    notes TEXT,
    preferred_age_min INTEGER,
    preferred_age_max INTEGER,
    preferred_city TEXT,
    preferred_caste TEXT,
    preferred_education TEXT,
    preferred_marital_status TEXT,
    preferred_height TEXT,
    additional_requirements TEXT,
    status TEXT DEFAULT 'pending', -- 'approved', 'rejected', 'pending'
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- contact_logs table
CREATE TABLE IF NOT EXISTS contact_logs (
    id TEXT PRIMARY KEY,
    profile_id TEXT NOT NULL,
    matched_profile_id TEXT NOT NULL,
    contact_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    notes TEXT,
    status TEXT,
    FOREIGN KEY (profile_id) REFERENCES profiles(id) ON DELETE CASCADE,
    FOREIGN KEY (matched_profile_id) REFERENCES profiles(id) ON DELETE CASCADE
);

-- registration_submissions table (Public submissions)
-- Note: We can also just use the profiles table with 'pending' status.
-- But the user asked for this explicitly.
CREATE TABLE IF NOT EXISTS registration_submissions (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    gender TEXT NOT NULL,
    age INTEGER NOT NULL,
    city TEXT NOT NULL,
    caste TEXT NOT NULL,
    phone TEXT NOT NULL,
    education TEXT,
    occupation TEXT,
    submitted_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    processed BOOLEAN DEFAULT 0
);
