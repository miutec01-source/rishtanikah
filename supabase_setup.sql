-- Supabase SQL Setup for RishtaNikah (Final Update)

-- Profiles Table
CREATE TABLE IF NOT EXISTS profiles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    registration_no TEXT UNIQUE,
    name TEXT NOT NULL,
    gender TEXT CHECK (gender IN ('male', 'female')) NOT NULL,
    age INTEGER NOT NULL,
    city TEXT NOT NULL,
    caste TEXT NOT NULL,
    marital_status TEXT NOT NULL,
    education TEXT NOT NULL,
    occupation TEXT NOT NULL,
    height TEXT NOT NULL,
    phone TEXT NOT NULL,
    photo_url TEXT,
    notes TEXT, -- Additional notes for candidate

    -- Partner Preferences
    preferred_age_min INTEGER,
    preferred_age_max INTEGER,
    preferred_city TEXT,
    preferred_caste TEXT,
    preferred_education TEXT,
    preferred_marital_status TEXT,
    preferred_height TEXT,
    additional_requirements TEXT,

    status TEXT DEFAULT 'pending' CHECK (status IN ('pending', 'approved', 'rejected')),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now()) NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now()) NOT NULL
);

-- Contact Logs Table
CREATE TABLE IF NOT EXISTS contact_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    profile_id UUID REFERENCES profiles(id) ON DELETE CASCADE,
    matched_profile_id UUID REFERENCES profiles(id) ON DELETE CASCADE,
    contact_date TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now()) NOT NULL,
    notes TEXT,
    status TEXT
);

-- Staff Users Table
CREATE TABLE IF NOT EXISTS staff_users (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    name TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now()) NOT NULL
);

-- Sequence for registration number
CREATE SEQUENCE IF NOT EXISTS reg_no_seq START 1;

-- Function to generate unique registration number
CREATE OR REPLACE FUNCTION generate_reg_no()
RETURNS TRIGGER AS $$
BEGIN
  IF NEW.registration_no IS NULL THEN
    NEW.registration_no := 'RN-' || LPAD(nextval('reg_no_seq')::text, 5, '0');
  END IF;
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Trigger to auto-generate reg_no
DROP TRIGGER IF EXISTS tr_generate_reg_no ON profiles;
CREATE TRIGGER tr_generate_reg_no
BEFORE INSERT ON profiles
FOR EACH ROW
EXECUTE FUNCTION generate_reg_no();

-- Enable RLS
ALTER TABLE profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE contact_logs ENABLE ROW LEVEL SECURITY;
ALTER TABLE staff_users ENABLE ROW LEVEL SECURITY;

-- Policies for Profiles
CREATE POLICY "Enable insert for all" ON profiles FOR INSERT WITH CHECK (true);
CREATE POLICY "Staff can view all profiles" ON profiles FOR SELECT USING (auth.role() = 'authenticated');
CREATE POLICY "Staff can update profiles" ON profiles FOR UPDATE USING (auth.role() = 'authenticated');
CREATE POLICY "Staff can delete profiles" ON profiles FOR DELETE USING (auth.role() = 'authenticated');

-- Storage Setup (Run these manually in Supabase if SQL doesn't support storage schema directly)
-- INSERT INTO storage.buckets (id, name, public) VALUES ('profile_photos', 'profile_photos', true);
-- CREATE POLICY "Staff can upload photos" ON storage.objects FOR INSERT WITH CHECK (bucket_id = 'profile_photos' AND auth.role() = 'authenticated');
-- CREATE POLICY "Public can view photos" ON storage.objects FOR SELECT USING (bucket_id = 'profile_photos');
