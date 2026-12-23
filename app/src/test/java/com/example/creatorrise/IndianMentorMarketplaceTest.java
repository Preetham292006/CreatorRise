package com.example.creatorrise;

import com.example.creatorrise.data.local.entity.MentorEntity;
import com.example.creatorrise.data.local.entity.MentorshipPackageEntity;
import com.example.creatorrise.util.WelcomeNotificationHelper;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit verification tests for Indian Mentor Marketplace and Welcome Notification Helper.
 */
public class IndianMentorMarketplaceTest {

    private List<MentorEntity> indianMentors;

    @Before
    public void setUp() {
        indianMentors = new ArrayList<>();

        // 1. Technical Guruji — Technology — ₹2,999
        indianMentors.add(new MentorEntity(
                "Technical Guruji", "@technicalguruji",
                "India's leading consumer tech creator since 2015. Over 23M subscribers guiding viewers on smartphones, gadgets, and tech consumer decisions.",
                "Technology", "YouTube (23.5M Subs)", 4.9f, 320, true, 2999.0f,
                "Smartphone Reviews, Tech Channel Scaling, Camera Benchmark Auditing, Studio Lighting", "ic_person"
        ));

        // 2. Amit Bhadana — Comedy — ₹2,499
        indianMentors.add(new MentorEntity(
                "Amit Bhadana", "@amitbhadana",
                "Pioneering Indian comedy creator and storyteller. Master of relatable character writing, multi-role sketch comedy, and viral narrative pacing.",
                "Comedy", "YouTube (24.5M Subs)", 4.8f, 215, true, 2499.0f,
                "Relatable Storytelling, Multi-Character Sketches, Script Punchlines, Organic Viral Pacing", "ic_sparkles"
        ));

        // 3. Ankur Warikoo — Business — ₹3,499
        indianMentors.add(new MentorEntity(
                "Ankur Warikoo", "@ankurwarikoo",
                "Entrepreneur, bestselling author, and educator. Expert in personal branding, digital course creation, audience trust, and creator economy business models.",
                "Business", "YouTube & LinkedIn (5.2M)", 4.9f, 410, true, 3499.0f,
                "Personal Branding, Digital Course Architecture, Newsletter Monetization, High-Retention Talking Head", "ic_star"
        ));

        // 4. Dhruv Rathee — Education — ₹3,999
        indianMentors.add(new MentorEntity(
                "Dhruv Rathee", "@dhruvrathee",
                "Leading educational creator and documentary storyteller with over 27M subscribers. Specializes in complex topic research, motion graphic storytelling, and fact-checking workflows.",
                "Education", "YouTube (27M Subs)", 4.9f, 280, true, 3999.0f,
                "Deep Topic Research, Motion Graphic Storyboarding, Fact-Checking Pipelines, Voiceover Pacing", "ic_check"
        ));

        // 5. Sourav Joshi — Vlogging — ₹2,499
        indianMentors.add(new MentorEntity(
                "Sourav Joshi", "@souravjoshivlogs",
                "India's biggest daily lifestyle vlogger with over 30M subscribers. Master of authentic daily storytelling, emotional audience retention, and consistent creator workflows.",
                "Vlogging", "YouTube (30M Subs)", 4.8f, 195, true, 2499.0f,
                "Daily Vlogging Cadence, Natural Camera Presence, Thumbnail Clickability, Family Content Dynamics", "ic_person"
        ));

        // 6. Nisha Madhulika — Food — ₹1,999
        indianMentors.add(new MentorEntity(
                "Nisha Madhulika", "@nishamadhulika",
                "Pioneer of Indian digital cooking content with over 14M subscribers. Expert in step-by-step recipe clarity, top-down culinary videography, and evergreen SEO.",
                "Food", "YouTube (14.5M Subs)", 4.9f, 260, true, 1999.0f,
                "Top-Down Overhead Cooking Setup, Step-by-Step Recipe Clarity, Vegetarian Cooking Niche, Calm Voiceover", "ic_sparkles"
        ));
    }

