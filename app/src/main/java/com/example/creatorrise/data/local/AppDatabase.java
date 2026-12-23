package com.example.creatorrise.data.local;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.creatorrise.data.local.dao.AppointmentDao;
import com.example.creatorrise.data.local.dao.ChatMessageDao;
import com.example.creatorrise.data.local.dao.CoachActionPlanDao;
import com.example.creatorrise.data.local.dao.CoachConversationDao;
import com.example.creatorrise.data.local.dao.CommunityDao;
import com.example.creatorrise.data.local.dao.ContentPlanDao;
import com.example.creatorrise.data.local.dao.CourseDao;
import com.example.creatorrise.data.local.dao.CreatorDnaDao;
import com.example.creatorrise.data.local.dao.DomainDao;
import com.example.creatorrise.data.local.dao.LessonDao;
import com.example.creatorrise.data.local.dao.CertificateDao;
import com.example.creatorrise.data.local.dao.LessonProgressDao;
import com.example.creatorrise.data.local.dao.LocalCredentialDao;
import com.example.creatorrise.data.local.dao.MentorDao;
import com.example.creatorrise.data.local.dao.OnboardingDraftDao;
import com.example.creatorrise.data.local.dao.PerformanceRecordDao;
import com.example.creatorrise.data.local.dao.QuizAttemptDao;
import com.example.creatorrise.data.local.dao.SavedTrendDao;
import com.example.creatorrise.data.local.dao.StudioGenerationDao;
import com.example.creatorrise.data.local.dao.TrendDao;
import com.example.creatorrise.data.local.dao.UserDao;
import com.example.creatorrise.data.local.entity.AppointmentEntity;
import com.example.creatorrise.data.local.entity.CertificateEntity;
import com.example.creatorrise.data.local.entity.ChatMessageEntity;
import com.example.creatorrise.data.local.entity.CoachActionPlanEntity;
import com.example.creatorrise.data.local.entity.CoachConversationEntity;
import com.example.creatorrise.data.local.entity.CommunityCommentEntity;
import com.example.creatorrise.data.local.entity.CommunityPostEntity;
import com.example.creatorrise.data.local.entity.ContentPlanEntity;
import com.example.creatorrise.data.local.entity.CourseEntity;
import com.example.creatorrise.data.local.entity.CreatorDnaEntity;
import com.example.creatorrise.data.local.entity.DomainEntity;
import com.example.creatorrise.data.local.entity.LessonEntity;
import com.example.creatorrise.data.local.entity.LessonProgressEntity;
import com.example.creatorrise.data.local.entity.LocalCredentialEntity;
import com.example.creatorrise.data.local.entity.MentorEntity;
import com.example.creatorrise.data.local.entity.MentorshipPackageEntity;
import com.example.creatorrise.data.local.entity.OnboardingDraftEntity;
import com.example.creatorrise.data.local.entity.PerformanceRecordEntity;
import com.example.creatorrise.data.local.entity.QuizAttemptEntity;
import com.example.creatorrise.data.local.entity.SavedTrendEntity;
import com.example.creatorrise.data.local.entity.StudioGenerationEntity;
import com.example.creatorrise.data.local.entity.TrendEntity;
import com.example.creatorrise.data.local.entity.UserEntity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {
        UserEntity.class,
        CreatorDnaEntity.class,
        DomainEntity.class,
        CourseEntity.class,
        LessonEntity.class,
        LessonProgressEntity.class,
        ChatMessageEntity.class,
        ContentPlanEntity.class,
        TrendEntity.class,
        PerformanceRecordEntity.class,
        MentorEntity.class,
        MentorshipPackageEntity.class,
        AppointmentEntity.class,
        CommunityPostEntity.class,
        CommunityCommentEntity.class,
        OnboardingDraftEntity.class,
        CertificateEntity.class,
        QuizAttemptEntity.class,
        StudioGenerationEntity.class,
        CoachConversationEntity.class,
        CoachActionPlanEntity.class,
        SavedTrendEntity.class,
        LocalCredentialEntity.class
}, version = 13, exportSchema = true)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public abstract UserDao userDao();
    public abstract CreatorDnaDao creatorDnaDao();
    public abstract DomainDao domainDao();
    public abstract CourseDao courseDao();
    public abstract LessonDao lessonDao();
    public abstract LessonProgressDao lessonProgressDao();
    public abstract ChatMessageDao chatMessageDao();
    public abstract ContentPlanDao contentPlanDao();
    public abstract TrendDao trendDao();
    public abstract SavedTrendDao savedTrendDao();
    public abstract PerformanceRecordDao performanceRecordDao();
    public abstract MentorDao mentorDao();
    public abstract AppointmentDao appointmentDao();
    public abstract CommunityDao communityDao();
    public abstract OnboardingDraftDao onboardingDraftDao();
    public abstract CertificateDao certificateDao();
    public abstract QuizAttemptDao quizAttemptDao();
    public abstract StudioGenerationDao studioGenerationDao();
    public abstract CoachConversationDao coachConversationDao();
    public abstract CoachActionPlanDao coachActionPlanDao();
    public abstract LocalCredentialDao localCredentialDao();

    // Incremental step-by-step migrations across database versions
    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS `domains` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `description` TEXT, `target_audience` TEXT, `beginner_opportunities` TEXT, `content_ideas` TEXT, `recommended_equipment` TEXT, `growth_strategy` TEXT, `monetization_options` TEXT, `icon_name` TEXT)");
        }
    };

    public static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS `courses` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `course_number` INTEGER NOT NULL, `title` TEXT NOT NULL, `short_description` TEXT, `full_description` TEXT, `category` TEXT, `total_lessons` INTEGER NOT NULL, `duration_hours` REAL NOT NULL, `level` TEXT, `badge_label` TEXT)");
            database.execSQL("CREATE TABLE IF NOT EXISTS `lessons` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `course_id` INTEGER NOT NULL, `module_title` TEXT, `lesson_order` INTEGER NOT NULL, `title` TEXT NOT NULL, `duration_minutes` INTEGER NOT NULL, `overview` TEXT, `step_by_step` TEXT, `practical_example` TEXT, `common_mistakes` TEXT, `tutorial_url` TEXT, `practical_assignment` TEXT, `quiz_question` TEXT, `quiz_options` TEXT, `correct_option_index` INTEGER NOT NULL, `quiz_explanation` TEXT)");
            database.execSQL("CREATE TABLE IF NOT EXISTS `lesson_progress` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `user_id` INTEGER NOT NULL, `lesson_id` INTEGER NOT NULL, `course_id` INTEGER NOT NULL, `is_completed` INTEGER NOT NULL, `quiz_score` INTEGER NOT NULL, `completed_at` INTEGER NOT NULL)");
            database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_lesson_progress_user_id_lesson_id` ON `lesson_progress` (`user_id`, `lesson_id`)");
        }
    };

    public static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS `chat_messages` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `user_id` INTEGER NOT NULL, `sender` TEXT NOT NULL, `text` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `context_tag` TEXT, `recommended_course_id` INTEGER NOT NULL)");
            database.execSQL("CREATE TABLE IF NOT EXISTS `content_plans` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `user_id` INTEGER NOT NULL, `title` TEXT NOT NULL, `format` TEXT, `niche` TEXT, `hook` TEXT, `outline` TEXT, `call_to_action` TEXT, `thumbnail_concept` TEXT, `status` TEXT, `scheduled_date` INTEGER NOT NULL, `checklist_completed_count` INTEGER NOT NULL, `created_at` INTEGER NOT NULL)");
        }
    };

    public static final Migration MIGRATION_4_5 = new Migration(4, 5) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS `trends` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `topic` TEXT NOT NULL, `platform` TEXT, `niche` TEXT, `why_trending` TEXT, `example_hook` TEXT, `suggested_title` TEXT, `recommended_format` TEXT, `freshness_indicator` TEXT, `source_and_date` TEXT)");
            database.execSQL("CREATE TABLE IF NOT EXISTS `performance_records` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `user_id` INTEGER NOT NULL, `video_title` TEXT NOT NULL, `views` INTEGER NOT NULL, `watch_time_hours` REAL NOT NULL, `retention_percent` REAL NOT NULL, `ctr_percent` REAL NOT NULL, `published_date` INTEGER NOT NULL, `notes` TEXT, `created_at` INTEGER NOT NULL)");
        }
    };

    public static final Migration MIGRATION_5_6 = new Migration(5, 6) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS `mentors` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `handle` TEXT, `bio` TEXT, `niche` TEXT, `primary_platform` TEXT, `rating` REAL NOT NULL, `review_count` INTEGER NOT NULL, `is_verified` INTEGER NOT NULL, `hourly_rate_usd` REAL NOT NULL, `specializations` TEXT, `avatar_icon` TEXT)");
            database.execSQL("CREATE TABLE IF NOT EXISTS `mentorship_packages` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `mentor_id` INTEGER NOT NULL, `title` TEXT NOT NULL, `description` TEXT, `session_count` INTEGER NOT NULL, `duration_weeks` INTEGER NOT NULL, `price_usd` REAL NOT NULL)");
            database.execSQL("CREATE TABLE IF NOT EXISTS `appointments` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `user_id` INTEGER NOT NULL, `mentor_id` INTEGER NOT NULL, `mentor_name` TEXT, `package_title` TEXT, `date_scheduled` INTEGER NOT NULL, `time_slot` TEXT, `status` TEXT, `meeting_link` TEXT, `session_notes` TEXT, `action_items` TEXT, `created_at` INTEGER NOT NULL)");
        }
    };

    public static final Migration MIGRATION_6_7 = new Migration(6, 7) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS `community_posts` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `authorId` INTEGER NOT NULL, `authorName` TEXT, `authorHandle` TEXT, `channelCategory` TEXT, `title` TEXT, `content` TEXT, `tags` TEXT, `upvotes` INTEGER NOT NULL, `commentCount` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `isFlagged` INTEGER NOT NULL)");
            database.execSQL("CREATE TABLE IF NOT EXISTS `community_comments` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `postId` INTEGER NOT NULL, `authorId` INTEGER NOT NULL, `authorName` TEXT, `content` TEXT, `createdAt` INTEGER NOT NULL)");
        }
    };

    public static final Migration MIGRATION_7_8 = new Migration(7, 8) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS `onboarding_draft` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`user_id` INTEGER NOT NULL, " +
                    "`current_step` INTEGER NOT NULL, " +
                    "`experience_level` TEXT, " +
                    "`has_created_content` INTEGER NOT NULL, " +
                    "`experience_duration` TEXT, " +
                    "`current_challenges` TEXT, " +
                    "`confidence_level` TEXT, " +
                    "`primary_domain` TEXT, " +
                    "`secondary_domains` TEXT, " +
                    "`selected_platforms` TEXT, " +
                    "`platform_handles` TEXT, " +
                    "`camera_type` TEXT, " +
                    "`mic_type` TEXT, " +
                    "`lighting_type` TEXT, " +
                    "`editing_device` TEXT, " +
                    "`current_equipment` TEXT, " +
                    "`equipment_budget_inr` INTEGER NOT NULL DEFAULT 0, " +
                    "`primary_goal` TEXT, " +
                    "`content_languages` TEXT, " +
                    "`daily_hours` REAL NOT NULL DEFAULT 1.0, " +
                    "`content_formats` TEXT, " +
                    "`camera_comfort` TEXT, " +
                    "`publishing_frequency` TEXT, " +
                    "`short_term_ambition` TEXT, " +
                    "`long_term_ambition` TEXT, " +
                    "`is_completed` INTEGER NOT NULL DEFAULT 0, " +
                    "`updated_at` INTEGER NOT NULL DEFAULT 0)");

            // Safe deduplication: keep the latest updated draft per user before applying unique index
            database.execSQL("DELETE FROM `onboarding_draft` WHERE `id` NOT IN (SELECT MAX(`id`) FROM `onboarding_draft` GROUP BY `user_id`)");
            database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_onboarding_draft_user_id` ON `onboarding_draft` (`user_id`)");

            database.execSQL("ALTER TABLE `creator_dna` ADD COLUMN `has_created_content` INTEGER NOT NULL DEFAULT 0");
            database.execSQL("ALTER TABLE `creator_dna` ADD COLUMN `experience_duration` TEXT DEFAULT ''");
            database.execSQL("ALTER TABLE `creator_dna` ADD COLUMN `current_challenges` TEXT DEFAULT ''");
            database.execSQL("ALTER TABLE `creator_dna` ADD COLUMN `confidence_level` TEXT DEFAULT 'MEDIUM'");
            database.execSQL("ALTER TABLE `creator_dna` ADD COLUMN `primary_domain` TEXT DEFAULT ''");
            database.execSQL("ALTER TABLE `creator_dna` ADD COLUMN `secondary_domains` TEXT DEFAULT ''");
            database.execSQL("ALTER TABLE `creator_dna` ADD COLUMN `platform_handles` TEXT DEFAULT ''");
            database.execSQL("ALTER TABLE `creator_dna` ADD COLUMN `camera_type` TEXT DEFAULT ''");
            database.execSQL("ALTER TABLE `creator_dna` ADD COLUMN `mic_type` TEXT DEFAULT ''");
            database.execSQL("ALTER TABLE `creator_dna` ADD COLUMN `lighting_type` TEXT DEFAULT ''");
            database.execSQL("ALTER TABLE `creator_dna` ADD COLUMN `editing_device` TEXT DEFAULT ''");
            database.execSQL("ALTER TABLE `creator_dna` ADD COLUMN `equipment_budget_inr` INTEGER NOT NULL DEFAULT 0");
            database.execSQL("ALTER TABLE `creator_dna` ADD COLUMN `content_formats` TEXT DEFAULT ''");
            database.execSQL("ALTER TABLE `creator_dna` ADD COLUMN `publishing_frequency` TEXT DEFAULT ''");
            database.execSQL("ALTER TABLE `creator_dna` ADD COLUMN `short_term_ambition` TEXT DEFAULT ''");
            database.execSQL("ALTER TABLE `creator_dna` ADD COLUMN `long_term_ambition` TEXT DEFAULT ''");
            database.execSQL("ALTER TABLE `creator_dna` ADD COLUMN `is_synced` INTEGER NOT NULL DEFAULT 0");
        }
    };

    public static final Migration MIGRATION_1_8 = new Migration(1, 8) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            MIGRATION_1_2.migrate(database);
            MIGRATION_2_3.migrate(database);
            MIGRATION_3_4.migrate(database);
            MIGRATION_4_5.migrate(database);
            MIGRATION_5_6.migrate(database);
            MIGRATION_6_7.migrate(database);
            MIGRATION_7_8.migrate(database);
        }
    };

    public static final Migration MIGRATION_8_9 = new Migration(8, 9) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS `certificates` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`user_id` INTEGER NOT NULL, " +
                    "`course_id` INTEGER NOT NULL, " +
                    "`certificate_id` TEXT NOT NULL, " +
                    "`learner_name` TEXT NOT NULL, " +
                    "`course_title` TEXT NOT NULL, " +
                    "`issued_at` INTEGER NOT NULL, " +
                    "`is_verified` INTEGER NOT NULL DEFAULT 0)");
            database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_certificates_user_id_course_id` ON `certificates` (`user_id`, `course_id`)");

            database.execSQL("CREATE TABLE IF NOT EXISTS `quiz_attempts` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`user_id` INTEGER NOT NULL, " +
                    "`lesson_id` INTEGER NOT NULL, " +
                    "`selected_option_index` INTEGER NOT NULL, " +
                    "`is_correct` INTEGER NOT NULL, " +
                    "`score` INTEGER NOT NULL, " +
                    "`attempted_at` INTEGER NOT NULL)");

            database.execSQL("ALTER TABLE `lesson_progress` ADD COLUMN `is_bookmarked` INTEGER NOT NULL DEFAULT 0");
            database.execSQL("ALTER TABLE `lesson_progress` ADD COLUMN `last_accessed_at` INTEGER NOT NULL DEFAULT 0");
        }
    };

    public static final Migration MIGRATION_1_9 = new Migration(1, 9) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            MIGRATION_1_8.migrate(database);
            MIGRATION_8_9.migrate(database);
        }
    };

    public static final Migration MIGRATION_9_10 = new Migration(9, 10) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE `content_plans` ADD COLUMN `platform` TEXT DEFAULT 'YouTube'");
            database.execSQL("ALTER TABLE `content_plans` ADD COLUMN `notes` TEXT DEFAULT ''");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_content_plans_user_id` ON `content_plans` (`user_id`)");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_content_plans_scheduled_date` ON `content_plans` (`scheduled_date`)");

            database.execSQL("CREATE TABLE IF NOT EXISTS `studio_generations` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`user_id` INTEGER NOT NULL, " +
                    "`generation_type` TEXT NOT NULL, " +
                    "`prompt_topic` TEXT NOT NULL, " +
                    "`platform` TEXT, " +
                    "`format` TEXT, " +
                    "`niche` TEXT, " +
                    "`input_payload` TEXT, " +
                    "`output_content` TEXT NOT NULL, " +
                    "`status` TEXT NOT NULL, " +
                    "`created_at` INTEGER NOT NULL, " +
                    "`updated_at` INTEGER NOT NULL)");

            database.execSQL("CREATE INDEX IF NOT EXISTS `index_studio_generations_user_id` ON `studio_generations` (`user_id`)");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_studio_generations_user_id_generation_type` ON `studio_generations` (`user_id`, `generation_type`)");
        }
    };

    public static final Migration MIGRATION_1_10 = new Migration(1, 10) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            MIGRATION_1_9.migrate(database);
            MIGRATION_9_10.migrate(database);
        }
    };

    public static final Migration MIGRATION_10_11 = new Migration(10, 11) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS `coach_conversations` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`user_id` INTEGER NOT NULL, " +
                    "`title` TEXT NOT NULL, " +
                    "`summary` TEXT, " +
                    "`created_at` INTEGER NOT NULL, " +
                    "`updated_at` INTEGER NOT NULL)");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_coach_conversations_user_id` ON `coach_conversations` (`user_id`)");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_coach_conversations_user_id_updated_at` ON `coach_conversations` (`user_id`, `updated_at`)");

            database.execSQL("CREATE TABLE IF NOT EXISTS `coach_action_plans` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`user_id` INTEGER NOT NULL, " +
                    "`title` TEXT NOT NULL, " +
                    "`description` TEXT DEFAULT '', " +
                    "`estimated_time_minutes` INTEGER NOT NULL DEFAULT 15, " +
                    "`priority` TEXT NOT NULL DEFAULT 'MEDIUM', " +
                    "`expected_outcome` TEXT DEFAULT '', " +
                    "`is_completed` INTEGER NOT NULL DEFAULT 0, " +
                    "`scheduled_date` INTEGER NOT NULL DEFAULT 0, " +
                    "`completed_at` INTEGER NOT NULL DEFAULT 0, " +
                    "`created_at` INTEGER NOT NULL DEFAULT 0)");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_coach_action_plans_user_id` ON `coach_action_plans` (`user_id`)");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_coach_action_plans_user_id_scheduled_date` ON `coach_action_plans` (`user_id`, `scheduled_date`)");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_coach_action_plans_user_id_is_completed` ON `coach_action_plans` (`user_id`, `is_completed`)");

            database.execSQL("ALTER TABLE `chat_messages` ADD COLUMN `conversation_id` INTEGER NOT NULL DEFAULT 0");
            database.execSQL("ALTER TABLE `chat_messages` ADD COLUMN `action_type` TEXT DEFAULT 'NONE'");
            database.execSQL("ALTER TABLE `chat_messages` ADD COLUMN `action_payload` TEXT DEFAULT ''");
            database.execSQL("ALTER TABLE `chat_messages` ADD COLUMN `status` TEXT DEFAULT 'SENT'");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_chat_messages_user_id` ON `chat_messages` (`user_id`)");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_chat_messages_user_id_conversation_id` ON `chat_messages` (`user_id`, `conversation_id`)");
        }
    };

    public static final Migration MIGRATION_1_11 = new Migration(1, 11) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            MIGRATION_1_10.migrate(database);
            MIGRATION_10_11.migrate(database);
        }
    };

    public static final Migration MIGRATION_11_12 = new Migration(11, 12) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE `trends` ADD COLUMN `description` TEXT DEFAULT ''");
            database.execSQL("ALTER TABLE `trends` ADD COLUMN `category` TEXT DEFAULT ''");
            database.execSQL("ALTER TABLE `trends` ADD COLUMN `region` TEXT DEFAULT 'GLOBAL'");
            database.execSQL("ALTER TABLE `trends` ADD COLUMN `source_name` TEXT DEFAULT ''");
            database.execSQL("ALTER TABLE `trends` ADD COLUMN `source_url` TEXT DEFAULT ''");
            database.execSQL("ALTER TABLE `trends` ADD COLUMN `first_observed_timestamp` INTEGER NOT NULL DEFAULT 0");
            database.execSQL("ALTER TABLE `trends` ADD COLUMN `last_updated_timestamp` INTEGER NOT NULL DEFAULT 0");
            database.execSQL("ALTER TABLE `trends` ADD COLUMN `freshness_status` TEXT DEFAULT 'ACTIVE'");
            database.execSQL("ALTER TABLE `trends` ADD COLUMN `evidence_summary` TEXT DEFAULT ''");
            database.execSQL("ALTER TABLE `trends` ADD COLUMN `data_origin` TEXT DEFAULT 'PUBLIC_DATA'");
            database.execSQL("ALTER TABLE `trends` ADD COLUMN `verification_status` TEXT DEFAULT 'VERIFIED'");

            database.execSQL("CREATE INDEX IF NOT EXISTS `index_trends_niche` ON `trends` (`niche`)");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_trends_platform` ON `trends` (`platform`)");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_trends_freshness_status` ON `trends` (`freshness_status`)");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_trends_region` ON `trends` (`region`)");

            database.execSQL("CREATE TABLE IF NOT EXISTS `saved_trends` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`user_id` INTEGER NOT NULL, " +
                    "`trend_id` INTEGER NOT NULL, " +
                    "`saved_at` INTEGER NOT NULL, " +
                    "FOREIGN KEY(`trend_id`) REFERENCES `trends`(`id`) ON DELETE CASCADE)");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_saved_trends_user_id` ON `saved_trends` (`user_id`)");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_saved_trends_trend_id` ON `saved_trends` (`trend_id`)");
            database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_saved_trends_user_id_trend_id` ON `saved_trends` (`user_id`, `trend_id`)");
        }
    };

    public static final Migration MIGRATION_1_12 = new Migration(1, 12) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            MIGRATION_1_11.migrate(database);
            MIGRATION_11_12.migrate(database);
        }
    };

    public static final Migration MIGRATION_12_13 = new Migration(12, 13) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS `local_credentials` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`user_id` INTEGER NOT NULL, " +
                    "`email` TEXT NOT NULL, " +
                    "`password_hash` TEXT NOT NULL, " +
                    "`password_salt` TEXT NOT NULL, " +
                    "`iterations` INTEGER NOT NULL DEFAULT 12000, " +
                    "`account_origin` TEXT DEFAULT 'LOCAL_DEMO', " +
                    "`created_at` INTEGER NOT NULL DEFAULT 0, " +
                    "`updated_at` INTEGER NOT NULL DEFAULT 0)");
            database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_local_credentials_email` ON `local_credentials` (`email`)");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_local_credentials_user_id` ON `local_credentials` (`user_id`)");
        }
    };

    public static final Migration MIGRATION_1_13 = new Migration(1, 13) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            MIGRATION_1_12.migrate(database);
            MIGRATION_12_13.migrate(database);
        }
    };

    public static AppDatabase getInstance(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "creatorrise_database")
                            .addMigrations(
                                    MIGRATION_1_2,
                                    MIGRATION_2_3,
                                    MIGRATION_3_4,
                                    MIGRATION_4_5,
                                    MIGRATION_5_6,
                                    MIGRATION_6_7,
                                    MIGRATION_7_8,
                                    MIGRATION_8_9,
                                    MIGRATION_9_10,
                                    MIGRATION_10_11,
                                    MIGRATION_11_12,
                                    MIGRATION_12_13,
                                    MIGRATION_1_8,
                                    MIGRATION_1_9,
                                    MIGRATION_1_10,
                                    MIGRATION_1_11,
                                    MIGRATION_1_12,
                                    MIGRATION_1_13
                            )
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
