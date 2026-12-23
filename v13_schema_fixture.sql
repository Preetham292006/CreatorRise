-- CreatorRise SQLite Version 13 Schema Fixture (Milestone 1.6 AI-Powered Trend Intelligence)
PRAGMA user_version = 13;

-- 1. Users table
CREATE TABLE IF NOT EXISTS `users` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `email` TEXT NOT NULL,
    `full_name` TEXT,
    `role` TEXT,
    `auth_token` TEXT,
    `created_at` INTEGER NOT NULL
);

-- 2. Creator DNA table (30 columns in v8)
CREATE TABLE IF NOT EXISTS `creator_dna` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `user_id` INTEGER NOT NULL,
    `experience_level` TEXT,
    `camera_comfort` TEXT,
    `selected_platforms` TEXT,
    `selected_domains` TEXT,
    `daily_hours` REAL NOT NULL,
    `monthly_budget` REAL NOT NULL,
    `current_equipment` TEXT,
    `primary_goal` TEXT,
    `content_language` TEXT,
    `progress_score` INTEGER NOT NULL,
    `updated_at` INTEGER NOT NULL,
    `has_created_content` INTEGER NOT NULL DEFAULT 0,
    `experience_duration` TEXT DEFAULT '',
    `current_challenges` TEXT DEFAULT '',
    `confidence_level` TEXT DEFAULT 'MEDIUM',
    `primary_domain` TEXT DEFAULT '',
    `secondary_domains` TEXT DEFAULT '',
    `platform_handles` TEXT DEFAULT '',
    `camera_type` TEXT DEFAULT '',
    `mic_type` TEXT DEFAULT '',
    `lighting_type` TEXT DEFAULT '',
    `editing_device` TEXT DEFAULT '',
    `equipment_budget_inr` INTEGER NOT NULL DEFAULT 0,
    `content_formats` TEXT DEFAULT '',
    `publishing_frequency` TEXT DEFAULT '',
    `short_term_ambition` TEXT DEFAULT '',
    `long_term_ambition` TEXT DEFAULT '',
    `is_synced` INTEGER NOT NULL DEFAULT 0
);

-- 3. Onboarding Draft table (28 columns in v8)
CREATE TABLE IF NOT EXISTS `onboarding_draft` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `user_id` INTEGER NOT NULL,
    `current_step` INTEGER NOT NULL,
    `has_created_content` INTEGER NOT NULL DEFAULT 0,
    `experience_duration` TEXT,
    `primary_goal` TEXT,
    `selected_platforms` TEXT,
    `platform_handles` TEXT,
    `content_formats` TEXT,
    `publishing_frequency` TEXT,
    `primary_domain` TEXT,
    `secondary_domains` TEXT,
    `target_audience` TEXT,
    `camera_comfort` TEXT,
    `camera_type` TEXT,
    `mic_type` TEXT,
    `lighting_type` TEXT,
    `editing_device` TEXT,
    `daily_hours` REAL NOT NULL,
    `content_language` TEXT,
    `equipment_budget_inr` INTEGER NOT NULL DEFAULT 0,
    `monthly_budget` REAL NOT NULL,
    `short_term_ambition` TEXT,
    `long_term_ambition` TEXT,
    `current_challenges` TEXT,
    `confidence_level` TEXT,
    `progress_score` INTEGER NOT NULL,
    `updated_at` INTEGER NOT NULL
);

CREATE UNIQUE INDEX IF NOT EXISTS `index_onboarding_draft_user_id` ON `onboarding_draft` (`user_id`);

-- 4. Domains table
CREATE TABLE IF NOT EXISTS `domains` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `name` TEXT NOT NULL,
    `description` TEXT,
    `target_audience` TEXT,
    `beginner_opportunities` TEXT,
    `content_ideas` TEXT,
    `recommended_equipment` TEXT,
    `growth_strategy` TEXT,
    `monetization_options` TEXT,
    `icon_name` TEXT
);

-- 5. Courses table
CREATE TABLE IF NOT EXISTS `courses` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `course_number` INTEGER NOT NULL,
    `title` TEXT NOT NULL,
    `description` TEXT,
    `category` TEXT,
    `level` TEXT,
    `duration_minutes` INTEGER NOT NULL,
    `total_lessons` INTEGER NOT NULL,
    `icon_name` TEXT,
    `sort_order` INTEGER NOT NULL
);

-- 6. Lessons table (v9)
CREATE TABLE IF NOT EXISTS `lessons` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `course_id` INTEGER NOT NULL,
    `lesson_number` INTEGER NOT NULL,
    `title` TEXT NOT NULL,
    `duration_minutes` INTEGER NOT NULL,
    `description` TEXT,
    `content_body` TEXT,
    `key_takeaways` TEXT,
    `action_items` TEXT,
    `quiz_data` TEXT,
    `resource_urls` TEXT,
    `sort_order` INTEGER NOT NULL
);