    @Test
    public void testSixIndianMentorsCountAndNames() {
        assertEquals(6, indianMentors.size());

        assertEquals("Technical Guruji", indianMentors.get(0).getName());
        assertEquals("Amit Bhadana", indianMentors.get(1).getName());
        assertEquals("Ankur Warikoo", indianMentors.get(2).getName());
        assertEquals("Dhruv Rathee", indianMentors.get(3).getName());
        assertEquals("Sourav Joshi", indianMentors.get(4).getName());
        assertEquals("Nisha Madhulika", indianMentors.get(5).getName());
    }

    @Test
    public void testIndianMentorNichesAndRates() {
        // Technical Guruji — Technology — ₹2,999
        MentorEntity m1 = indianMentors.get(0);
        assertEquals("Technology", m1.getNiche());
        assertEquals(2999.0f, m1.getHourlyRateInr(), 0.001f);
        assertEquals("₹2,999 / hr", m1.getFormattedRateInr());

        // Amit Bhadana — Comedy — ₹2,499
        MentorEntity m2 = indianMentors.get(1);
        assertEquals("Comedy", m2.getNiche());
        assertEquals(2499.0f, m2.getHourlyRateInr(), 0.001f);
        assertEquals("₹2,499 / hr", m2.getFormattedRateInr());

        // Ankur Warikoo — Business — ₹3,499
        MentorEntity m3 = indianMentors.get(2);
        assertEquals("Business", m3.getNiche());
        assertEquals(3499.0f, m3.getHourlyRateInr(), 0.001f);
        assertEquals("₹3,499 / hr", m3.getFormattedRateInr());

        // Dhruv Rathee — Education — ₹3,999
        MentorEntity m4 = indianMentors.get(3);
        assertEquals("Education", m4.getNiche());
        assertEquals(3999.0f, m4.getHourlyRateInr(), 0.001f);
        assertEquals("₹3,999 / hr", m4.getFormattedRateInr());

        // Sourav Joshi — Vlogging — ₹2,499
        MentorEntity m5 = indianMentors.get(4);
        assertEquals("Vlogging", m5.getNiche());
        assertEquals(2499.0f, m5.getHourlyRateInr(), 0.001f);
        assertEquals("₹2,499 / hr", m5.getFormattedRateInr());

        // Nisha Madhulika — Food — ₹1,999
        MentorEntity m6 = indianMentors.get(5);
        assertEquals("Food", m6.getNiche());
        assertEquals(1999.0f, m6.getHourlyRateInr(), 0.001f);
        assertEquals("₹1,999 / hr", m6.getFormattedRateInr());
    }

    @Test
    public void testMentorshipPackagePricingInr() {
        MentorshipPackageEntity pkg1 = new MentorshipPackageEntity(
                1L, "Tech Channel Launch & Gear Blueprint",
                "3 weekly 1-on-1 strategy sessions covering smartphone camera setups.",
                3, 4, 6999.0f
        );

        MentorshipPackageEntity pkg2 = new MentorshipPackageEntity(
                1L, "Gadget Review & Brand Authority Masterclass",
                "6 structured sessions on early sample acquisition.",
                6, 8, 12999.0f
        );

        assertEquals(6999.0f, pkg1.getPriceInr(), 0.001f);
        assertEquals("₹6,999", pkg1.getFormattedPriceInr());

        assertEquals(12999.0f, pkg2.getPriceInr(), 0.001f);
        assertEquals("₹12,999", pkg2.getFormattedPriceInr());
    }

    @Test
    public void testWelcomeNotificationHelperState() {
        WelcomeNotificationHelper.resetLaunchState();
        assertFalse(WelcomeNotificationHelper.hasShownThisLaunch());

        // When showWelcomeOnceOnLaunch is called with null or invalid, it still protects state
        WelcomeNotificationHelper.showWelcomeOnceOnLaunch(null);
        // If null activity, it guards and stays false
        assertFalse(WelcomeNotificationHelper.hasShownThisLaunch());
    }
}
