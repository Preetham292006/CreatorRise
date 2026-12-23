package com.example.creatorrise.data.repository;

import android.content.Context;

import com.example.creatorrise.data.local.AppDatabase;
import com.example.creatorrise.data.local.dao.AppointmentDao;
import com.example.creatorrise.data.local.dao.MentorDao;
import com.example.creatorrise.data.local.entity.AppointmentEntity;
import com.example.creatorrise.data.local.entity.MentorEntity;
import com.example.creatorrise.data.local.entity.MentorshipPackageEntity;

import java.util.ArrayList;
import java.util.List;

public class MentorRepository {

    private final MentorDao mentorDao;
    private final AppointmentDao appointmentDao;

    public interface MentorsCallback {
        void onLoaded(List<MentorEntity> mentors);
    }

    public static class MentorDetail {
        public MentorEntity mentor;
        public List<MentorshipPackageEntity> packages;

        public MentorDetail(MentorEntity mentor, List<MentorshipPackageEntity> packages) {
            this.mentor = mentor;
            this.packages = packages;
        }
    }

    public interface MentorDetailCallback {
        void onLoaded(MentorDetail detail);
    }

    public interface BookingCallback {
        void onSuccess(AppointmentEntity appointment);
        void onError(String message);
    }

    public interface AppointmentsCallback {
        void onLoaded(List<AppointmentEntity> appointments);
    }

    public MentorRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.mentorDao = db.mentorDao();
        this.appointmentDao = db.appointmentDao();

