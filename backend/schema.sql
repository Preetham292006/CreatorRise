-- CreatorRise Production PostgreSQL Database Schema

CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_onboarding_completed BOOLEAN DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS creator_dna (
    id SERIAL PRIMARY KEY,
    user_id INTEGER REFERENCES users(id) ON DELETE CASCADE,
    age_group VARCHAR(50),
    country VARCHAR(100),
    preferred_language VARCHAR(50),
    content_language VARCHAR(50),
    interests TEXT,
    selected_domains TEXT,
    selected_platforms TEXT,
    experience_level VARCHAR(50),
    available_time_daily VARCHAR(50),
    equipment_budget VARCHAR(50),
    current_equipment VARCHAR(100),
    camera_comfort VARCHAR(50),
    primary_goal VARCHAR(100),
    target_followers_count INTEGER DEFAULT 1000,
    progress_score INTEGER DEFAULT 30,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS domains (
    id SERIAL PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    primary_platform VARCHAR(50),
    icon_res_name VARCHAR(100),
    total_courses INTEGER DEFAULT 0
);

CREATE TABLE IF NOT EXISTS courses (
    id SERIAL PRIMARY KEY,
    domain_id INTEGER REFERENCES domains(id) ON DELETE CASCADE,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    difficulty VARCHAR(50),
    estimated_minutes INTEGER DEFAULT 60,
    total_lessons INTEGER DEFAULT 0,
    icon_name VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS lessons (
    id SERIAL PRIMARY KEY,
    course_id INTEGER REFERENCES courses(id) ON DELETE CASCADE,
    order_index INTEGER DEFAULT 1,
    title VARCHAR(200) NOT NULL,
    subtitle VARCHAR(250),
    duration_minutes INTEGER DEFAULT 15,
    summary TEXT,
    content_body TEXT,
    practical_exercise TEXT,
    key_takeaways TEXT,
    quiz_question TEXT,
    quiz_option_a TEXT,
    quiz_option_b TEXT,
    quiz_option_c TEXT,
    quiz_option_d TEXT,
    quiz_correct_index INTEGER DEFAULT 0
);

CREATE TABLE IF NOT EXISTS lesson_progress (
    id SERIAL PRIMARY KEY,
    user_id INTEGER REFERENCES users(id) ON DELETE CASCADE,
    lesson_id INTEGER REFERENCES lessons(id) ON DELETE CASCADE,
    is_completed BOOLEAN DEFAULT FALSE,
    quiz_score INTEGER DEFAULT 0,
    completed_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, lesson_id)
);

CREATE TABLE IF NOT EXISTS chat_messages (
    id SERIAL PRIMARY KEY,
    user_id INTEGER REFERENCES users(id) ON DELETE CASCADE,
    sender VARCHAR(20) NOT NULL, -- 'user' or 'coach'
    message_text TEXT NOT NULL,
    timestamp TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    action_type VARCHAR(50),
    action_payload TEXT
);

CREATE TABLE IF NOT EXISTS content_plans (
    id SERIAL PRIMARY KEY,
    user_id INTEGER REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(250) NOT NULL,
    platform VARCHAR(50) NOT NULL,
    niche VARCHAR(100),
    stage VARCHAR(50) DEFAULT 'Draft',
    hook TEXT,
    script_outline TEXT,
    call_to_action TEXT,
    thumbnail_concept TEXT,
    visual_direction TEXT,
    scheduled_date TIMESTAMP WITH TIME ZONE,
    is_checklist_passed BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS trends (
    id SERIAL PRIMARY KEY,
    platform VARCHAR(50) NOT NULL,
    topic VARCHAR(200) NOT NULL,
    hook_pattern TEXT,
    why_it_works TEXT,
    category VARCHAR(100),
    viral_score INTEGER DEFAULT 85,
    suggested_angle TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS performance_records (
    id SERIAL PRIMARY KEY,
    user_id INTEGER REFERENCES users(id) ON DELETE CASCADE,
    content_title VARCHAR(250) NOT NULL,
    platform VARCHAR(50) NOT NULL,
    views INTEGER DEFAULT 0,
    likes INTEGER DEFAULT 0,
    comments INTEGER DEFAULT 0,
    shares INTEGER DEFAULT 0,
    watch_time_percentage NUMERIC(5,2) DEFAULT 0.0,
    retention_dropoff_point VARCHAR(50),
    ai_diagnosis TEXT,
    logged_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS mentors (
    id SERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    handle VARCHAR(100) NOT NULL,
    bio TEXT,
    niche VARCHAR(100) NOT NULL,
    primary_platform VARCHAR(100),
    rating NUMERIC(3,2) DEFAULT 4.9,
    review_count INTEGER DEFAULT 0,
    is_verified BOOLEAN DEFAULT TRUE,
    hourly_rate_usd NUMERIC(8,2) DEFAULT 50.00,
    specializations TEXT,
    avatar_url VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS mentorship_packages (
    id SERIAL PRIMARY KEY,
    mentor_id INTEGER REFERENCES mentors(id) ON DELETE CASCADE,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    session_count INTEGER DEFAULT 1,
    duration_weeks INTEGER DEFAULT 1,
    price_usd NUMERIC(8,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS appointments (
    id SERIAL PRIMARY KEY,
    user_id INTEGER REFERENCES users(id) ON DELETE CASCADE,
    mentor_id INTEGER REFERENCES mentors(id) ON DELETE CASCADE,
    mentor_name VARCHAR(150),
    package_title VARCHAR(200),
    scheduled_date DATE NOT NULL,
    time_slot VARCHAR(50) NOT NULL,
    status VARCHAR(50) DEFAULT 'Confirmed',
    meeting_link VARCHAR(255),
    notes TEXT,
    action_items TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(mentor_id, scheduled_date, time_slot)
);

CREATE TABLE IF NOT EXISTS community_posts (
    id SERIAL PRIMARY KEY,
    author_id INTEGER REFERENCES users(id) ON DELETE CASCADE,
    author_name VARCHAR(150) NOT NULL,
    author_handle VARCHAR(100) NOT NULL,
    channel_category VARCHAR(100) NOT NULL,
    title VARCHAR(250) NOT NULL,
    content TEXT NOT NULL,
    tags VARCHAR(250),
    upvotes INTEGER DEFAULT 0,
    comment_count INTEGER DEFAULT 0,
    is_flagged BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS community_comments (
    id SERIAL PRIMARY KEY,
    post_id INTEGER REFERENCES community_posts(id) ON DELETE CASCADE,
    author_id INTEGER REFERENCES users(id) ON DELETE CASCADE,
    author_name VARCHAR(150) NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Indexing for optimized querying
CREATE INDEX idx_creator_dna_user ON creator_dna(user_id);
CREATE INDEX idx_lessons_course ON lessons(course_id);
CREATE INDEX idx_chat_user ON chat_messages(user_id);
CREATE INDEX idx_plans_user ON content_plans(user_id);
CREATE INDEX idx_community_channel ON community_posts(channel_category);
CREATE INDEX idx_appointments_mentor_slot ON appointments(mentor_id, scheduled_date, time_slot);