-- 7. Lesson Progress table
CREATE TABLE IF NOT EXISTS `lesson_progress` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `user_id` INTEGER NOT NULL,
    `lesson_id` INTEGER NOT NULL,
    `course_id` INTEGER NOT NULL,
    `is_completed` INTEGER NOT NULL,
    `completed_at` INTEGER,
    `last_accessed_at` INTEGER NOT NULL
);

CREATE UNIQUE INDEX IF NOT EXISTS `index_lesson_progress_user_id_lesson_id` ON `lesson_progress` (`user_id`, `lesson_id`);

-- 8. Creator DNA Question Answers table
CREATE TABLE IF NOT EXISTS `dna_question_answers` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `user_id` INTEGER NOT NULL,
    `question_id` TEXT NOT NULL,
    `section_name` TEXT NOT NULL,
    `selected_answers` TEXT,
    `free_form_text` TEXT,
    `answered_at` INTEGER NOT NULL
);

-- 9. Content Plans table (v10)
CREATE TABLE IF NOT EXISTS `content_plans` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `user_id` INTEGER NOT NULL,
    `title` TEXT NOT NULL,
    `niche` TEXT,
    `platform` TEXT,
    `format` TEXT,
    `scheduled_date` INTEGER NOT NULL,
    `status` TEXT NOT NULL,
    `notes` TEXT,
    `created_at` INTEGER NOT NULL,
    `updated_at` INTEGER NOT NULL,
    `total_checklist_items` INTEGER NOT NULL DEFAULT 5,
    `completed_checklist_items` INTEGER NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS `index_content_plans_user_id` ON `content_plans` (`user_id`);
CREATE INDEX IF NOT EXISTS `index_content_plans_scheduled_date` ON `content_plans` (`scheduled_date`);

-- 10. Trends table (v12: 20 columns + indices on niche, platform, freshness_status, region)
CREATE TABLE IF NOT EXISTS `trends` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `topic` TEXT NOT NULL,
    `platform` TEXT,
    `niche` TEXT,
    `why_trending` TEXT,
    `example_hook` TEXT,
    `suggested_title` TEXT,
    `recommended_format` TEXT,
    `freshness_indicator` TEXT,
    `source_and_date` TEXT,
    `description` TEXT DEFAULT '',
    `category` TEXT DEFAULT '',
    `region` TEXT DEFAULT 'GLOBAL',
    `source_name` TEXT DEFAULT '',
    `source_url` TEXT DEFAULT '',
    `first_observed_timestamp` INTEGER NOT NULL DEFAULT 0,
    `last_updated_timestamp` INTEGER NOT NULL DEFAULT 0,
    `freshness_status` TEXT DEFAULT 'ACTIVE',
    `evidence_summary` TEXT DEFAULT '',
    `data_origin` TEXT DEFAULT 'PUBLIC_DATA',
    `verification_status` TEXT DEFAULT 'VERIFIED'
);

CREATE INDEX IF NOT EXISTS `index_trends_niche` ON `trends` (`niche`);
CREATE INDEX IF NOT EXISTS `index_trends_platform` ON `trends` (`platform`);
CREATE INDEX IF NOT EXISTS `index_trends_freshness_status` ON `trends` (`freshness_status`);
CREATE INDEX IF NOT EXISTS `index_trends_region` ON `trends` (`region`);

-- 11. Performance Records table
CREATE TABLE IF NOT EXISTS `performance_records` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `user_id` INTEGER NOT NULL,
    `views` INTEGER NOT NULL,
    `watch_time_hours` REAL NOT NULL,
    `engagement_rate` REAL NOT NULL,
    `follower_count` INTEGER NOT NULL,
    `recorded_at` INTEGER NOT NULL
);

-- 12. Mentors table
CREATE TABLE IF NOT EXISTS `mentors` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `name` TEXT NOT NULL,
    `domain` TEXT NOT NULL,
    `bio` TEXT,
    `followers_count` INTEGER NOT NULL,
    `hourly_rate` REAL NOT NULL,
    `avatar_url` TEXT,
    `rating` REAL NOT NULL
);

-- 13. Mentorship Packages table
CREATE TABLE IF NOT EXISTS `mentorship_packages` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `mentor_id` INTEGER NOT NULL,
    `title` TEXT NOT NULL,
    `description` TEXT,
    `price` REAL NOT NULL,
    `duration_weeks` INTEGER NOT NULL,
    `features` TEXT
);

-- 14. Appointments table
CREATE TABLE IF NOT EXISTS `appointments` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `user_id` INTEGER NOT NULL,
    `mentor_id` INTEGER NOT NULL,
    `scheduled_time` INTEGER NOT NULL,
    `status` TEXT NOT NULL,
    `notes` TEXT,
    `package_id` INTEGER NOT NULL
);

-- 15. Community Posts table
CREATE TABLE IF NOT EXISTS `community_posts` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `authorId` INTEGER NOT NULL,
    `authorName` TEXT,
    `content` TEXT,
    `likesCount` INTEGER NOT NULL,
    `commentsCount` INTEGER NOT NULL,
    `createdAt` INTEGER NOT NULL
);