        ensureMentorsSeeded();
    }

    private void ensureMentorsSeeded() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<MentorEntity> existing = mentorDao.getAllMentors();
            boolean needsReseed = existing.isEmpty() || !existing.get(0).getName().equals("Technical Guruji");
            if (needsReseed) {
                mentorDao.deleteAllPackages();
                mentorDao.deleteAllMentors();

                List<MentorEntity> mentors = new ArrayList<>();

                // 1. Technical Guruji — Technology — ₹2,999
                mentors.add(new MentorEntity(
                        "Technical Guruji", "@technicalguruji",
                        "India's leading consumer tech creator since 2015 with over 23M subscribers. Expert in smartphone teardowns, consumer electronics benchmarking, and tech channel scaling.",
                        "Technology", "YouTube (23.5M Subs)", 4.9f, 320, true, 2999.0f,
                        "Smartphone Reviews, Tech Channel Scaling, Camera Benchmark Auditing, Studio Lighting", "ic_person"
                ));

                // 2. Amit Bhadana — Comedy — ₹2,499
                mentors.add(new MentorEntity(
                        "Amit Bhadana", "@amitbhadana",
                        "Pioneering Indian comedy creator and storyteller. Master of relatable character writing, multi-role sketch comedy, and viral narrative pacing.",
                        "Comedy", "YouTube (24.5M Subs)", 4.8f, 215, true, 2499.0f,
                        "Relatable Storytelling, Multi-Character Sketches, Script Punchlines, Organic Viral Pacing", "ic_sparkles"
                ));

                // 3. Ankur Warikoo — Business — ₹3,499
                mentors.add(new MentorEntity(
                        "Ankur Warikoo", "@ankurwarikoo",
                        "Entrepreneur, bestselling author, and educator. Expert in personal branding, digital course creation, audience trust, and creator economy business models.",
                        "Business", "YouTube & LinkedIn (5.2M)", 4.9f, 410, true, 3499.0f,
                        "Personal Branding, Digital Course Architecture, Newsletter Monetization, High-Retention Talking Head", "ic_star"
                ));

                // 4. Dhruv Rathee — Education — ₹3,999
                mentors.add(new MentorEntity(
                        "Dhruv Rathee", "@dhruvrathee",
                        "Leading educational creator and documentary storyteller with over 27M subscribers. Specializes in complex topic research, motion graphic storytelling, and fact-checking workflows.",
                        "Education", "YouTube (27M Subs)", 4.9f, 280, true, 3999.0f,
                        "Deep Topic Research, Motion Graphic Storyboarding, Fact-Checking Pipelines, Voiceover Pacing", "ic_check"
                ));

                // 5. Sourav Joshi — Vlogging — ₹2,499
                mentors.add(new MentorEntity(
                        "Sourav Joshi", "@souravjoshivlogs",
                        "India's biggest daily lifestyle vlogger with over 30M subscribers. Master of authentic daily storytelling, emotional audience retention, and consistent creator workflows.",
                        "Vlogging", "YouTube (30M Subs)", 4.8f, 195, true, 2499.0f,
                        "Daily Vlogging Cadence, Natural Camera Presence, Thumbnail Clickability, Family Content Dynamics", "ic_person"
                ));

                // 6. Nisha Madhulika — Food — ₹1,999
                mentors.add(new MentorEntity(
                        "Nisha Madhulika", "@nishamadhulika",
                        "Pioneer of Indian digital cooking content with over 14M subscribers. Expert in step-by-step recipe clarity, top-down culinary videography, and evergreen SEO.",
                        "Food", "YouTube (14.5M Subs)", 4.9f, 260, true, 1999.0f,
                        "Top-Down Overhead Cooking Setup, Step-by-Step Recipe Clarity, Vegetarian Cooking Niche, Calm Voiceover", "ic_sparkles"
                ));

                mentorDao.insertMentors(mentors);
                List<MentorEntity> inserted = mentorDao.getAllMentors();

                if (!inserted.isEmpty()) {
                    List<MentorshipPackageEntity> packages = new ArrayList<>();

                    // Technical Guruji packages
                    long m1 = inserted.get(0).getId();
                    packages.add(new MentorshipPackageEntity(m1,
                            "Tech Channel Launch & Gear Blueprint",
                            "3 weekly 1-on-1 strategy sessions covering smartphone camera setups, b-roll shooting techniques, and YouTube SEO for consumer tech.",
                            3, 4, 6999.0f));
                    packages.add(new MentorshipPackageEntity(m1,
                            "Gadget Review & Brand Authority Masterclass",
                            "6 structured sessions on early sample acquisition, brand embargoes, high-retention video pacing, and tech sponsorship pitches.",
                            6, 8, 12999.0f));

                    // Amit Bhadana packages
                    if (inserted.size() > 1) {
                        long m2 = inserted.get(1).getId();
                        packages.add(new MentorshipPackageEntity(m2,
                                "Comedy Scriptwriting & Character Design",
                                "3 weekly sessions turning daily relatable observations into structured sketches with tight comic timing and punchline escalation.",
                                3, 4, 5499.0f));
                        packages.add(new MentorshipPackageEntity(m2,
                                "Viral Sketch Production & Directing",
                                "5 deep-dive sessions covering multi-character blocking, comedic sound design, and retention-oriented sketch editing.",
                                5, 6, 8999.0f));
                    }

                    // Ankur Warikoo packages
                    if (inserted.size() > 2) {
                        long m3 = inserted.get(2).getId();
                        packages.add(new MentorshipPackageEntity(m3,
                                "Creator Business & Monetization Blueprint",
                                "4 deep-dive sessions building diversified income: digital guides, high-converting newsletters, cohorts, and brand equity.",
                                4, 6, 8999.0f));
                        packages.add(new MentorshipPackageEntity(m3,
                                "Personal Brand & Executive Presence Mastermind",
                                "8 structured sessions on LinkedIn authority writing, long-form YouTube structure, and podcast syndication.",
                                8, 10, 16999.0f));
                    }

                    // Dhruv Rathee packages
                    if (inserted.size() > 3) {
                        long m4 = inserted.get(3).getId();
                        packages.add(new MentorshipPackageEntity(m4,
                                "Educational Video Scripting & Research Framework",
                                "4 deep-dive sessions on researching complex topics, finding credible citations, and organizing 20-minute video narratives.",
                                4, 6, 9999.0f));
                        packages.add(new MentorshipPackageEntity(m4,
                                "Documentary-Style Video Production Mastery",
                                "8 structured sessions on visual asset sourcing, motion graphics coordination, and high-stakes storytelling.",
                                8, 10, 18999.0f));
                    }

                    // Sourav Joshi packages
                    if (inserted.size() > 4) {
                        long m5 = inserted.get(4).getId();
                        packages.add(new MentorshipPackageEntity(m5,
                                "Daily Vlogging Consistency & Story Arc",
                                "3 weekly sessions on finding engaging story angles every day without burnout, smartphone shooting tips, and mobile editing.",
                                3, 4, 5499.0f));
                        packages.add(new MentorshipPackageEntity(m5,
                                "Audience Connection & Community Retention",
                                "5 structured sessions on mastering relatable lifestyle narratives and turning casual viewers into loyal superfans.",
                                5, 6, 8999.0f));
                    }

                    // Nisha Madhulika packages
                    if (inserted.size() > 5) {
                        long m6 = inserted.get(5).getId();
                        packages.add(new MentorshipPackageEntity(m6,
                                "Food Video Production & Overhead Setup",
                                "3 weekly sessions on overhead camera rig setup, lighting food to look delicious, and capturing sizzling audio on budget gear.",
                                3, 4, 4499.0f));
                        packages.add(new MentorshipPackageEntity(m6,
                                "Evergreen Recipe Channel Scaling Blueprint",
                                "5 structured sessions on SEO strategies for recipe titles, seasonal festival content planning, and evergreen search traffic.",
                                5, 6, 7499.0f));
                    }

                    mentorDao.insertPackages(packages);
                }
            }
        });
    }

    public void getMentors(String nicheFilter, MentorsCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<MentorEntity> list;
            if (nicheFilter != null && !nicheFilter.equals("All Domains")) {
                list = mentorDao.getMentorsByNiche(nicheFilter);
            } else {
                list = mentorDao.getAllMentors();
            }
            callback.onLoaded(list);
        });
    }

    public void getMentorDetail(long mentorId, MentorDetailCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            MentorEntity mentor = mentorDao.getMentorById(mentorId);
            List<MentorshipPackageEntity> packages = mentorDao.getPackagesForMentor(mentorId);
            callback.onLoaded(new MentorDetail(mentor, packages));
        });
    }

    public void bookAppointment(long userId, long mentorId, String mentorName,
                                String packageTitle, long date, String timeSlot,
                                BookingCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            // Prevent double-booking on same date & time slot
            int bookedCount = appointmentDao.isSlotBooked(mentorId, date, timeSlot);
            if (bookedCount > 0) {
                callback.onError("This time slot is already reserved. Please select another slot.");
                return;
            }

            String meetingLink = "https://meet.creatorrise.com/session-" + System.currentTimeMillis();
            String initialNotes = "Preparation Notes: Please have your channel link and last 2 video scripts ready for review.";
            String initialActionItems = "1. Write down 3 specific questions for your mentor.\n2. Note your average 30-second retention percentage.";

            AppointmentEntity appointment = new AppointmentEntity(
                    userId, mentorId, mentorName, packageTitle, date, timeSlot,
                    "CONFIRMED", meetingLink, initialNotes, initialActionItems, System.currentTimeMillis()
            );

            long id = appointmentDao.insertAppointment(appointment);
            appointment.setId(id);
            callback.onSuccess(appointment);
        });
    }

    public void getUserAppointments(long userId, AppointmentsCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<AppointmentEntity> list = appointmentDao.getAppointmentsForUser(userId);
            callback.onLoaded(list);
        });
    }

    public void getUserAppointmentsForMentor(long userId, long mentorId, AppointmentsCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<AppointmentEntity> list = appointmentDao.getAppointmentsForUserAndMentor(userId, mentorId);
            callback.onLoaded(list);
        });
    }
}
