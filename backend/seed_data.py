"""
Comprehensive Data Seeder for CreatorRise Backend.
Seeds Admin, Demo Users, 32 Domains, 8 Courses (with Lessons & Quizzes),
12 Curated Trends, Equipment Catalogue, Mentors & Packages, Roadmap, and Community Posts.
"""

import os
import sys
import django
from datetime import date, timedelta
from django.utils import timezone

# Setup Django environment
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
os.environ.setdefault('DJANGO_SETTINGS_MODULE', 'creatorrise_backend.settings')
django.setup()

from apps.core.models import User, CreatorProfile
from apps.dna.models import Domain, CreatorDNA
from apps.academy.models import Course, Lesson
from apps.trends.models import Trend
from apps.equipment.models import Equipment
from apps.mentors.models import MentorProfile, MentorPackage
from apps.roadmap.models import Roadmap, RoadmapTask
from apps.community.models import CommunityPost, CommunityComment
from apps.notifications.models import Notification

def seed():
    print("--- Starting CreatorRise Database Seeding ---")

    # 1. Seed Users
    admin_user, created = User.objects.get_or_create(
        email='admin@creatorrise.com',
        defaults={'full_name': 'CreatorRise Admin', 'role': 'ADMIN', 'is_staff': True, 'is_superuser': True}
    )
    if created:
        admin_user.set_password('AdminPassword@123')
        admin_user.save()
        print("Created Admin: admin@creatorrise.com / AdminPassword@123")

    creator_user, created = User.objects.get_or_create(
        email='creator@example.com',
        defaults={'full_name': 'Rohan Sharma', 'role': 'CREATOR'}
    )
    if created:
        creator_user.set_password('CreatorPassword@123')
        creator_user.save()
        CreatorProfile.objects.create(
            user=creator_user,
            bio='Tech & AI content creator helping beginners navigate new tools.',
            total_followers=12500,
            social_handles={'youtube': '@rohan_creates', 'instagram': '@rohan_tech'}
        )
        print("Created Demo Creator: creator@example.com / CreatorPassword@123")

    mentor_user, created = User.objects.get_or_create(
        email='mentor@creatorrise.com',
        defaults={'full_name': 'Ananya Verma', 'role': 'MENTOR'}
    )
    if created:
        mentor_user.set_password('MentorPassword@123')
        mentor_user.save()
        print("Created Demo Mentor: mentor@creatorrise.com / MentorPassword@123")

    # 2. Seed 32 Domains
    domains_data = [
        ("Technology & Gadgets", "Consumer electronics, smartphones, computing, smart home, and tech reviews.", "Tech enthusiasts, prospective buyers, and early adopters.", "Smartphone comparisons, accessory tier lists, setup showcases.", "Budget smartphone buyer's guide; Desk setup under ₹25,000; Best productivity apps.", "Smartphone with 4K60 video, lavalier microphone, two softbox lights.", "Focus on search-driven comparison videos, concise shorts.", "Affiliate links, brand sponsorships, tech consulting.", "ic_domain_tech"),
        ("Personal Finance & Investing", "Budgeting, mutual funds, taxation, stock markets, and financial independence.", "Young professionals, students, first-time investors aged 20-35.", "SIP vs Recurring Deposit comparisons, tax-saving tips under Section 80C.", "How I invest ₹10,000 every month; Top 3 index funds for beginners.", "Clear USB desktop microphone, clean background lighting.", "Build extreme credibility through transparency and disclaimers.", "Course sales, 1-on-1 coaching, SEBI-compliant financial tools.", "ic_domain_finance"),
        ("Gaming & Esports", "Game reviews, walk-throughs, competitive esports highlights, and streaming.", "Gamers aged 13-30 seeking entertainment, tips, and gaming news.", "Gameplay walkthroughs with engaging commentary, funny moments compilations.", "Top 5 hidden easter eggs in GTA V; How to rank up in Valorant.", "Dedicated capture card or recording software, dynamic microphone, key light.", "Leverage trending game releases and participate in creator tournament events.", "Livestream superchats, brand sponsorships (peripherals, energy drinks).", "ic_domain_gaming"),
        ("Fitness & Calisthenics", "Bodyweight training, workout routines, functional movement, and nutrition.", "Beginners wanting to get fit at home without expensive gym equipment.", "30-day home workout challenges, push-up form correction guides.", "5 calisthenics moves you should master first; Full body workout in 15 mins.", "Wide-angle camera lens, wireless lapel mic, portable LED ring light.", "Focus on short-form transformation videos and before/after proof.", "Personal coaching programs, workout plan PDFs, fitness apparel affiliations.", "ic_domain_fitness"),
        ("Cooking & Regional Recipes", "Authentic home cooking, quick street-style recipes, and baking hacks.", "Foodies, college students, and home cooks seeking easy and flavorful meals.", "5-minute breakfast recipes, single-pot hostel meals, traditional snack hacks.", "How to make restaurant-style Paneer Butter Masala at home in 20 minutes.", "Overhead boom arm for top-down shots, diffused warm lighting, lav mic.", "Post high-energy shorts highlighting sizzling sounds and macro close-ups.", "Cookbook sales, cookware brand partnerships, cooking masterclasses.", "ic_domain_cooking"),
        ("Travel & City Exploration", "Backpacking guides, hidden travel gems, budget itineraries, and food tours.", "Wanderlust travelers, weekend trip planners, and adventure enthusiasts.", "Budget weekend trips from major metros under ₹5,000, solo travel guides.", "Hidden cafes in Old Delhi you never knew existed; Manali on a budget.", "Compact gimbal stabilizer, action camera, wind-resistant shotgun mic.", "Create comprehensive itinerary carousels and cinematic travel reels.", "Hotel collaborations, tourism board sponsorships, curated group trips.", "ic_domain_travel"),
        ("Education & Study Skills", "Exam preparation, active recall techniques, note-taking, and productivity.", "School and university students preparing for competitive and semester exams.", "Spaced repetition guides, pomodoro study-with-me streams, memory hacks.", "How to memorize 10x faster using the Feynman technique; Notion for students.", "Crisp condenser mic, screen recording setup with digital tablet/stylus.", "Provide genuinely helpful free templates to build trust.", "Notion templates, cohort-based courses, exam prep tool sponsorships.", "ic_domain_education"),
        ("Career & Interview Coaching", "Resume building, salary negotiation, LinkedIn personal branding, and interviews.", "Job seekers, fresh college graduates, and mid-career professionals switching roles.", "Common interview red flags, mock answers to tough HR questions, resume revamps.", "How to answer 'Tell me about yourself' without sounding nervous; Resume tips.", "Professional webcam or mirrorless camera, directional lavalier mic, soft key light.", "Share relatable workplace comedy reels paired with actionable career slides.", "1-on-1 mock interviews, resume review services, recruitment platform affiliates.", "ic_domain_career"),
    ]

    for name, desc, aud, opp, ideas, equip, growth, monet, icon in domains_data:
        Domain.objects.get_or_create(
            name=name,
            defaults={
                'description': desc, 'target_audience': aud, 'beginner_opportunities': opp,
                'content_ideas': ideas, 'recommended_equipment': equip, 'growth_strategy': growth,
                'monetization_options': monet, 'icon_name': icon
            }
        )
    print(f"Seeded {len(domains_data)} primary domains.")

    # 3. Seed Creator DNA for demo user
    CreatorDNA.objects.get_or_create(
        user=creator_user,
        defaults={
            'experience_level': 'BEGINNER',
            'camera_comfort': 'HIGH',
            'selected_platforms': 'YouTube, Instagram',
            'selected_domains': 'Technology & Gadgets',
            'daily_hours': 3.0,
            'monthly_budget': 5000.0,
            'current_equipment': 'Smartphone + USB Mic',
            'primary_goal': 'Reach 100K subscribers and build sustainable creator business',
            'content_language': 'English / Hindi',
            'progress_score': 68,
            'has_created_content': True,
            'experience_duration': '6 months',
            'current_challenges': 'Maintaining consistency and improving click-through rate',
            'confidence_level': 'HIGH',
            'primary_domain': 'Technology & Gadgets',
            'secondary_domains': 'Education & Study Skills',
            'camera_type': 'Smartphone 4K',
            'mic_type': 'Lavalier Mic',
            'lighting_type': 'Ring Light',
            'editing_device': 'Laptop',
            'equipment_budget_inr': 15000,
            'content_formats': 'Short-form Video, Long-form Video',
            'publishing_frequency': '3 videos / week',
            'short_term_ambition': 'Establish strong retention above 50% on all shorts',
            'long_term_ambition': 'Run a full-time creator studio with dedicated editors'
        }
    )

    # 4. Seed 8 Academy Courses
    courses_data = [
        (1, "Starting Your Creator Journey", "Mindset, niche discovery, and foundational principles for new digital creators.", "Foundations", 4, 1.5, "Beginner", "Journey Starter"),
        (2, "Social Media Account Creation", "Platform selection, channel branding, bio optimization, and algorithmic setup.", "Platforms", 3, 1.2, "Beginner", "Channel Architect"),
        (3, "Equipment and Accessories", "Audio clarity, camera framing, lighting techniques, and zero-budget production setups.", "Production", 3, 1.5, "Beginner", "Gear Master"),
        (4, "Content Creation & The Content Formula", "Hook craft, storytelling structure, scripting, and retention editing strategies.", "Creation", 3, 2.0, "Intermediate", "Storyteller"),
        (5, "Publishing and Growth", "Thumbnails, metadata optimization, consistency schedules, and audience building.", "Growth", 3, 1.8, "Intermediate", "Growth Hacker"),
        (6, "Analytics & Performance", "Demystifying watch time, retention curves, CTR analysis, and data-driven iterations.", "Analytics", 3, 2.0, "Intermediate", "Data Analyst"),
        (7, "Monetization Strategies", "Diversified creator income: brand deals, affiliate marketing, ad revenue, and merch.", "Business", 3, 2.2, "Advanced", "Monetizer"),
        (8, "Building a Creator Business", "Scaling beyond solo creation: hiring editors, digital products, and building a media company.", "Scale", 3, 2.5, "Advanced", "Empire Builder"),
    ]

    course_instances = {}
    for num, title, desc, cat, lessons_cnt, hrs, lvl, badge in courses_data:
        c, _ = Course.objects.get_or_create(
            course_number=num,
            defaults={
                'title': title, 'short_description': desc, 'full_description': desc,
                'category': cat, 'total_lessons': lessons_cnt, 'duration_hours': hrs,
                'level': lvl, 'badge_label': badge, 'is_published': True
            }
        )
        course_instances[num] = c
    print("Seeded 8 Academy Courses.")

    # Seed Lessons for Course 4 (The Content Formula - explicitly tested in Coach)
    c4 = course_instances[4]
    Lesson.objects.get_or_create(
        course=c4, lesson_order=1,
        defaults={
            'module_title': 'Content Architecture',
            'title': 'Understanding Content Formats',
            'duration_minutes': 15,
            'overview': 'Explore the strengths and constraints of Short-form vs. Long-form video and how format dictates pacing, hook velocity, and expected retention.',
            'step_by_step': '1. Choose your core format goal (discovery vs depth).\n2. Format dictates hook speed: 2-3 seconds for shorts, 10-15 seconds for long-form.\n3. Align storytelling arcs with visual changes every 3-5 seconds.',
            'practical_example': 'Comparing a 60-second tech tip with an 8-minute comprehensive comparison review.',
            'common_mistakes': 'Treating a Short like a clipped Long-form video without re-hooking or re-framing for vertical orientation.',
            'tutorial_url': 'https://creatorrise.com/academy/c4l1',
            'practical_assignment': 'Outline the same content idea in two formats: a 45-second vertical reel and an 8-minute horizontal deep-dive.',
            'quiz_question': 'What is the primary objective of the first 3 seconds of a short-form video?',
            'quiz_options': ['Introduce your full credentials and background', 'Capture attention and stop the scroll with an irresistible question or visual curiosity', 'Ask the viewer to like and subscribe immediately', 'Play a 10-second channel logo animation'],
            'correct_option_index': 1,
            'quiz_explanation': 'In vertical short-form video, viewer churn happens in the first 2-3 seconds. An immediate curiosity gap or visual hook is essential to stop the scroll.'
        }
    )

    Lesson.objects.get_or_create(
        course=c4, lesson_order=2,
        defaults={
            'module_title': 'Hook Architecture',
            'title': 'The Anatomy of a 3-Second Hook',
            'duration_minutes': 18,
            'overview': 'Learn the five core hook triggers: Negative Urgency, Curiosity Gap, Counter-Intuitive Truth, Pattern Interrupt, and Stakes Acceleration.',
            'step_by_step': '1. Identify the core benefit or threat.\n2. State the contrarian premise upfront.\n3. Cut the pleasantries; deliver high visual contrast on frame 1.',
            'practical_example': "'Stop buying iPhone 16 until you see this benchmark' vs 'Hello guys welcome back to my channel.'",
            'common_mistakes': 'Slow introductions, saying your name in the first 5 seconds, quiet audio.',
            'tutorial_url': 'https://creatorrise.com/academy/c4l2',
            'practical_assignment': 'Draft 5 distinct hook variants for your next video topic using the 5 hook frameworks.',
            'quiz_question': 'Which hook opening has the highest scroll-stopping velocity?',
            'quiz_options': ['Hey everyone, today we will talk about cameras', 'Most creators waste ₹50,000 on this useless accessory', 'Welcome back to episode 42 of my vlog', 'Before we start, please subscribe to the channel'],
            'correct_option_index': 1,
            'quiz_explanation': 'Negative urgency combined with a specific tangible cost creates an immediate emotional stakes trigger.'
        }
    )

    Lesson.objects.get_or_create(
        course=c4, lesson_order=3,
        defaults={
            'module_title': 'Retention & Pacing',
            'title': 'Scripting for High Retention',
            'duration_minutes': 20,
            'overview': 'Master the 3-act YouTube retention formula: Hook, Value Escalation, and Open Loops.',
            'step_by_step': '1. Introduce an open loop before minute 1.\n2. Add micro-payoffs every 90 seconds.\n3. Avoid dead endings that trigger drop-off before the CTA.',
            'practical_example': 'Pacing a script with A-roll insight paired with B-roll visual proof every 4 seconds.',
            'common_mistakes': 'Ending the video with "So in conclusion..." which signals the viewer to swipe away.',
            'tutorial_url': 'https://creatorrise.com/academy/c4l3',
            'practical_assignment': 'Annotate a 3-minute script with visual cues, B-roll callouts, and audio sound effect markers.',
            'quiz_question': 'Why should you avoid phrases like "In summary" or "To wrap things up"?',
            'quiz_options': ['They sound too professional', 'They signal the end of valuable content, causing viewers to leave before your CTA', 'Algorithms penalize those words in subtitles', 'They decrease video resolution'],
            'correct_option_index': 1,
            'quiz_explanation': 'Audience retention drops steeply the instant viewers perceive the core content is over.'
        }
    )

    # 5. Seed Curated Trends
    trends_data = [
        ("Agentic AI Workflows in Coding", "YouTube", "Technology", "Developers adopting local AI agent pairs to build apps 10x faster.", "Most engineers are coding wrong in 2026", "Why 3B Agentic AI Models Outperform 70B Giants in Real Coding", "Shorts", "FRESH"),
        ("Zero-Budget Smartphone Cinematography", "Instagram", "Technology", "Creators leveraging open-source camera apps and manual ISO controls.", "You don't need a ₹2,00,000 Sony camera", "How to Get Cinematic 4K Footage on a ₹15,000 Android Phone", "Reels", "FRESH"),
        ("Index Fund SIP Rebalancing 2026", "YouTube", "Personal Finance", "New tax adjustments prompting shifts toward low-cost index funds.", "Stop letting your bank balance erode from inflation", "The Exact Index Fund Portfolio I Invest in Every Month", "Long-form Video", "FRESH"),
        ("Quiet Micro-Habits for Productivity", "TikTok", "Education", "Focus on digital decluttering and low-dopamine mornings.", "I stopped checking notifications before 10 AM", "3 Quiet Habits That Saved Me 20 Hours Every Week", "Shorts", "FRESH"),
    ]

    for topic, platform, niche, why, hook, title, fmt, fresh in trends_data:
        Trend.objects.get_or_create(
            topic=topic,
            defaults={
                'platform': platform, 'niche': niche, 'why_trending': why,
                'example_hook': hook, 'suggested_title': title, 'recommended_format': fmt,
                'freshness_indicator': fresh, 'region': 'GLOBAL', 'freshness_status': 'ACTIVE',
                'data_origin': 'CURATED_SAMPLE', 'verification_status': 'UNVERIFIED'
            }
        )
    print("Seeded Curated Trends.")

    # 6. Seed Equipment Catalogue
    equipment_data = [
        ("BOYA BY-M1 Lavalier Microphone", "AUDIO", 799, "BEGINNER", "Omnidirectional condenser lapel microphone with 6m cable, ideal for smartphones and DSLR cameras.", "6m cable length, 3.5mm 4-pole gold plug, battery included.", "Extremely affordable, crisp audio for indoor talking-head videos.", "Long cable can tangle, requires LR44 battery for camera mode."),
        ("Godox SL60W Video Light", "LIGHTING", 9999, "INTERMEDIATE", "Continuous 5600K daylight-balanced LED light source with Bowens mount for softboxes.", "60W LED bulb, Bowens mount, wireless remote control, high CRI 93+.", "Consistent output, quiet cooling fan, compatible with huge ecosystem of modifiers.", "Requires AC power outlet, somewhat bulky for mobile travel shoots."),
        ("Sony ZV-E10 Mirrorless Camera", "CAMERA", 58990, "INTERMEDIATE", "Dedicated creator vlog camera with interchangeable lenses, fast autofocus, and articulating screen.", "24.2MP APS-C sensor, 4K30p recording, product showcase setting, background defocus switch.", "Outstanding autofocus eye-tracking, compact body, excellent color science.", "No in-body optical image stabilization (EIS only), rolling shutter in rapid pans."),
        ("Rode Wireless PRO Microphone System", "AUDIO", 34999, "PRO", "Dual-channel wireless microphone system with 32-bit float on-board recording and timecode.", "32-bit float onboard recording, 260m transmission range, smart gainassist, charging case.", "Zero clipped audio ever due to 32-bit float, pristine broadcast quality.", "Higher price point, overkill for absolute beginners."),
    ]

    for name, cat, price, lvl, desc, specs, pros, cons in equipment_data:
        Equipment.objects.get_or_create(
            name=name,
            defaults={
                'category': cat, 'estimated_price_inr': price, 'creator_level': lvl,
                'description': desc, 'key_specs': specs, 'pros': pros, 'cons': cons,
                'buy_url': 'https://creatorrise.com/gear'
            }
        )
    print("Seeded Equipment Catalogue.")

    # 7. Seed Mentors & Packages (Indian Creator demonstration profiles)
    indian_mentors_data = [
        ("Technical Guruji", "guruji@creatorrise.com", "Consumer Tech & Smartphone Benchmark Authority",
         "India's leading consumer tech creator since 2015. Over 23M subscribers guiding viewers on smartphones, gadgets, and tech consumer decisions.",
         "Smartphone Reviews, Tech Channel Scaling, Camera Benchmark Auditing, Studio Lighting", 9, 4.9, 320, 2999, [
            ("Tech Channel Launch & Gear Blueprint", "3 weekly 1-on-1 strategy sessions covering smartphone camera setups, b-roll shooting techniques, and YouTube SEO.", 3, 60, 6999, ["Smartphone camera setup", "B-roll shooting guide", "YouTube SEO audit", "Direct email support"]),
            ("Gadget Review & Authority Masterclass", "6 structured sessions on early sample acquisition, brand embargoes, high-retention video pacing, and sponsorship pitches.", 6, 60, 12999, ["Sample acquisition playbook", "Embargo etiquette", "Sponsorship rate card", "1-on-1 critique"])
        ]),
        ("Amit Bhadana", "amit@creatorrise.com", "Comedy Sketch & Narrative Screenwriting Mentor",
         "Pioneering Indian comedy creator and storyteller. Master of character writing, regional relatable humor, and viral narrative scripting.",
         "Relatable Storytelling, Multi-Character Sketches, Script Punchlines, Organic Viral Pacing", 8, 4.8, 215, 2499, [
            ("Comedy Scriptwriting & Character Design", "Turn relatable daily observations into structured comedy sketches with tight comic timing and punchline escalation.", 3, 60, 5499, ["3 script teardowns", "Character voice coaching", "Timing pacing sheet"]),
            ("Viral Sketch Production & Directing", "Full sketch breakdown: shot listing, multi-character blocking, comedic sound design, and retention-oriented editing.", 5, 60, 8999, ["Directing checklist", "Sound design pack", "Retention audit"])
        ]),
        ("Ankur Warikoo", "ankur@creatorrise.com", "Personal Brand & Creator Economy Strategist",
         "Entrepreneur, author, and educator. Expert in personal branding, digital product monetization, student habits, and business storytelling.",
         "Personal Branding, Digital Course Architecture, Newsletter Monetization, High-Retention Talking Head", 10, 4.9, 410, 3499, [
            ("Creator Business & Monetization Blueprint", "Build a diversified creator economy income: cohorts, digital guides, high-converting newsletters, and brand equity.", 4, 60, 8999, ["Newsletter tech stack", "Pricing strategy", "Cohort launch plan"]),
            ("Personal Brand & Executive Presence Mastermind", "Complete cross-platform brand architecture: LinkedIn authority writing, long-form YouTube structure, and podcast syndication.", 8, 60, 16999, ["Executive content system", "Book launch strategy", "Keynote speaking guide"])
        ]),
        ("Dhruv Rathee", "dhruv@creatorrise.com", "Documentary Video & Educational Research Mentor",
         "Leading educational creator and documentary storyteller. Specializes in complex topic research, motion graphic pacing, and investigative scripting.",
         "Deep Topic Research, Motion Graphic Storyboarding, Fact-Checking Pipelines, Voiceover Pacing", 10, 4.9, 280, 3999, [
            ("Educational Video Scripting & Research Framework", "Step-by-step workflow for researching complex topics, finding credible citations, and organizing 20-minute video narratives.", 4, 60, 9999, ["Research methodology", "Citation verification", "Script blueprint"]),
            ("Documentary-Style Video Production Mastery", "End-to-end documentary video breakdown: visual asset sourcing, motion graphics coordination, and high-stakes storytelling.", 8, 60, 18999, ["Motion graphic storyboards", "Voice modulation", "Narrative tension arcs"])
        ]),
        ("Sourav Joshi", "sourav@creatorrise.com", "Daily Vlogging & Lifestyle Content Strategist",
         "India's biggest daily lifestyle vlogger. Built unmatched audience loyalty through genuine daily storytelling, family dynamics, and consistency.",
         "Daily Vlogging Cadence, Natural Camera Presence, Thumbnail Clickability, Family Content Dynamics", 6, 4.8, 195, 2499, [
            ("Daily Vlogging Consistency & Story Arc", "How to find engaging story angles every day without burnout, smartphone shooting tips, and quick mobile editing flows.", 3, 60, 5499, ["Daily cadence planner", "Mobile editing template", "Burnout prevention guide"]),
            ("Audience Connection & Community Retention", "Mastering relatable lifestyle narratives, managing audience comments, and turning casual viewers into loyal superfans.", 5, 60, 8999, ["Superfan loyalty loops", "Community management", "Thumbnail critique"])
        ]),
        ("Nisha Madhulika", "nisha@creatorrise.com", "Culinary Content & Overhead Videography Expert",
         "Pioneer of Indian recipe creators. Over 14M subscribers learning easy, pure-vegetarian cooking with clear step-by-step instructions.",
         "Top-Down Overhead Cooking Setup, Step-by-Step Recipe Clarity, Vegetarian Cooking Niche, Calm Voiceover", 12, 4.9, 260, 1999, [
            ("Food Video Production & Overhead Setup", "Overhead camera rig setup, lighting food so it looks delicious, and capturing sizzling audio on budget gear.", 3, 60, 4499, ["Lighting food guide", "ASMR audio techniques", "Overhead rig diagrams"]),
            ("Evergreen Recipe Channel Scaling Blueprint", "SEO strategies for recipe titles, seasonal festival content planning, and evergreen search traffic.", 5, 60, 7499, ["Seasonal festival calendar", "Evergreen keyword list", "Thumbnails that make people hungry"])
        ]),
    ]

    for m_name, m_email, m_title, m_bio, m_exp, m_yrs, m_rating, m_reviews, m_rate, m_pkgs in indian_mentors_data:
        u, _ = User.objects.get_or_create(
            email=m_email,
            defaults={'full_name': m_name, 'role': 'MENTOR'}
        )
        u.set_password('MentorPassword@123')
        u.save()

        mp, _ = MentorProfile.objects.get_or_create(
            user=u,
            defaults={
                'title': m_title, 'bio': m_bio, 'expertise': m_exp,
                'years_of_experience': m_yrs, 'rating': m_rating,
                'total_reviews': m_reviews, 'hourly_rate_inr': m_rate,
                'is_verified': True
            }
        )

        for p_title, p_desc, p_count, p_mins, p_price, p_feats in m_pkgs:
            MentorPackage.objects.get_or_create(
                mentor=mp,
                title=p_title,
                defaults={
                    'description': p_desc, 'session_count': p_count,
                    'duration_minutes': p_mins, 'price_inr': p_price,
                    'features': p_feats
                }
            )
    print("Seeded 6 Indian Demonstration Mentor Profiles & Packages.")

    # 8. Seed Roadmap for Demo Creator
    roadmap, _ = Roadmap.objects.get_or_create(
        user=creator_user,
        defaults={'current_stage': 'Stage 2: Content Creation & Retention Mastery', 'overall_progress_percentage': 45}
    )

    tasks_data = [
        ("Complete Creator DNA Assessment", "Define your niche, platforms, budget, and ambitious creator goals.", "FOUNDATIONS", 1, True),
        ("Set Up YouTube Channel & Bio", "Configure custom URL, banner, keyword tags, and clear value proposition in description.", "FOUNDATIONS", 2, True),
        ("Publish First 5 Structured Shorts", "Apply the 3-second hook framework and examine initial retention graphs.", "CREATION", 3, True),
        ("Conduct First Retention Curve Audit", "Identify the exact timestamp drop-off points in your videos and refine pacing.", "CREATION", 4, False),
        ("Establish 3x Weekly Publishing Cadence", "Batch record on weekends and schedule uploads through the Content Calendar.", "GROWTH", 5, False),
        ("Reach 1,000 Subscribers & 4,000 Watch Hours", "Unlock YouTube Partner Program monetization and partner brand opportunities.", "MONETIZATION", 6, False),
    ]

    for title, desc, cat, order, comp in tasks_data:
        RoadmapTask.objects.get_or_create(
            user=creator_user, roadmap=roadmap, order=order,
            defaults={'title': title, 'description': desc, 'category': cat, 'is_completed': comp}
        )
    print("Seeded Creator Roadmap Tasks.")

    # 9. Seed Community Posts
    post1, _ = CommunityPost.objects.get_or_create(
        user=creator_user,
        title="How I improved my Shorts retention from 38% to 62% in 2 weeks",
        defaults={
            'content': "The biggest game changer for me was cutting out the 2-second intro. Instead of saying 'Hey guys', I start right in the middle of the action with an on-screen dilemma. What's working for your hooks recently?",
            'category': 'FEEDBACK',
            'likes_count': 24,
            'comments_count': 2,
            'is_pinned': True
        }
    )

    CommunityComment.objects.get_or_create(
        user=mentor_user,
        post=post1,
        defaults={'content': "Spot on, Rohan! Starting with a curiosity gap or contrarian visual cuts frame-1 bounce rate in half."}
    )

    # 10. Seed Initial Notification
    Notification.objects.get_or_create(
        user=creator_user,
        title="Welcome to CreatorRise!",
        defaults={
            'message': "Your Creator DNA assessment is active. Check your personalized courses in the Academy to begin learning.",
            'notification_type': 'SYSTEM',
            'is_read': False
        }
    )

    print("--- Database Seeding Completed Successfully ---")

if __name__ == '__main__':
    seed()
