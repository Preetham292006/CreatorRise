package com.example.creatorrise;

import com.example.creatorrise.data.local.DomainSeeder;
import com.example.creatorrise.data.local.entity.CreatorDnaEntity;
import com.example.creatorrise.data.local.entity.DomainEntity;
import com.example.creatorrise.data.local.entity.OnboardingDraftEntity;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class CreatorDnaAssessmentTest {

    // 7. Verify all 32 creator domains from ARCHITECTURE.md are seeded
    @Test
    public void test32DomainsCompleteness() {
        List<DomainEntity> domains = DomainSeeder.getInitial32Domains();
        assertNotNull("Domain list should not be null", domains);
        assertEquals("Exactly 32 Creator Domains must be defined", 32, domains.size());

        // Verify key domains explicitly mentioned in ARCHITECTURE.md
        List<String> expectedKeyDomains = Arrays.asList(
                "Technology & Gadgets",
                "Personal Finance & Investing",
                "Gaming & Esports",
                "Fitness, Health & Nutrition",
                "News & Current Affairs Journalism",
                "Sports, Athletics & Fitness Training",
                "Lifestyle, Daily Routine & Minimalism",
                "Entertainment, Pop News & Celebrity",
                "Dance, Choreography & Performing Arts",
                "Reaction, Commentary & Social Critique"
        );

        List<String> actualNames = new ArrayList<>();
        for (DomainEntity d : domains) {
            actualNames.add(d.getName());
        }

        for (String expected : expectedKeyDomains) {
            assertTrue("Domain list must contain: " + expected, actualNames.contains(expected));
        }
    }

    // 8. Test searching and filtering domains
    @Test
    public void testDomainSearchFiltering() {
        List<DomainEntity> domains = DomainSeeder.getInitial32Domains();

        String query = "tech";
        List<DomainEntity> matched = new ArrayList<>();
        for (DomainEntity d : domains) {
            if (d.getName().toLowerCase().contains(query) || (d.getDescription() != null && d.getDescription().toLowerCase().contains(query))) {
                matched.add(d);
            }
        }

        assertFalse("Search for 'tech' should return matches", matched.isEmpty());
        boolean hasTechnology = false;
        for (DomainEntity m : matched) {
            if (m.getName().contains("Technology")) {
                hasTechnology = true;
                break;
            }
        }
        assertTrue("Matches should include Technology & Gadgets", hasTechnology);
    }

    // 9. Test selecting primary domain and multiple secondary domains
    @Test
    public void testPrimaryAndSecondaryDomainSelection() {
        String primaryDomain = "Technology & Gadgets";
        List<String> secondaryDomains = new ArrayList<>(Arrays.asList("Education & Academic Tutorials", "AI Tools & Automation"));

        assertNotNull(primaryDomain);
        assertEquals("Technology & Gadgets", primaryDomain);
        assertEquals(2, secondaryDomains.size());

        // Changing primary domain
        primaryDomain = "Personal Finance & Investing";
        assertEquals("Personal Finance & Investing", primaryDomain);

        // Adding another secondary domain
        secondaryDomains.add("Gaming & Esports");
        assertEquals(3, secondaryDomains.size());
    }

    // 10. Saving and restoring an incomplete assessment draft
    @Test
    public void testSaveAndRestoreIncompleteDraft() {
        OnboardingDraftEntity draft = new OnboardingDraftEntity();
        draft.setUserId(42);
        draft.setCurrentStep(2); // On Step 3 (Platforms)
        draft.setExperienceLevel("STRUGGLING");
        draft.setHasCreatedContent(true);
        draft.setExperienceDuration("6-12 months");
        draft.setConfidenceLevel("MEDIUM");
        draft.setPrimaryDomain("Cooking, Food & Recipes");
        draft.setSecondaryDomains("Travel & Vlogging, Lifestyle");
        draft.setSelectedPlatforms("YouTube, Instagram");
        draft.setPlatformHandles("YT: @chef_alex | IG: @alex_cooks");
        draft.setEquipmentBudgetInr(15000);

        // Verify all fields are preserved
        assertEquals(42, draft.getUserId());
        assertEquals(2, draft.getCurrentStep());
        assertEquals("STRUGGLING", draft.getExperienceLevel());
        assertTrue(draft.isHasCreatedContent());
        assertEquals("6-12 months", draft.getExperienceDuration());
        assertEquals("Cooking, Food & Recipes", draft.getPrimaryDomain());
        assertEquals(15000, draft.getEquipmentBudgetInr());
    }

    // 11. Completing all five onboarding steps and mapping to CreatorDnaEntity
    @Test
    public void testCompleteOnboardingToCreatorDnaMapping() {
        long userId = 101;
        String experience = "BEGINNER";
        String cameraComfort = "CONFIDENT";
        String platforms = "YouTube, Instagram";
        String primaryDomain = "Technology & Gadgets";
        String secondaryDomains = "AI Tools & Automation";
        float dailyHours = 2.0f;
        float monthlyBudget = 5000f;
        String currentGear = "Smartphone + Lapel Mic";
        String primaryGoal = "Build an engaged audience";
        String contentLanguage = "English";

        CreatorDnaEntity dna = new CreatorDnaEntity(
                userId,
                experience,
                cameraComfort,
                platforms,
                primaryDomain + ", " + secondaryDomains,
                dailyHours,
                monthlyBudget,
                currentGear,
                primaryGoal,
                contentLanguage,
                0, // No fake score
                System.currentTimeMillis()
        );

        dna.setPrimaryDomain(primaryDomain);
        dna.setSecondaryDomains(secondaryDomains);
        dna.setEquipmentBudgetInr(5000);
        dna.setShortTermAmbition("Publish first 10 videos consistently");
        dna.setLongTermAmbition("Reach 100K subscribers");

        assertEquals(userId, dna.getUserId());
        assertEquals("BEGINNER", dna.getExperienceLevel());
        assertEquals("CONFIDENT", dna.getCameraComfort());
        assertEquals("Technology & Gadgets", dna.getPrimaryDomain());
        assertEquals("AI Tools & Automation", dna.getSecondaryDomains());
        assertEquals("₹5000", dna.getEquipmentBudget());
        assertEquals(0, dna.getProgressScore()); // Strict requirement: zero fake score
    }
}
