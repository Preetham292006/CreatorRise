package com.example.creatorrise.data.local;

import com.example.creatorrise.data.local.entity.TrendEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * Authoritative Trend Seeder for CreatorRise Milestone 1.6 (AI-Powered Trend Intelligence).
 * Seeds curated development examples across major creator domains, platforms, and regions.
 *
 * DATA INTEGRITY CONTRACT:
 * - All seeded records are developmental curriculum examples, NOT verified live public telemetry.
 * - dataOrigin = CURATED_SAMPLE
 * - verificationStatus = UNVERIFIED
 * - freshnessStatus = UNKNOWN (No synthetic observation dates; timestamps set to 0)
 * - sourceUrl = "" (No fabricated external URLs)
 * - Free from fabricated percentages, search volumes, or virality claims.
 */
public class TrendDataSeeder {

    public static List<TrendEntity> getInitialTrends() {
        List<TrendEntity> list = new ArrayList<>();

        // 1. TECHNOLOGY (YouTube Long-form / Shorts) - Development Example
        list.add(new TrendEntity(
                "[Sample] Local AI & On-Device Small Language Models",
                "YouTube",
                "Technology & Gadgets",
                "Conceptual educational topic demonstrating offline execution of quantized language models on consumer hardware.",
                "Stop paying monthly subscriptions for cloud AI when your existing laptop can run open models for free...",
                "Run AI Locally on Any Laptop (Free & Private Setup Guide)",
                "Long-form (8-12m)",
                "SAMPLE DATA",
                "Development sample — freshness not verified",
                "Sample curriculum topic outlining step-by-step installation guides for quantized open-weights models running offline.",
                "Technology & Gadgets",
                "GLOBAL",
                "Curated Development Sample",
                "",
                0L,
                0L,
                "UNKNOWN",
                "Sample data for development and testing — public telemetry not independently verified.",
                "CURATED_SAMPLE",
                "UNVERIFIED"
        ));

        // 2. GAMING (YouTube Shorts / TikTok / Reels) - Development Example
        list.add(new TrendEntity(
                "[Sample] Speedrunning Hidden Game Mechanics & Easter Eggs",
                "YouTube,Shorts,TikTok",
                "Gaming & Esports",
                "Video format concept highlighting hidden developer mechanics, sequence breaks, and out-of-bounds exploration.",
                "Most players walk right past this hidden room in the opening tutorial...",
                "5 Hidden Secrets Developers Left in Chapter 1",
                "Short-form (30-60s)",
                "SAMPLE DATA",
                "Development sample — freshness not verified",
                "Sample video concept testing viewer engagement around gameplay secrets and speedrun technique breakdowns.",
                "Gaming & Esports",
                "GLOBAL",
                "Curated Development Sample",
                "",
                0L,
                0L,
                "UNKNOWN",
                "Sample data for development and testing — public telemetry not independently verified.",
                "CURATED_SAMPLE",
                "UNVERIFIED"
        ));

        // 3. PERSONAL FINANCE (YouTube / Instagram) - Development Example
        list.add(new TrendEntity(
                "[Sample] Emergency Cash Management vs Inflation Misconceptions",
                "YouTube,Instagram",
                "Personal Finance & Investing",
                "Educational concept addressing low-risk liquid savings instruments, short-term debt funds, and capital preservation.",
                "If your bank pays negligible interest on your savings account, here is where emergency funds typically work better...",
                "Where to Park Emergency Cash (Liquid Funds Explained)",
                "Long-form (10-14m)",
                "SAMPLE DATA",
                "Development sample — freshness not verified",
                "Sample personal finance script exploring risk-managed liquid asset allocations without speculative products.",
                "Personal Finance & Investing",
                "IN",
                "Curated Development Sample",
                "",
                0L,
                0L,
                "UNKNOWN",
                "Sample data for development and testing — public telemetry not independently verified.",
                "CURATED_SAMPLE",
                "UNVERIFIED"
        ));

        // 4. FITNESS & HEALTH (Instagram Reels / YouTube Shorts) - Development Example
        list.add(new TrendEntity(
                "[Sample] Zone 2 Cardio Protocols for High-Stress Creators",
                "Instagram,YouTube",
                "Fitness, Health & Nutrition",
                "Aerobic training concept explaining low-intensity steady-state cardiovascular training for sustainable endurance.",
                "Why sustainable conversational-pace cardio builds mitochondrial base without causing excessive nervous system fatigue...",
                "The Zone 2 Cardio Blueprint: Train Smarter for Long-Term Health",
                "Reels & Shorts (45-60s)",
                "SAMPLE DATA",
                "Development sample — freshness not verified",
                "Sample fitness script breaking down nasal breathing and heart-rate zone calibration for busy professionals.",
                "Fitness, Health & Nutrition",
                "GLOBAL",
                "Curated Development Sample",
                "",
                0L,
                0L,
                "UNKNOWN",
                "Sample data for development and testing — public telemetry not independently verified.",
                "CURATED_SAMPLE",
                "UNVERIFIED"
        ));

        // 5. FOOD & COOKING (Instagram Reels / YouTube Shorts) - Development Example
        list.add(new TrendEntity(
                "[Sample] One-Pan Budget Meal Prep Under ₹200",
                "Instagram,YouTube",
                "Cooking, Food & Recipes",
                "Quick cooking format targeting single-pan balanced meals requiring minimal prep time and accessible grocery ingredients.",
                "How to cook dinner in 12 minutes with only one dirty pan and everyday pantry staples...",
                "3 Quick High-Protein Dinners (Single Pan, Student Budget)",
                "Short-form (45-60s)",
                "SAMPLE DATA",
                "Development sample — freshness not verified",
                "Sample culinary framework illustrating quick weeknight meal prep strategies.",
                "Cooking, Food & Recipes",
                "IN",
                "Curated Development Sample",
                "",
                0L,
                0L,
                "UNKNOWN",
                "Sample data for development and testing — public telemetry not independently verified.",
                "CURATED_SAMPLE",
                "UNVERIFIED"
        ));

        // 6. EDUCATION (YouTube Long / Carousels) - Development Example
        list.add(new TrendEntity(
                "[Sample] The 3-Minute Concept Explainer: Visualizing Complex Math",
                "YouTube,Instagram",
                "Education & Academics",
                "Intuitive visual storytelling format using geometric motion graphics to clarify foundational mathematical concepts.",
                "Here is why calculus becomes intuitive once you understand this geometric relationship...",
                "Calculus Visualized in 3 Minutes: The Essence of Derivatives",
                "Long-form (6-10m)",
                "SAMPLE DATA",
                "Development sample — freshness not verified",
                "Sample educational structure showcasing animation-assisted teaching techniques.",
                "Education & Academics",
                "GLOBAL",
                "Curated Development Sample",
                "",
                0L,
                0L,
                "UNKNOWN",
                "Sample data for development and testing — public telemetry not independently verified.",
                "CURATED_SAMPLE",
                "UNVERIFIED"
        ));

        // 7. PHOTOGRAPHY & VIDEO (YouTube / Shorts) - Development Example
        list.add(new TrendEntity(
                "[Sample] Smartphone Cinematic Mode vs Budget Mirrorless Cameras",
                "YouTube",
                "Photography & Videography",
                "Camera comparison format evaluating smartphone computational video alongside dedicated entry-level cameras.",
                "Can viewers tell whether this footage was shot on a flagship phone or an entry-level mirrorless body?",
                "Blind Camera Test: Smartphone vs Entry-Level Mirrorless",
                "Long-form (8-10m)",
                "SAMPLE DATA",
                "Development sample — freshness not verified",
                "Sample gear review format examining lighting, lens compression, and audio priorities for beginner creators.",
                "Photography & Videography",
                "GLOBAL",
                "Curated Development Sample",
                "",
                0L,
                0L,
                "UNKNOWN",
                "Sample data for development and testing — public telemetry not independently verified.",
                "CURATED_SAMPLE",
                "UNVERIFIED"
        ));

        // 8. COMEDY & ENTERTAINMENT (Instagram Reels / YouTube Shorts) - Development Example
        list.add(new TrendEntity(
                "[Sample] Corporate Meeting Satire: 'This Could Have Been an Email'",
                "Instagram,YouTube,Facebook",
                "Comedy & Satire",
                "Relatable situational sketches dramatizing modern corporate jargon, passive-aggressive emails, and virtual meeting fatigue.",
                "POV: You are in a lengthy status call that could have been resolved in a short message...",
                "Corporate Life in 30 Seconds: The Follow-Up Call",
                "Shorts & Reels (20-40s)",
                "SAMPLE DATA",
                "Development sample — freshness not verified",
                "Sample situational comedy script demonstrating comedic timing and everyday workplace scenarios.",
                "Comedy & Satire",
                "IN",
                "Curated Development Sample",
                "",
                0L,
                0L,
                "UNKNOWN",
                "Sample data for development and testing — public telemetry not independently verified.",
                "CURATED_SAMPLE",
                "UNVERIFIED"
        ));

        // 9. TRAVEL & TOURISM (YouTube / Reels) - Development Example
        list.add(new TrendEntity(
                "[Sample] Offbeat Winter Treks in Uttarakhand & Himachal",
                "YouTube,Instagram",
                "Travel & Tourism",
                "Eco-conscious travel guide featuring quieter Himalayan trails, leave-no-trace ethics, and regional transit planning.",
                "Looking for quieter winter trails in the mountains? Here is a scenic route away from major tourist crowds...",
                "Offbeat Winter Himalayan Trails: Budget & Route Guide",
                "Long-form (12-15m) & Reels",
                "SAMPLE DATA",
                "Development sample — freshness not verified",
                "Sample travel vlog structure emphasizing local community homestays and environmental responsibility.",
                "Travel & Tourism",
                "IN",
                "Curated Development Sample",
                "",
                0L,
                0L,
                "UNKNOWN",
                "Sample data for development and testing — public telemetry not independently verified.",
                "CURATED_SAMPLE",
                "UNVERIFIED"
        ));

        // 10. BUSINESS & STARTUPS (YouTube / LinkedIn / Podcasts) - Development Example
        list.add(new TrendEntity(
                "[Sample] Bootstrapped Solopreneurs: Building Micro-SaaS in 30 Days",
                "YouTube,LinkedIn",
                "Business, Startups & Entrepreneurship",
                "Case study breakdown documenting lean software development, customer interviews, and initial revenue validation.",
                "How solo developers validate software ideas before writing thousands of lines of code...",
                "Building a Sustainable Micro-Business as a Solo Developer",
                "Long-form (12-18m) & Podcasts",
                "SAMPLE DATA",
                "Development sample — freshness not verified",
                "Sample entrepreneurship outline illustrating lean product validation cycles.",
                "Business, Startups & Entrepreneurship",
                "GLOBAL",
                "Curated Development Sample",
                "",
                0L,
                0L,
                "UNKNOWN",
                "Sample data for development and testing — public telemetry not independently verified.",
                "CURATED_SAMPLE",
                "UNVERIFIED"
        ));

        // 11. BEAUTY & FASHION (Instagram / Shorts) - Development Example
        list.add(new TrendEntity(
                "[Sample] Capsule Wardrobe Minimalism: 10 Pieces, 30 Outfits",
                "Instagram,YouTube",
                "Fashion & Styling",
                "Sustainable styling framework demonstrating how versatile neutral garments can be combined across seasons.",
                "How to simplify your closet by styling 10 versatile essentials into multiple everyday outfits...",
                "The 10-Piece Wardrobe: Look Sharp Every Day with Less",
                "Reels & Carousels",
                "SAMPLE DATA",
                "Development sample — freshness not verified",
                "Sample styling carousel blueprint focusing on mindful consumption and fabric longevity.",
                "Fashion & Styling",
                "GLOBAL",
                "Curated Development Sample",
                "",
                0L,
                0L,
                "UNKNOWN",
                "Sample data for development and testing — public telemetry not independently verified.",
                "CURATED_SAMPLE",
                "UNVERIFIED"
        ));

        // 12. MUSIC & AUDIO (YouTube / Reels) - Development Example
        list.add(new TrendEntity(
                "[Sample] Lo-Fi Beat Production on Open-Source DAWs",
                "YouTube",
                "Music & Audio Production",
                "Accessible audio production tutorial utilizing free and open-source software tools to construct rhythm and harmony tracks.",
                "You do not need expensive commercial software to produce warm, relaxed instrumental beats. Here is the open-source workflow...",
                "How to Produce Lo-Fi Beats with Free Software",
                "Long-form (15-20m)",
                "SAMPLE DATA",
                "Development sample — freshness not verified",
                "Sample music tutorial covering sample chopping, chord voicing, and low-pass filtering in open-source environments.",
                "Music & Audio Production",
                "GLOBAL",
                "Curated Development Sample",
                "",
                0L,
                0L,
                "UNKNOWN",
                "Sample data for development and testing — public telemetry not independently verified.",
                "CURATED_SAMPLE",
                "UNVERIFIED"
        ));

        for (int i = 0; i < list.size(); i++) {
            list.get(i).setId(i + 1);
        }

        return list;
    }
}
