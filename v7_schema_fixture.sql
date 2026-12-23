-- CreatorRise SQLite Version 7 Schema Fixture
PRAGMA user_version = 7;

CREATE TABLE IF NOT EXISTS `users` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `email` TEXT NOT NULL,
    `full_name` TEXT,
    `role` TEXT,
    `auth_token` TEXT,
    `created_at` INTEGER NOT NULL
);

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
    `updated_at` INTEGER NOT NULL
);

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

CREATE TABLE IF NOT EXISTS `courses` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `course_number` INTEGER NOT NULL,
    `title` TEXT NOT NULL,
    `short_description` TEXT,
    `full_description` TEXT,
    `category` TEXT,
    `total_lessons` INTEGER NOT NULL,
    `duration_hours` REAL NOT NULL,
    `level` TEXT,
    `badge_label` TEXT
);

CREATE TABLE IF NOT EXISTS `lessons` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `course_id` INTEGER NOT NULL,
    `module_title` TEXT,
    `lesson_order` INTEGER NOT NULL,
    `title` TEXT NOT NULL,
    `duration_minutes` INTEGER NOT NULL,
    `overview` TEXT,
    `step_by_step` TEXT,
    `practical_example` TEXT,
    `common_mistakes` TEXT,
    `tutorial_url` TEXT,
    `practical_assignment` TEXT,
    `quiz_question` TEXT,
    `quiz_options` TEXT,
    `correct_option_index` INTEGER NOT NULL,
    `quiz_explanation` TEXT
);

CREATE TABLE IF NOT EXISTS `lesson_progress` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `user_id` INTEGER NOT NULL,
    `lesson_id` INTEGER NOT NULL,
    `course_id` INTEGER NOT NULL,
    `is_completed` INTEGER NOT NULL,
    `quiz_score` INTEGER NOT NULL,
    `completed_at` INTEGER NOT NULL
);

CREATE UNIQUE INDEX IF NOT EXISTS `index_lesson_progress_user_id_lesson_id` ON `lesson_progress` (`user_id`, `lesson_id`);

CREATE TABLE IF NOT EXISTS `chat_messages` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `user_id` INTEGER NOT NULL,
    `sender` TEXT NOT NULL,
    `text` TEXT NOT NULL,
    `timestamp` INTEGER NOT NULL,
    `context_tag` TEXT,
    `recommended_course_id` INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS `content_plans` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `user_id` INTEGER NOT NULL,
    `title` TEXT NOT NULL,
    `format` TEXT,
    `niche` TEXT,
    `hook` TEXT,
    `outline` TEXT,
    `call_to_action` TEXT,
    `thumbnail_concept` TEXT,
    `status` TEXT,
    `scheduled_date` INTEGER NOT NULL,
    `checklist_completed_count` INTEGER NOT NULL,
    `created_at` INTEGER NOT NULL
);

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
    `source_and_date` TEXT
);

CREATE TABLE IF NOT EXISTS `performance_records` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `user_id` INTEGER NOT NULL,
    `video_title` TEXT NOT NULL,
    `views` INTEGER NOT NULL,
    `watch_time_hours` REAL NOT NULL,
    `retention_percent` REAL NOT NULL,
    `ctr_percent` REAL NOT NULL,
    `published_date` INTEGER NOT NULL,
    `notes` TEXT,
    `created_at` INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS `mentors` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `name` TEXT NOT NULL,
    `handle` TEXT,
    `bio` TEXT,
    `niche` TEXT,
    `primary_platform` TEXT,
    `rating` REAL NOT NULL,
    `review_count` INTEGER NOT NULL,
    `is_verified` INTEGER NOT NULL,
    `hourly_rate_usd` REAL NOT NULL,
    `specializations` TEXT,
    `avatar_icon` TEXT
);

CREATE TABLE IF NOT EXISTS `mentorship_packages` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `mentor_id` INTEGER NOT NULL,
    `title` TEXT NOT NULL,
    `description` TEXT,
    `session_count` INTEGER NOT NULL,
    `duration_weeks` INTEGER NOT NULL,
    `price_usd` REAL NOT NULL
);

CREATE TABLE IF NOT EXISTS `appointments` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `user_id` INTEGER NOT NULL,
    `mentor_id` INTEGER NOT NULL,
    `mentor_name` TEXT,
    `package_title` TEXT,
    `date_scheduled` INTEGER NOT NULL,
    `time_slot` TEXT,
    `status` TEXT,
    `meeting_link` TEXT,
    `session_notes` TEXT,
    `action_items` TEXT,
    `created_at` INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS `community_posts` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `authorId` INTEGER NOT NULL,
    `authorName` TEXT,
    `authorHandle` TEXT,
    `channelCategory` TEXT,
    `title` TEXT,
    `content` TEXT,
    `tags` TEXT,
    `upvotes` INTEGER NOT NULL,
    `commentCount` INTEGER NOT NULL,
    `createdAt` INTEGER NOT NULL,
    `isFlagged` INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS `community_comments` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `postId` INTEGER NOT NULL,
    `authorId` INTEGER NOT NULL,
    `authorName` TEXT,
    `content` TEXT,
    `createdAt` INTEGER NOT NULL
);