-- 16. Community Comments table
CREATE TABLE IF NOT EXISTS `community_comments` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `postId` INTEGER NOT NULL,
    `authorId` INTEGER NOT NULL,
    `authorName` TEXT,
    `content` TEXT,
    `createdAt` INTEGER NOT NULL
);

-- 17. Certificates table (v9)
CREATE TABLE IF NOT EXISTS certificates (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    user_id INTEGER NOT NULL,
    course_id INTEGER NOT NULL,
    certificate_id TEXT NOT NULL,
    learner_name TEXT NOT NULL,
    course_title TEXT NOT NULL,
    issued_at INTEGER NOT NULL,
    is_verified INTEGER NOT NULL DEFAULT 0
);
CREATE UNIQUE INDEX IF NOT EXISTS index_certificates_user_id_course_id ON certificates (user_id, course_id);

-- 18. Quiz Attempts table (v9)
CREATE TABLE IF NOT EXISTS quiz_attempts (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    user_id INTEGER NOT NULL,
    lesson_id INTEGER NOT NULL,
    selected_option_index INTEGER NOT NULL,
    is_correct INTEGER NOT NULL,
    score INTEGER NOT NULL,
    attempted_at INTEGER NOT NULL
);

-- 19. Studio Generations table (v10)
CREATE TABLE IF NOT EXISTS studio_generations (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    user_id INTEGER NOT NULL,
    generation_type TEXT NOT NULL,
    prompt_topic TEXT NOT NULL,
    platform TEXT,
    format TEXT,
    niche TEXT,
    input_payload TEXT,
    output_content TEXT NOT NULL,
    status TEXT NOT NULL,
    created_at INTEGER NOT NULL,
    updated_at INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS index_studio_generations_user_id ON studio_generations (user_id);
CREATE INDEX IF NOT EXISTS index_studio_generations_user_id_generation_type ON studio_generations (user_id, generation_type);

-- 20. Coach Conversations table (v11)
CREATE TABLE IF NOT EXISTS coach_conversations (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    user_id INTEGER NOT NULL,
    title TEXT NOT NULL,
    summary TEXT,
    created_at INTEGER NOT NULL,
    updated_at INTEGER NOT NULL
);
CREATE INDEX IF NOT EXISTS index_coach_conversations_user_id ON coach_conversations (user_id);
CREATE INDEX IF NOT EXISTS index_coach_conversations_user_id_updated_at ON coach_conversations (user_id, updated_at);

-- 21. Coach Action Plans table (v11)
CREATE TABLE IF NOT EXISTS coach_action_plans (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    user_id INTEGER NOT NULL,
    title TEXT NOT NULL,
    description TEXT DEFAULT '',
    estimated_time_minutes INTEGER NOT NULL DEFAULT 15,
    priority TEXT NOT NULL DEFAULT 'MEDIUM',
    expected_outcome TEXT DEFAULT '',
    is_completed INTEGER NOT NULL DEFAULT 0,
    scheduled_date INTEGER NOT NULL DEFAULT 0,
    completed_at INTEGER NOT NULL DEFAULT 0,
    created_at INTEGER NOT NULL DEFAULT 0
);
CREATE INDEX IF NOT EXISTS index_coach_action_plans_user_id ON coach_action_plans (user_id);
CREATE INDEX IF NOT EXISTS index_coach_action_plans_user_id_scheduled_date ON coach_action_plans (user_id, scheduled_date);
CREATE INDEX IF NOT EXISTS index_coach_action_plans_user_id_is_completed ON coach_action_plans (user_id, is_completed);

-- 22. Saved Trends table (v12)
CREATE TABLE IF NOT EXISTS `saved_trends` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `user_id` INTEGER NOT NULL,
    `trend_id` INTEGER NOT NULL,
    `saved_at` INTEGER NOT NULL,
    FOREIGN KEY(`trend_id`) REFERENCES `trends`(`id`) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS `index_saved_trends_user_id` ON `saved_trends` (`user_id`);
CREATE INDEX IF NOT EXISTS `index_saved_trends_trend_id` ON `saved_trends` (`trend_id`);
CREATE UNIQUE INDEX IF NOT EXISTS `index_saved_trends_user_id_trend_id` ON `saved_trends` (`user_id`, `trend_id`);

-- 23. Local Credentials table (v13 - Offline Authentication & Demonstrations)
CREATE TABLE IF NOT EXISTS local_credentials (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    user_id INTEGER NOT NULL,
    email TEXT NOT NULL,
    password_hash TEXT NOT NULL,
    password_salt TEXT NOT NULL,
    iterations INTEGER NOT NULL DEFAULT 12000,
    account_origin TEXT DEFAULT 'LOCAL_DEMO',
    created_at INTEGER NOT NULL DEFAULT 0,
    updated_at INTEGER NOT NULL DEFAULT 0
);
CREATE UNIQUE INDEX IF NOT EXISTS index_local_credentials_email ON local_credentials (email);
CREATE INDEX IF NOT EXISTS index_local_credentials_user_id ON local_credentials (user_id);
