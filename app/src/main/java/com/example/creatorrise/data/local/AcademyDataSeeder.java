package com.example.creatorrise.data.local;

import com.example.creatorrise.data.local.entity.CourseEntity;
import com.example.creatorrise.data.local.entity.DomainEntity;
import com.example.creatorrise.data.local.entity.LessonEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * Authoritative Academy Seed Content for CreatorRise Milestone 1.3.
 * Seeds all 8 original Master Courses and all 73 structured lessons.
 */
public class AcademyDataSeeder {

    public static List<DomainEntity> getInitialDomains() {
        return DomainSeeder.getInitial32Domains();
    }

    public static List<CourseEntity> getInitialCourses() {
        List<CourseEntity> courses = new ArrayList<>();

        courses.add(new CourseEntity(1,
                "Starting Your Creator Journey",
                "Learn the fundamentals of the creator economy, discover your niche, and build your 30-day creator launch plan.",
                "This comprehensive foundation course guides aspiring creators through the very beginning of their journey. Learn how modern creator platforms operate, discover your unique voice and strengths, select a high-demand niche, define your audience persona, and create a realistic, actionable 30-day roadmap.",
                "FOUNDATION", 8, 3.5f, "Beginner", "Foundation"));

        courses.add(new CourseEntity(2,
                "Social Media Account Creation",
                "Set up professional, secure creator accounts across YouTube, Instagram, and Facebook with optimized branding.",
                "Master professional account setup and branding. Learn step-by-step account configuration, high-converting bio writing, profile picture and banner design rules, platform-specific privacy protections, two-factor authentication, and brand security best practices.",
                "FOUNDATION", 8, 3.0f, "Beginner", "Setup"));

        courses.add(new CourseEntity(3,
                "Equipment and Accessories",
                "Select the right smartphones, cameras, microphones, lighting, and editing tools for your budget.",
                "Demystify creator hardware. Discover how to shoot cinematic video on affordable smartphones, choose reliable lavalier and condenser microphones, build dynamic lighting setups with natural light or softboxes, select stable tripods, and configure capable editing machines.",
                "PRODUCTION", 8, 4.0f, "All Levels", "Hardware"));

        courses.add(new CourseEntity(4,
                "Content Creation",
                "Master storytelling, scriptwriting, 3-second hooks, recording, editing, and thumbnail design.",
                "The core production masterclass. Learn ideation frameworks, audience research techniques, script templates (Hook, Retain, Payoff), smartphone and DSLR filming fundamentals, video editing pacing, sound design, high-CTR thumbnail psychology, and publish your first complete content piece.",
                "PRODUCTION", 10, 5.5f, "Intermediate", "Creation"));

        courses.add(new CourseEntity(5,
                "Publishing and Growth",
                "Understand recommendation algorithms, posting schedules, metadata, reach expansion, and collaborations.",
                "Unlock sustainable organic growth. Learn how recommendation engines evaluate watch time and engagement, determine optimal publishing windows, write searchable descriptions and tags, cultivate an active audience comment section, and execute strategic cross-promotions.",
                "GROWTH", 10, 5.0f, "Intermediate", "Growth"));

        courses.add(new CourseEntity(6,
                "Analytics",
                "Decode CTR, audience retention curves, impressions, watch time, and diagnose content performance.",
                "Transform numbers into actionable creative decisions. Dive into YouTube Studio and Instagram Insights, analyze audience drop-off graphs, diagnose low CTR versus low retention issues, identify viral outliers, and iterate your creative strategy with data.",
                "GROWTH", 10, 4.5f, "Advanced", "Analytics"));

        courses.add(new CourseEntity(7,
                "Monetization",
                "Build diversified revenue through ad programs, brand sponsorships, affiliate marketing, and digital products.",
                "Turn creative passion into recurring income. Master the YouTube Partner Program eligibility requirements, negotiate fair brand sponsorship rates, execute high-converting affiliate product recommendations, launch digital guides and courses, and structure creator taxes properly.",
                "BUSINESS", 9, 5.0f, "Advanced", "Revenue"));

        courses.add(new CourseEntity(8,
                "Building a Creator Business",
                "Scale from solo creator to business owner: personal branding, hiring, financial management, and long-term strategy.",
                "The ultimate creator entrepreneur roadmap. Shift from content creator to media business founder. Learn personal branding longevity, time management systems, hiring editors and thumbnail artists, contract negotiations, building thriving paid communities, and platform diversification.",
                "BUSINESS", 10, 6.0f, "Advanced", "Business"));

        return courses;
    }

    public static List<LessonEntity> getAll73Lessons(long[] courseIds) {
        List<LessonEntity> lessons = new ArrayList<>();
        if (courseIds == null || courseIds.length < 8) return lessons;

        lessons.addAll(getCourse1Lessons(courseIds[0]));
        lessons.addAll(getCourse2Lessons(courseIds[1]));
        lessons.addAll(getCourse3Lessons(courseIds[2]));
        lessons.addAll(getCourse4Lessons(courseIds[3]));
        lessons.addAll(getCourse5Lessons(courseIds[4]));
        lessons.addAll(getCourse6Lessons(courseIds[5]));
        lessons.addAll(getCourse7Lessons(courseIds[6]));
        lessons.addAll(getCourse8Lessons(courseIds[7]));

        return lessons;
    }

    // ==========================================
    // COURSE 1: Starting Your Creator Journey (8 Lessons)
    // ==========================================
    private static List<LessonEntity> getCourse1Lessons(long cId) {
        List<LessonEntity> l = new ArrayList<>();
        l.add(new LessonEntity(cId, "Module 1: Orientation", 1,
                "Introduction to the Creator Economy", 20,
                "Understand the global creator economy, historical evolution, and how digital creators build independent careers.",
                "1. Define the creator economy ecosystem: platforms, creators, audiences, and advertisers.\n2. Study the transition from traditional media gatekeepers to direct-to-consumer distribution.\n3. Identify the three core creator models: Ad-supported, Commerce-driven, and Community-funded.",
                "In Tech, creators like Marques Brownlee started in a bedroom with a webcam; in Education, creators teach coding to millions without a university broadcast.",
                "Waiting until you have perfect equipment before starting.",
                "",
                "Write down your core creative motivation in 3 sentences: Why do you want to create content?",
                "What is the primary shift that enabled the modern creator economy?",
                "Decentralized digital distribution direct to consumers|Expensive broadcast studio equipment|Celebrity agency representation only|Government broadcast mandates",
                0,
                "Digital platforms allow anyone with an internet connection to publish content directly to a global audience without gatekeepers."));

        l.add(new LessonEntity(cId, "Module 1: Orientation", 2,
                "Understanding Different Creator Platforms", 25,
                "Analyze YouTube, Instagram, LinkedIn, X, and TikTok: algorithm styles, formats, and audience expectations.",
                "1. Differentiate search-based discovery (YouTube, Google) from recommendation-feed discovery (Instagram Reels, TikTok).\n2. Differentiate ephemeral content (Stories) from evergreen content (searchable tutorials).\n3. Map your creative strengths to platform formats.",
                "If you enjoy deep analytical breakdowns, YouTube long-form is ideal; if you excel at rapid visual tips, Instagram Reels and YouTube Shorts are high-velocity channels.",
                "Attempting to launch simultaneously across 5 platforms with zero existing workflow.",
                "",
                "Select 1 primary platform and 1 secondary platform for your first 90 days.",
                "Which platform type provides the highest evergreen searchable lifespan for educational content?",
                "Shorts/Reels feed|Search-indexed long-form video platform (YouTube)|Ephemeral 24-hour stories|Live audio chat rooms",
                1,
                "Search-indexed platforms allow videos published years ago to continue accumulating views and subscribers organically."));

        l.add(new LessonEntity(cId, "Module 1: Orientation", 3,
                "Discovering Your Interests and Strengths", 20,
                "Audit your unique skills, lived experiences, technical abilities, and topics you could talk about for 50 hours.",
                "1. Conduct the 3-Circle Ikigai Audit: What you love, what you are good at, and what people seek help with.\n2. List 10 problems you have solved in your career, education, or personal life.\n3. Identify where your natural curiosity gives you an unfair learning advantage.",
                "If you work as an accountant and love fitness, your unique crossover is 'Financial wellness & smart budgeting for fitness enthusiasts'.",
                "Picking a topic solely because you saw someone else go viral with it, despite having zero personal interest.",
                "",
                "Complete your 3-Circle Skills Audit and identify 3 intersection topics.",
                "What is the biggest risk of choosing a content topic you have zero genuine interest in?",
                "Faster subscriber growth|Creator burnout and abandonment within 60 days|Too many sponsor inquiries|Algorithms penalizing varied interests",
                1,
                "Content creation is a marathon. Without intrinsic curiosity or interest, creators invariably burn out before compounding kicks in."));

        l.add(new LessonEntity(cId, "Module 2: Strategy", 4,
                "Choosing Your Creator Niche", 25,
                "Define your specific sub-niche, market differentiation, and competitive positioning within CreatorRise's 32 domains.",
                "1. Understand macro-niches vs. micro-niches (e.g. 'Fitness' vs. 'Home Calisthenics for Remote Workers').\n2. Research top 5 creators in your domain and identify unanswered audience questions.\n3. Formulate your Unique Value Proposition (UVP).",
                "In Cooking: Instead of generic recipes, focus on '15-minute high-protein Indian dorm meals under ₹100'.",
                "Being too broad (e.g. 'I make lifestyle videos about everything'). Broad channels struggle to build an initial core audience.",
                "",
                "Write your 1-sentence UVP: 'I help [Audience] achieve [Goal] without [Pain Point]'.",
                "Why is a specific micro-niche advantageous for a beginning creator?",
                "It immediately attracts brand sponsors worth millions|It establishes clear topical authority and makes audience self-selection instantaneous|It eliminates all need for video editing|Algorithms ban broad channels",
                1,
                "A specific niche immediately communicates who the content is for, making viewers far more likely to subscribe after watching one video."));

        l.add(new LessonEntity(cId, "Module 2: Strategy", 5,
                "Identifying Your Target Audience", 25,
                "Construct an empathetic audience persona: age, pain points, aspirations, media consumption habits, and language.",
                "1. Draft an avatar: Give your target viewer a name, occupation, daily routine, and top 3 creative frustrations.\n2. Identify where your audience spends time online (Reddit communities, YouTube comments, Discord).\n3. Speak directly to one person when recording.",
                "For a Coding channel: Your avatar is 'Rahul, 21, college student struggling with Data Structures who wants clear visual analogies, not dry academic slides'.",
                "Creating content for 'everyone'. When you speak to everyone, you resonate with no one.",
                "",
                "Write a 1-page persona profile of your ideal viewer including their daily struggle and content preference.",
                "When recording a video, who should you mentally visualize addressing?",
                "An auditorium of 10,000 critics|One specific person who represents your ideal audience avatar|The platform algorithm engineers|Nobody, focus on your camera screen",
                1,
                "Speaking to a single specific person creates natural, intimate, and conversational delivery that builds trust."));

        l.add(new LessonEntity(cId, "Module 2: Strategy", 6,
                "Setting Realistic Creator Goals", 20,
                "Establish input-based goals (controllable actions) versus output-based expectations (views, algorithm metrics).",
                "1. Distinguish input metrics (uploading 2 videos weekly, improving audio) from output metrics (getting 1,000 subscribers).\n2. Set a 90-day consistency contract with yourself.\n3. Define realistic growth milestones based on baseline industry averages.",
                "Goal: 'I will publish 12 well-researched videos in 60 days with 10% better audio each week', rather than 'I must get 10,000 subscribers next month'.",
                "Judging the quality of your early videos solely by day-one view counts.",
                "",
                "Commit to your 90-day input-based production schedule on paper.",
                "Which of the following is an input-based metric completely within your direct control?",
                "Number of views in the first 24 hours|Publishing 2 polished videos every Tuesday and Friday|Whether YouTube promotes your thumbnail|Subscriber count",
                1,
                "Input metrics depend entirely on your discipline and execution, protecting you from early algorithmic volatility."));

        l.add(new LessonEntity(cId, "Module 3: Launch Plan", 7,
                "Building Your Creator Identity", 20,
                "Craft your visual aesthetics, tone of voice, channel name, memorable catchphrases, and core values.",
                "1. Select your channel name: personal name vs. brand concept name.\n2. Choose 2 core brand colors and consistent font pairings.\n3. Define your delivery tone: Encouraging, Analytical, Energetic, or Calm.",
                "Veritasium uses clear, calm curiosity; MrBeast uses relentless high-energy pacing; Ali Abdaal uses friendly, structured productivity coaching.",
                "Changing your brand colors, channel name, and format every single week.",
                "",
                "Choose your channel name, 2 primary hex colors, and your primary vocal tone.",
                "What is the primary benefit of consistent visual branding across thumbnails and banners?",
                "It automatically boosts video resolution|It creates instant visual recognition in busy feeds|It bypasses copyright filters|It guarantees monetization approval",
                1,
                "Consistent visual cues enable viewers who enjoyed a previous video to immediately recognize your new uploads in the feed."));

        l.add(new LessonEntity(cId, "Module 3: Launch Plan", 8,
                "Creating Your First 30-Day Roadmap", 25,
                "Synthesize your strategy into a calendar: week 1 research, week 2 batch scripting, week 3 recording, week 4 launch.",
                "1. Week 1: 10 content ideas vetted through search volume.\n2. Week 2: Write 3 complete video scripts.\n3. Week 3: Record and batch edit all 3 videos.\n4. Week 4: Create thumbnails and schedule uploads.",
                "Batching work prevents the panic of having to write, shoot, and edit a video from scratch on upload day.",
                "Publishing video 1 with no plan for video 2, leading to multi-week gaps between uploads.",
                "",
                "Fill out your 30-day CreatorRise calendar with exact production deadlines.",
                "Why is batch recording multiple videos recommended for beginners?",
                "It reduces studio setup/lighting friction and creates a buffer against missed uploads|It increases video file compression|It tricks the algorithm into thinking you are live|It allows you to record without a microphone",
                0,
                "Setting up cameras, lights, and audio takes time. Batching allows you to record 2-3 videos in a single setup session."));

        return l;
    }

    // ==========================================
    // COURSE 2: Social Media Account Creation (8 Lessons)
    // ==========================================
    private static List<LessonEntity> getCourse2Lessons(long cId) {
        List<LessonEntity> l = new ArrayList<>();
        l.add(new LessonEntity(cId, "Module 1: Foundations", 1,
                "Understanding Social Media Platforms", 20,
                "Platform architectures, business models, monetization pathways, and user demographic profiles.",
                "1. Compare platform business incentives: YouTube wants long session time; Instagram wants frequent interactions.\n2. Review monetization thresholds and creator fund structures.\n3. Understand horizontal vs vertical aspect ratios.",
                "YouTube rewards 16:9 for deep learning and 9:16 Shorts for top-of-funnel reach; Instagram thrives on reels and carousel carousels.",
                "Uploading a horizontal 16:9 video onto Instagram Reels without proper vertical reframing.",
                "",
                "Create a comparison spreadsheet comparing your chosen platform's target audience with your avatar.",
                "What aspect ratio is required for modern vertical short-form video (Shorts, Reels)?",
                "16:9|4:3|9:16|1:1",
                2,
                "Vertical short-form video natively occupies full smartphone screens in 9:16 format (1080x1920 pixels)."));

        l.add(new LessonEntity(cId, "Module 1: Foundations", 2,
                "Creating a YouTube Channel", 25,
                "Step-by-step setup of a brand Google account, channel verification, custom handle, and default upload settings.",
                "1. Create a Google Brand Account instead of a personal email account for team access safety.\n2. Complete Phone Verification to unlock custom thumbnails and videos longer than 15 minutes.\n3. Configure channel keywords, default language, and upload defaults.",
                "A Brand Account allows you to invite future video editors or managers without handing over your personal email password.",
                "Using a personal Google account that mixes private family emails with channel administration.",
                "https://support.google.com/youtube/answer/1646861",
                "Complete step 1 and step 2 verification on your YouTube studio settings.",
                "Why must you complete Phone Verification on YouTube?",
                "To unlock custom thumbnail uploads and videos longer than 15 minutes|To automatically receive 10,000 views|To remove all platform ads|To get a verified checkmark instantly",
                0,
                "Unverified channels cannot upload custom thumbnails, severely crippling click-through rates."));

        l.add(new LessonEntity(cId, "Module 1: Foundations", 3,
                "Creating an Instagram Professional Account", 20,
                "Switching from personal to Creator account, connecting Facebook Pages, and enabling professional dashboard insights.",
                "1. Navigate to Settings > Account Type and switch to 'Creator'.\n2. Select your category (e.g. Video Creator, Education, Tech).\n3. Enable Instagram Insights and message filtering.",
                "A Creator account unlocks audio library licensing, demographic insights, and partnership labels.",
                "Keeping your account Private. Private accounts cannot be discovered by non-followers or recommended on the Explore page.",
                "https://help.instagram.com/502981923235522",
                "Switch your Instagram profile to a public Creator account and review your new Professional Dashboard.",
                "Which account type is required on Instagram to access audience demographic insights?",
                "Private Personal Account|Professional (Creator or Business) Account|Instagram Kids Account|Unverified Anonymous Account",
                1,
                "Professional accounts unlock comprehensive analytics including follower activity hours and demographic breakdowns."));

        l.add(new LessonEntity(cId, "Module 2: Profile Optimization", 4,
                "Understanding Facebook Pages and Professional Profiles", 20,
                "Setting up Facebook creator presence, professional mode for profiles, and cross-posting configuration.",
                "1. Understand Facebook Professional Mode vs Standalone Pages.\n2. Configure cross-posting from Instagram to Facebook automatically.\n3. Review Facebook Monetization policies and regional availability.",
                "Many Indian creators double their reach by automatically cross-publishing Instagram Reels to Facebook Reels with zero extra filming effort.",
                "Neglecting Facebook's massive regional language audience in Tier 2 and Tier 3 cities.",
                "https://www.facebook.com/creators",
                "Link your professional Instagram and Facebook pages inside Meta Business Suite.",
                "What is the key advantage of enabling Meta cross-posting?",
                "It renders videos in 8K resolution|It automatically distributes your reels to Facebook viewers without duplicate manual uploads|It removes negative comments|It pays you double ad revenue guaranteed",
                1,
                "Cross-posting distributes your vertical content across both ecosystems with a single tap."));

        l.add(new LessonEntity(cId, "Module 2: Profile Optimization", 5,
                "Optimizing Your Profile", 20,
                "Custom URLs, links in bio, contact email setup, and featured highlights organization.",
                "1. Claim your unique handle (@handle) across all primary platforms.\n2. Add a professional business inquiry email (never your recovery login email).\n3. Set up a clean, single-destination Link in Bio.",
                "Use a dedicated email like `contact.creatorname@gmail.com` visible on your channel about page.",
                "Displaying your private phone number or login email publicly on social media bios.",
                "",
                "Set up your public business email and clean up your link-in-bio hierarchy.",
                "Why should your public business email be different from your channel login email?",
                "To prevent phishing and account takeover attacks|To improve channel SEO rank|Because platforms ban public login emails|To get faster sponsor replies",
                0,
                "Separating public contact points from login credentials is an essential security hygiene practice."));

        l.add(new LessonEntity(cId, "Module 2: Profile Optimization", 6,
                "Creating a Professional Bio", 20,
                "The 3-part bio formula: Who you help, what proof/credibility you offer, and a single call-to-action (CTA).",
                "1. Line 1: Clear UVP statement.\n2. Line 2: Credibility marker or posting schedule (e.g. 'New video every Thursday').\n3. Line 3: Direct CTA pointing to your link.",
                "Bio Example: 'Helping college students master Python & AI | Ex-Google SWE | Download free roadmap below '",
                "Filling your bio with confusing quotes, zodiac signs, and 20 irrelevant emojis.",
                "",
                "Write your 150-character bio following the 3-part formula and paste it into your profile.",
                "What are the 3 essential components of a high-converting creator bio?",
                "Favorite quote, age, birthday|Who you help, credibility/schedule, and a single call to action|List of hobbies, hometown, favorite foods|Copyright warnings and disclaimers",
                1,
                "A clear bio tells new visitors immediately whether following you will benefit their life."));

        l.add(new LessonEntity(cId, "Module 3: Branding & Security", 7,
                "Profile Pictures, Banners, and Branding", 25,
                "High-contrast headshot photography, YouTube banner safe zones for mobile and TV, and icon aesthetics.",
                "1. Profile picture: High-contrast circular crop, clear lighting, smiling eye contact, clean solid background.\n2. YouTube Banner: Design inside the mobile safe area (1546 x 423 pixels).\n3. Keep consistent visual assets across all handles.",
                "Use tools like Canva to design clean banners with your upload schedule clearly visible in the central mobile zone.",
                "Placing crucial text on the extreme edges of YouTube banners, where it gets cropped on mobile phones.",
                "https://support.google.com/youtube/answer/2972003",
                "Design a high-contrast circular profile photo and a mobile-safe YouTube banner.",
                "What is the mobile safe zone dimension for YouTube channel banners?",
                "1920 x 1080 px|1546 x 423 px|500 x 500 px|3840 x 2160 px",
                1,
                "The 1546x423 central box ensures your channel title and schedule display perfectly across smartphones, tablets, and desktops."));

        l.add(new LessonEntity(cId, "Module 3: Branding & Security", 8,
                "Account Security and Best Practices", 25,
                "Two-factor authentication (2FA), authenticator apps, hardware security keys, and phishing defense.",
                "1. Turn on 2-Step Verification using an Authenticator app (Google Authenticator) instead of SMS.\n2. Generate and securely store printable backup recovery codes in a physical notebook.\n3. Learn to identify fake sponsor emails containing malicious PDF or `.scr` malware links.",
                "Real brands rarely send executable files (.zip, .exe, .scr) for sponsorship contracts; always inspect the sender domain.",
                "Clicking suspicious collaboration links or software testing offers from unknown Discord or email senders.",
                "https://safety.google/authentication/",
                "Enable app-based 2FA on your Google account and save 10 offline recovery codes.",
                "Why is app-based 2FA safer than SMS text message verification?",
                "SMS is vulnerable to SIM-swap attacks and network interception|SMS requires high-speed internet|Authenticator apps cost money|SMS is restricted by platform algorithms",
                0,
                "SIM-swapping allows hackers to redirect text messages to their own devices. Authenticator apps generate codes locally on your hardware."));

        return l;
    }

    // ==========================================
    // COURSE 3: Equipment and Accessories (8 Lessons)
    // ==========================================
    private static List<LessonEntity> getCourse3Lessons(long cId) {
        List<LessonEntity> l = new ArrayList<>();
        l.add(new LessonEntity(cId, "Module 1: Audio & Camera", 1,
                "Understanding Basic Creator Equipment", 25,
                "The audio-first principle: why audio quality matters more than 4K video, and essential gear categories.",
                "1. The 50/50 rule: Viewers tolerate 1080p video, but instantly click away from echoey, muffled audio.\n2. The 4 foundational gear pillars: Audio, Lighting, Stability, Camera.\n3. How to audit your current environment for natural advantages.",
                "A ₹1,500 lapel mic combined with a ₹12,000 smartphone will produce higher watch time than a ₹1,00,000 camera with built-in mic audio.",
                "Spending your entire budget on an expensive camera while recording audio on the camera's built-in microphone.",
                "",
                "Record a 10-second test clip in your room and identify echo or background noise issues.",
                "Which factor causes viewers to click away from educational videos faster than anything else?",
                "1080p instead of 4K video resolution|Poor, muffled, or echoey audio quality|Having only 2 camera angles|Absence of background RGB lighting",
                1,
                "Viewers can listen to content while multitasking, but harsh, distorted, or quiet audio causes immediate listening fatigue."));

        l.add(new LessonEntity(cId, "Module 1: Audio & Camera", 2,
                "Choosing a Smartphone for Content Creation", 25,
                "Maximizing modern phone sensors: 4K 30fps vs 60fps, exposure lock, third-party camera apps, and lens cleaning.",
                "1. Always clean your camera lens with a microfiber cloth before every shoot.\n2. Shoot with the primary rear camera, not the lower-quality front selfie camera.\n3. Lock auto-exposure (AE/AF Lock) to prevent annoying exposure hunting.\n4. Use 4K 24fps or 30fps for cinematic talking head video.",
                "Mid-range smartphones from Apple, Samsung, OnePlus, or Google Pixel capture broadcast-ready footage when given ample light.",
                "Recording in a dim room with auto-exposure pulsing every time your head moves.",
                "",
                "Practice locking exposure and white balance on your phone's native camera app.",
                "Why should you record talking-head content using the rear camera instead of the front selfie camera?",
                "The rear camera has a significantly larger sensor, sharper glass, and superior dynamic range|The front camera is banned by YouTube|The rear camera automatically adds AI subtitles|The front camera records upside down",
                0,
                "Rear smartphone sensors are significantly larger and capture far more light and detail than smaller selfie sensors."));

        l.add(new LessonEntity(cId, "Module 1: Audio & Camera", 3,
                "Cameras and Camera Accessories", 25,
                "Mirrorless vs DSLR cameras, prime vs zoom lenses, sensor sizes (Micro 4/3, APS-C, Full Frame), and dummy batteries.",
                "1. Understand sensor crop factors and low-light performance.\n2. The power of a fast prime lens (e.g. 16mm or 24mm f/1.8) for beautiful background blur (bokeh).\n3. Use a continuous AC dummy battery to prevent camera shutdown during long recording sessions.",
                "Popular creator workhorses: Sony ZV-E10, Canon M50 Mark II, or Sony A6400 with a Sigma 16mm f/1.4 lens.",
                "Buying an expensive camera body with a slow, dark kit lens (f/3.5-5.6) expecting cinematic blurry backgrounds.",
                "",
                "Research 2 entry-level mirrorless options and compare lens availability.",
                "What lens property produces the shallow depth of field (blurry background bokeh) favored by creators?",
                "A wide maximum aperture (such as f/1.4 or f/1.8)|A narrow aperture like f/16|A plastic lens hood|High digital zoom",
                0,
                "Lower f-stop numbers represent wider physical apertures, allowing more light in and creating shallow depth of field."));

        l.add(new LessonEntity(cId, "Module 1: Audio & Camera", 4,
                "Microphones and Audio Equipment", 25,
                "Lavalier mics, dynamic vs condenser mics, USB vs XLR setups, audio interfaces, and room acoustic treatment.",
                "1. Lavalier mics (clip-on): Excellent for mobility and consistent mouth proximity.\n2. USB Condenser mics (e.g. Blue Yeti, Rode NT-USB): Great for quiet, treated podcast desks.\n3. Dynamic mics (e.g. Shure SM7B, Samson Q2U): Superb off-axis noise rejection in untreated rooms.",
                "If recording in a noisy Indian apartment with traffic or ceiling fans, a dynamic microphone placed 3 inches from your mouth rejects background noise far better than a sensitive condenser.",
                "Placing a sensitive condenser microphone 3 feet away from your mouth with a ceiling fan spinning on high.",
                "",
                "Test mic positioning at 3 inches vs 2 feet and compare the background noise level.",
                "Which type of microphone is best suited for an untreated room with background noise?",
                "Omnidirectional condenser microphone|Dynamic microphone with cardioid pickup pattern|Camera built-in microphone|Laptop internal microphone",
                1,
                "Dynamic cardioid microphones require close proximity and reject ambient room noise and reverberation exceptionally well."));

        l.add(new LessonEntity(cId, "Module 2: Lighting & Support", 5,
                "Lighting Equipment", 25,
                "3-point lighting principles: Key light, fill light, backlight/hair light, softboxes, diffusion, and color temperature.",
                "1. Key Light: Your primary light source, placed at a 45-degree angle to your face.\n2. Diffusion: Softboxes and diffusion panels turn harsh pinpoint shadows into flattering, soft creator lighting.\n3. Color Temperature: Match your key light to 5600K (Daylight) or 3200K (Warm).",
                "Budget setup: Place your desk directly facing a large window with sheer white curtains as a free, beautiful giant softbox.",
                "Sitting with a bright window directly behind your back, rendering your face a dark silhouette.",
                "",
                "Position a single soft light source 45 degrees from your nose and check for soft shadows across your cheek.",
                "What is the primary function of a softbox or diffusion dome on a creator key light?",
                "To increase electrical power|To soften harsh shadows and create flattering, even light across the face|To change light from blue to green|To turn off the camera automatically",
                1,
                "Diffusion spreads the light rays across a larger surface area, wrapping around facial features and softening shadow edges."));

        l.add(new LessonEntity(cId, "Module 2: Lighting & Support", 6,
                "Tripods and Stabilization", 20,
                "Desktop tripods, heavy-duty floor tripods, phone clamps, motorized gimbals, and overhead desk rigs.",
                "1. Essential floor tripods: Aluminum vs carbon fiber; ball head vs fluid video head.\n2. Overhead rigs: Essential for cooking, unboxing, drawing, and crafting tutorials.\n3. Position the camera at eye level to establish peer-to-peer rapport with viewers.",
                "A simple ₹800 heavy-duty phone clamp and tripod eliminates handheld shakes and frees your hands to gesture naturally.",
                "Positioning your camera looking upward from your lap, showing unflattering nostril angles and ceiling fans.",
                "",
                "Adjust your camera mount so the lens aligns horizontally with your eye level.",
                "Where should your camera lens ideally be positioned when recording talking-head educational videos?",
                "At waist level looking up|Directly at eye level to establish natural eye contact|Above your head looking down at your forehead|On the floor",
                1,
                "Eye-level framing mirrors natural human conversation, fostering emotional connection and perceived authority."));

        l.add(new LessonEntity(cId, "Module 3: Post-Production Gear", 7,
                "Editing Devices and Accessories", 25,
                "Computer hardware specs for video editing: CPU multi-core performance, GPU acceleration, RAM (16GB+), and fast SSDs.",
                "1. RAM requirements: 16GB minimum for smooth 1080p editing; 32GB recommended for 4K timeline rendering.\n2. Storage: Fast NVMe external SSD (e.g. Samsung T7) for editing project files without timeline stutters.\n3. Mobile editing devices: Modern iPads and iPhones handle 4K 10-bit ProRes timelines using CapCut or VN.",
                "Apple Silicon Macs (M1/M2/M3) offer hardware video decode engines that edit 4K H.264/HEVC footage with zero fan noise.",
                "Editing high-resolution 4K video files off an old, slow 5400 RPM spinning mechanical hard drive.",
                "",
                "Check your current computer or phone specs against minimum timeline editing requirements.",
                "What is the recommended minimum RAM for a smooth desktop video editing experience in 2026?",
                "4 GB|8 GB|16 GB|128 GB",
                2,
                "16GB allows modern NLE software (Premiere Pro, DaVinci Resolve) to cache video frames without crashing the operating system."));

        l.add(new LessonEntity(cId, "Module 3: Post-Production Gear", 8,
                "Budget-Based Equipment Selection", 25,
                "Building realistic creator kits across 3 Indian rupee tiers: ₹0 Zero Budget, ₹10,000 Starter Kit, ₹50,000 Pro Kit.",
                "1. Tier 1 (₹0 Budget): Existing smartphone + Window daylight + Wired earphone mic + Book stack stand.\n2. Tier 2 (₹10,000 Starter): Boya BY-M1 lavalier mic (₹800) + Digitek Ring Light/Softbox (₹2,500) + Tripod (₹1,500) + CapCut Free.\n3. Tier 3 (₹50,000 Semi-Pro): DJI Mic / Rode Wireless ME (₹15,000) + Godox SL60W LED Light with Softbox (₹12,000) + Heavy duty C-stand + Secondary smartphone/camera.",
                "Begin with the ₹0 or ₹10,000 kit. Upgrade gear ONLY when your current equipment directly limits your ability to tell a better story.",
                "Taking high-interest consumer loans to buy expensive camera gear before publishing your first 10 videos.",
                "",
                "Audit your Creator DNA budget tier and write down your exact shopping list within your budget limit.",
                "What is the most effective approach to creator equipment upgrades?",
                "Borrow money immediately for the most expensive cinema camera|Start with available equipment and reinvest revenue into specific audio/lighting bottlenecks|Never upgrade equipment ever|Buy gear based on whatever an influencer tells you to buy",
                1,
                "Bootstrapping ensures that your skills, storytelling, and audience validate your business before you deploy substantial capital."));

        return l;
    }

    // ==========================================
    // COURSE 4: Content Creation (10 Lessons)
    // ==========================================
    private static List<LessonEntity> getCourse4Lessons(long cId) {
        List<LessonEntity> l = new ArrayList<>();
        l.add(new LessonEntity(cId, "Module 1: Ideation & Research", 1,
                "Understanding Content Formats", 25,
                "Short-form vs long-form video, carousels, livestreams, podcasts, and matching format to audience intent.",
                "1. Short-form (15-60s): Discovery, broad reach, emotional hook, single takeaway.\n2. Long-form (8-20 mins): Deep education, community trust, high watch time, multiple monetization points.\n3. Hybrid model: Use short-form as an acquisition funnel to your comprehensive long-form videos.",
                "In Fitness: A 30-second Reel shows '3 common pushup mistakes', with a link to a full 15-minute 'Complete Upper Body Calisthenics Masterclass'.",
                "Treating short-form video simply as a chopped-up lazy excerpt of long-form without re-hooking the viewer.",
                "",
                "Outline how one core concept can be adapted into 1 long video and 3 distinct short clips.",
                "What is the primary strategic role of vertical short-form video in a modern creator's funnel?",
                "Long-term deep trust building|Top-of-funnel discovery and audience acquisition|Selling high-ticket $5,000 consulting courses|Recording 2-hour software tutorials",
                1,
                "Shorts and Reels excel at reaching new viewers who have never heard of you, funneling them to your core channel."));

        l.add(new LessonEntity(cId, "Module 1: Ideation & Research", 2,
                "Finding Content Ideas", 25,
                "Predictable ideation frameworks: competitor gap analysis, search suggestions, comment mining, and personal failures.",
                "1. YouTube Autocomplete & Google Trends: Discover exact phrases real people type into search bars.\n2. Comment mining: Look at the top 10 videos in your niche and read 3-star questions in comments.\n3. The Curated Archive: Maintain a Notion/Google Keep swipe file with 50 video ideas at all times.",
                "Browse Reddit r/learnprogramming; look for questions asked 20 times this week. That is your next high-converting tutorial topic.",
                "Staring at a blank wall on filming day wondering what to record.",
                "https://trends.google.com",
                "Mine 10 high-interest questions from comment sections in your niche and log them in your idea bank.",
                "Where can you find proven audience demand for your next video topic?",
                "Guessing randomly while recording|Comment sections and unanswered questions on popular videos in your domain|Reading fiction novels|Platform terms of service agreements",
                1,
                "Audience comments reveal exact pain points, misunderstandings, and questions viewers actively want answered."));

        l.add(new LessonEntity(cId, "Module 1: Ideation & Research", 3,
                "Researching Your Audience", 25,
                "Topic validation, competitor view-to-subscriber ratios, search volume analysis, and sentiment analysis.",
                "1. Identify outlier videos: A channel with 10k subs whose video achieved 250k views has tapped an outlier idea.\n2. Analyze why the outlier succeeded: Was it the title framing, the thumbnail contrast, or novel topic timing?\n3. Synthesize research without plagiarizing: Add your personal perspective, case study, or regional context.",
                "If an American creator explains 'Roth IRA', an Indian financial creator can adapt the foundational principle to 'PPF & NPS for 20-somethings'.",
                "Copying someone else's script word-for-word. Audiences quickly spot plagiarism and report it.",
                "",
                "Find 3 outlier videos in your domain and write down why their titles captured outsized curiosity.",
                "What constitutes an 'outlier video' when researching competitors?",
                "A video that was banned by moderators|A video that accumulated 10x-50x more views than the channel's average subscriber base|A video that is 10 hours long|A video with zero comments",
                1,
                "Outliers indicate that the topic and packaging appealed far beyond the channel's existing subscriber base to the broad platform audience."));

        l.add(new LessonEntity(cId, "Module 2: Scripting & Delivery", 4,
                "Writing Scripts and Planning Content", 30,
                "The 3-act creator script structure: Hook (0-15s), Retention Body (beats and visual changes), Payoff/CTA (conclusion).",
                "1. Write for the ear, not the eye: Use short sentences, conversational vocabulary, and dynamic transitions.\n2. The Two-Column Script: Left column audio/dialogue; Right column visual/B-roll instructions.\n3. Cut the fluff: Delete introductory 'Hey guys, welcome back to my channel' ramblings.",
                "Script beats: Introduce problem (0-10s) -> Promise specific solution (10-20s) -> Deliver tip 1 with on-screen graphic (20-90s) -> Deliver tip 2 -> Call to action.",
                "Writing long academic paragraphs that sound stiff, robotic, and unnatural when spoken out loud.",
                "",
                "Write a complete two-column script for a 3-minute video using Hook, Body, and Payoff.",
                "What should be eliminated from the first 10 seconds of a modern educational video script?",
                "The problem definition|Generic intros like 'Hey guys, today I am going to talk about...'|The video hook|The title topic",
                1,
                "Every second spent on generic pleasantries costs you 30-50% of your audience retention in the critical first moments."));

        l.add(new LessonEntity(cId, "Module 2: Scripting & Delivery", 5,
                "Creating Strong Hooks", 30,
                "The 3-second rule: Visual hooks, auditory hooks, curiosity gaps, and subverting expectations.",
                "1. The Visual Hook: Start with movement, a surprising object, or the end result right in frame 1.\n2. The Auditory Hook: First sentence must create a curiosity gap (e.g. 'Most people waste ₹50,000 on camera gear... here is why').\n3. Match Thumbnail to Hook: Reassure the viewer within 3 seconds that they clicked the right video.",
                "Bad hook: 'In this video I will review the iPhone 15'. Great hook: 'I used the iPhone 15 camera underwater for 30 days... here is what broke'.",
                "Using clickbait in the thumbnail that is never mentioned or resolved in the first 30 seconds of the video.",
                "",
                "Write 5 alternative hook variations for your next video and test them with a friend.",
                "What is the primary objective of a video hook?",
                "To summarize the entire 20-minute video in 1 second|To capture attention, establish the premise, and compel the viewer to keep watching|To ask the viewer to like and subscribe immediately|To display platform copyright notices",
                1,
                "A hook buys you the next 30 seconds of attention by proving your video will deliver on the thumbnail's promise."));

        l.add(new LessonEntity(cId, "Module 3: Filming & Editing", 6,
                "Recording High-Quality Videos", 30,
                "On-camera confidence, teleprompters vs bullet points, room preparation, clean audio gain staging, and B-roll capture.",
                "1. Bullet-point method: Look at bullet 1 -> Look at lens -> Speak thought -> Pause -> Look at bullet 2. Edit out the pauses.\n2. Gain staging: Keep your audio peaks between -12dB and -6dB to avoid digital clipping.\n3. B-Roll rule: Film 3 B-roll cutaway shots for every 1 talking head point to keep visual pacing fast.",
                "When speaking, imagine looking through the lens into the eyes of a close friend sitting 4 feet across from you.",
                "Looking at yourself on the phone's flip screen instead of directly into the camera lens.",
                "",
                "Record a 2-minute video looking directly into the lens and check your audio levels on your editor timeline.",
                "Where should your audio meter ideally peak when recording vocal dialogue?",
                "At +6 dB (in the red zone)|Between -12 dB and -6 dB (clean green/yellow zone)|At -45 dB (barely audible whisper)|At 0 dB flatline",
                1,
                "Peaking between -12dB and -6dB gives you ample headroom without introducing harsh digital distortion or background noise amplification."));

        l.add(new LessonEntity(cId, "Module 3: Filming & Editing", 7,
                "Video Editing Fundamentals", 30,
                "J-cuts, L-cuts, jump cuts, visual pacing, sound effects (SFX), background music balancing, and color correction.",
                "1. The A-Roll Rough Cut: Slice away all 'umms', long breaths, pauses, and repeated sentences.\n2. J-Cuts and L-Cuts: Let audio lead video transitions for seamless conversational flow.\n3. Music Balancing: Keep background music at -22dB to -26dB so dialogue remains crystal clear.\n4. Visual resets: Change camera zoom, graphic, or angle every 4-8 seconds.",
                "Free mobile/desktop editors: CapCut, DaVinci Resolve (Free), VN Editor, and Adobe Premiere Pro.",
                "Making background music so loud that viewers struggle to understand what you are saying.",
                "",
                "Edit a 60-second clip incorporating 3 jump cuts, 1 text overlay graphic, and balanced background music.",
                "What is an 'L-Cut' in video editing?",
                "Deleting all left-side video tracks|An audio transition where dialogue continues playing over the next incoming video clip|Cutting only letter-L shapes in captions|A technique that lowers video resolution",
                1,
                "L-cuts create smooth, cinematic transitions by allowing dialogue from the previous scene to linger over the next visual shot."));

        l.add(new LessonEntity(cId, "Module 4: Packaging & Launch", 8,
                "Thumbnails, Titles, and Captions", 30,
                "Click-Through Rate (CTR) psychology, the Rule of Thirds, facial expressions, contrasting colors, and 50-character titles.",
                "1. The Thumbnail + Title Marriage: The title asks a question; the thumbnail shows the emotional reaction.\n2. Clean composition: Maximum 3 visual elements per thumbnail (e.g. Face + Object + 3 words of text).\n3. High color contrast: Use complementary background colors (Yellow on Dark Blue, Neon Green on Black).\n4. Mobile testing: Always shrink your thumbnail down to 10% scale to ensure readability on small phone screens.",
                "Title: 'I Tested the Cheapest Drone on Amazon'. Thumbnail: Shocked face holding broken plastic propeller with text '₹1,999 REGRET?'.",
                "Writing 15 words of tiny paragraph text on your thumbnail that nobody can read on a smartphone.",
                "",
                "Design 2 contrasting thumbnail concepts for your next video in Canva and test them at 10% scale.",
                "Why should you test thumbnail designs at tiny 10% smartphone scale before publishing?",
                "Over 75% of platform views occur on mobile screens where thumbnails appear tiny in feeds|To see if the image converts into black and white|To test printer ink levels|To submit to thumbnail patent offices",
                0,
                "If a thumbnail is illegible or confusing at 1-inch scale on a phone screen, viewers will scroll straight past it."));

        l.add(new LessonEntity(cId, "Module 4: Packaging & Launch", 9,
                "Storytelling and Audience Retention", 30,
                "The hero's journey in education, open loops, narrative stakes, tension release, and pacing charts.",
                "1. Open Loops: Tease a crucial revelation that will only be unlocked at the end of the video.\n2. Stakes: Explain what the viewer stands to lose if they ignore this advice.\n3. Micro-payoffs: Reward the viewer with an actionable win every 90 seconds to reset their dopamine attention loop.",
                "Story formula: 'I spent 6 months failing at X, until I discovered this 1 counterintuitive rule that changed everything.'",
                "Presenting educational information as a dry Wikipedia textbook reading with zero personal narrative.",
                "",
                "Identify where you can insert 2 'open loops' into your video script to boost mid-video retention.",
                "What is an 'open loop' in video storytelling?",
                "A video that plays in an infinite repeating loop on Instagram|Introducing an intriguing question or promise early in the video and delaying the answer until later|An unfinished audio cable connection|A circular visual graphic in the corner",
                1,
                "Open loops create psychological curiosity that motivates viewers to stay engaged through the middle of the video."));

        l.add(new LessonEntity(cId, "Module 4: Packaging & Launch", 10,
                "Creating Your First Complete Content Piece", 35,
                "End-to-end integration: Taking a video from idea to script, filming, editing, thumbnail design, packaging, and publishing.",
                "1. Complete pre-flight checklist: Clean lens, audio levels checked, lighting positioned, script loaded.\n2. Film A-roll and capture corresponding B-roll cutaways.\n3. Edit with pacing cuts, text overlays, and sound design.\n4. Design mobile-tested thumbnail and write title.\n5. Upload and configure tags, chapters, and pinned comment.",
                "Celebrate publishing video 1! Your 1st video does not need to be a masterpiece; it only needs to be finished and published.",
                "Spending 3 months obsessing over editing your first video and never pressing 'Publish'.",
                "",
                "Publish your first complete video to your channel and celebrate your milestone in CreatorRise!",
                "What is the single most important metric of success for your very first published video?",
                "Getting 1 million views in 1 hour|Completing the entire creative pipeline and pressing Publish to break the fear barrier|Securing a ₹5,00,000 brand deal immediately|Receiving a verified creator plaque",
                1,
                "The psychological barrier of publishing video 1 is the hardest hurdle. Once published, you are officially an active creator."));

        return l;
    }

    // ==========================================
    // COURSE 5: Publishing and Growth (10 Lessons)
    // ==========================================
    private static List<LessonEntity> getCourse5Lessons(long cId) {
        List<LessonEntity> l = new ArrayList<>();
        l.add(new LessonEntity(cId, "Module 1: Algorithms & Timing", 1,
                "Understanding Platform Algorithms", 25,
                "How recommendation AI works: satisfaction signals, click-through rate (CTR), average percentage viewed (APV), and survey responses.",
                "1. The algorithm is not a gatekeeper; it is an audience mirror reflecting viewer satisfaction.\n2. The two primary algorithm levers: Getting people to click (CTR) and keeping people watching (Retention/APV).\n3. Platform goals: Maximize viewer session satisfaction so users return tomorrow.",
                "If 100 people see your thumbnail and 8 click, your CTR is 8%. If they watch 6 minutes of an 8-minute video, your APV is 75%. That video will be recommended widely.",
                "Blaming 'the algorithm' for suppressing your video when analytics show an 80% viewer drop-off in the first 10 seconds.",
                "",
                "Check your top 3 videos' CTR and average percentage viewed in YouTube Studio.",
                "What do modern recommendation algorithms primarily prioritize when deciding which videos to suggest?",
                "The creator's subscriber count|Viewer satisfaction signals (high CTR combined with long watch time and retention)|How much money the creator spent on cameras|The file size of the video upload",
                1,
                "Algorithms exist to serve viewers the videos they find most satisfying and engaging, regardless of channel size."));

        l.add(new LessonEntity(cId, "Module 1: Algorithms & Timing", 2,
                "Content Publishing Strategies", 25,
                "Long-term distribution strategies: The Hero-Hub-Help model, episodic series, and content repurposing workflows.",
                "1. Help Content (Evergreen search): Answers specific questions (e.g. 'How to fix audio echo').\n2. Hub Content (Core community): Regular weekly episodic content that keeps core fans returning.\n3. Hero Content (Broad viral swings): High-effort, broad appeal tentpole events.",
                "A Cooking channel: Help = 'How to chop onions fast'; Hub = 'Weekly Sunday Meal Prep'; Hero = 'I Ate Like Virat Kohli for 30 Days'.",
                "Publishing only random one-off videos with no thematic connection between them.",
                "",
                "Categorize your next 6 content ideas into Help, Hub, and Hero buckets.",
                "In the Hero-Hub-Help framework, what is the purpose of 'Help' content?",
                "To create multi-million dollar brand events|To provide searchable, evergreen answers that consistently attract new search traffic|To stream live for 24 hours|To post memes on Twitter",
                1,
                "Help content captures users searching for answers on Google and YouTube every single day of the year."));

        l.add(new LessonEntity(cId, "Module 1: Algorithms & Timing", 3,
                "Choosing Posting Times", 20,
                "Analyzing audience peak activity hours, regional timezone differences, and initial upload velocity.",
                "1. Open YouTube Studio > Analytics > Audience > 'When your viewers are on YouTube'.\n2. Publish 2 hours before your audience's peak activity window to allow processing and initial indexation.\n3. For working professionals: Peak viewing is 7:30 PM - 10:30 PM weekdays and Sunday mornings.",
                "If your peak viewer activity is 8:00 PM, schedule your video for publication at 6:00 PM.",
                "Publishing educational videos at 3:00 AM when your entire target demographic is asleep.",
                "",
                "Inspect your platform audience activity graph and identify your optimal 2-hour publishing window.",
                "Why should you publish 1-2 hours before your audience's peak activity window?",
                "To give high-definition video processing time to complete and allow the notification engine to seed the upload before peak traffic arrives|To trick the algorithm clock|Because platforms shut down servers during peak hours|To avoid paying peak upload fees",
                0,
                "Publishing slightly early guarantees 1080p/4K processing is complete when your viewers open the app."));

        l.add(new LessonEntity(cId, "Module 2: Discovery & SEO", 4,
                "Hashtags, Keywords, and Descriptions", 25,
                "Metadata optimization, keyword research, natural language descriptions, and timestamp chaptering.",
                "1. Write descriptions for humans first and search engines second: summarize key concepts naturally.\n2. Use video chapters/timestamps: Chapters appear directly in Google search results, multiplying reach.\n3. Hashtags: Use 3-5 relevant niche hashtags; avoid stuffing 50 generic tags.",
                "Include exact phrases in the first 2 lines of your description (e.g. 'In this tutorial, learn how to edit videos in CapCut for beginners').",
                "Stuffing 100 unrelated keywords and tags into your video description, which violates spam policies.",
                "",
                "Write an optimized 3-paragraph video description with 5 timestamp chapters for your upcoming video.",
                "What is the primary benefit of adding timestamp chapters to educational YouTube videos?",
                "It disables viewer comments|Chapters index directly in Google Search results and enhance viewer navigation satisfaction|It speeds up video rendering|It automatically generates subtitles in 50 languages",
                1,
                "Google Search displays individual video chapter cards for relevant queries, driving continuous organic search clicks."));

        l.add(new LessonEntity(cId, "Module 2: Discovery & SEO", 5,
                "Building a Consistent Posting Schedule", 20,
                "Pacing your energy, building a 3-video buffer, avoiding burnout, and establishing publishing rhythm.",
                "1. Consistency beats intensity: 1 quality video weekly for 2 years beats 7 videos in 1 week followed by silence.\n2. The Buffer System: Never publish your last finished video; maintain a 2-video reserve for emergencies.\n3. Communicate your schedule clearly to your audience in your banner and bio.",
                "Choose a realistic cadence: 'New video every Sunday at 10 AM IST'. Consistency trains viewers to anticipate your content.",
                "Setting an unsustainable schedule (like daily long-form videos) and crashing after 2 weeks.",
                "",
                "Establish your sustainable weekly publishing schedule and write it into your channel banner.",
                "What is a 'content buffer' in creator operations?",
                "A video file compressor|Having 2-3 completed videos ready to publish in reserve before release day|A physical foam shield on a microphone|A software firewall against spam comments",
                1,
                "A buffer protects you from missed deadlines caused by illness, technical glitches, or busy weeks."));

        l.add(new LessonEntity(cId, "Module 3: Engagement & Scaling", 6,
                "Audience Engagement", 20,
                "The first 60 minutes rule: Replying to early comments, pinning thought-provoking questions, and community polls.",
                "1. Reply to every comment in the first 2 hours after publishing to spark conversation threads.\n2. Pin a top comment with an open question (e.g. 'What is your biggest struggle with X? Let me know below!').\n3. Use YouTube Community tab polls and Instagram Question stickers between uploads.",
                "When viewers see a creator actively replying, they are 5x more likely to comment on future videos.",
                "Ignoring your comments section completely or replying with passive-aggressive remarks to mild critique.",
                "",
                "Write a thought-provoking pinned comment question for your next video upload.",
                "Why is responding to early comments within the first 2 hours beneficial?",
                "It stimulates active conversation threads, signaling high viewer engagement to the platform|It increases video playback speed|It automatically disables platform ads|It triggers verified partner status",
                0,
                "Active comment sections indicate an engaged community, which positive algorithmic signals reward."));

        l.add(new LessonEntity(cId, "Module 3: Engagement & Scaling", 7,
                "Increasing Reach and Discoverability", 25,
                "Trend hijacking, reactive content, remixing popular audio, and cross-platform distribution.",
                "1. Trend analysis: Identify cultural moments or major industry news and explain what it means for your niche.\n2. Fast turnaround: A reactive video published within 24 hours of breaking news captures outsized search curiosity.\n3. Anchor reactive videos with evergreen education so they continue providing value long after the trend passes.",
                "When a new AI model launches, Tech creators who publish 'What this means for software engineers' within 24 hours capture massive surge traffic.",
                "Chasing irrelevant celebrity gossip that has zero connection to your creator niche.",
                "",
                "Identify 1 emerging trend or news topic in your domain and outline a fast-turnaround video angle.",
                "What is the danger of chasing trends that have no connection to your core niche?",
                "You attract viewers who will never watch your core content, causing long-term retention to drop|Platform algorithms ban trending hashtags|Videos render in lower resolution|Your channel banner disappears",
                0,
                "Out-of-niche viral spikes produce 'ghost subscribers' who ignore your regular uploads, damaging future click-through rates."));

        l.add(new LessonEntity(cId, "Module 3: Engagement & Scaling", 8,
                "Collaborations and Cross-Promotion", 25,
                "Strategic peer collaborations, guest appearances, podcast interviews, and shared creative challenges.",
                "1. Find peers at your level: Collaborate with creators in your subscriber tier (e.g. both have 2,000-5,000 subs).\n2. Crossover niches: A personal finance creator collaborating with a tech reviewer ('Best budget laptops for side hustles').\n3. Genuine value: Never pitch a collaboration asking what they can do for you; pitch a killer video idea that benefits their audience.",
                "Host a friendly challenge: 'I trained like an Olympic boxer for 7 days with [Creator]' where both channels upload complementary parts.",
                "Cold DMing huge creators with 1M followers begging for a shoutout without offering any value.",
                "",
                "Identify 3 peer creators in complementary niches and draft a win-win collaboration concept.",
                "When pitching a collaboration to a peer creator, what should your pitch emphasize?",
                "How many subscribers they can give you|A compelling video concept that provides immense value and entertainment to their audience|Asking for money to appear on their channel|Listing your personal financial problems",
                1,
                "Win-win proposals focused on high-quality content for both audiences are warmly welcomed by professional creators."));

        l.add(new LessonEntity(cId, "Module 4: Sustainable Growth", 9,
                "Understanding Content Performance", 25,
                "Evaluating view velocity, traffic sources (Browse vs Search vs Suggested), and audience retention decay curves.",
                "1. Browse Features: Views from the YouTube home feed; driven by high CTR and broad topic curiosity.\n2. Suggested Videos: Views from the sidebar next to related videos; driven by topic similarity and high watch time.\n3. YouTube Search: Views from typed queries; driven by SEO titles, keywords, and accurate problem solving.",
                "If 80% of your views come from Search, your channel has strong evergreen utility; if 80% comes from Browse, your packaging is highly compelling.",
                "Judging a search-focused educational video as a 'failure' because it only got 50 views on day one.",
                "",
                "Review the Traffic Sources report in your analytics for your top-performing video.",
                "Which platform traffic source indicates that your video is being discovered by people actively seeking solutions to a problem?",
                "YouTube Search|Direct URL clicks|Notifications feed|External embed links",
                0,
                "Search traffic represents high-intent viewers who specifically typed a question into the search bar."));

        l.add(new LessonEntity(cId, "Module 4: Sustainable Growth", 10,
                "Sustainable Growth Strategies", 25,
                "Long-term creative stamina, compounding returns, managing creative dry spells, and avoiding toxic comparison.",
                "1. The 1% Improvement Rule: Improve 1 small thing in every video (audio, lighting, hook, editing pacing, or storytelling).\n2. Compounding returns: In year 1, growth feels slow; in year 2 and 3, your back catalog of 100 videos works for you 24/7.\n3. Protect your mental health: Unfollow vanity metric obsessives and focus strictly on your creative craftsmanship.",
                "If you improve by 1% on every video, after 100 videos your production and storytelling quality is 2.7x better than when you started.",
                "Comparing your day 30 with someone else's year 10.",
                "",
                "Write down 3 specific production skills you will deliberately improve over your next 10 videos.",
                "What is the mathematical compound effect of focusing on 1% incremental improvement on every video?",
                "Skills and production quality compound dramatically over 50-100 videos|It causes timeline rendering to slow down|Video file sizes shrink by 99%|Platforms delete older videos automatically",
                0,
                "Continuous tiny iterations compound into mastery, separating persistent creators from those who plateau."));

        return l;
    }

    // ==========================================
    // COURSE 6: Analytics (10 Lessons)
    // ==========================================
    private static List<LessonEntity> getCourse6Lessons(long cId) {
        List<LessonEntity> l = new ArrayList<>();
        l.add(new LessonEntity(cId, "Module 1: Core Metrics", 1,
                "Introduction to Creator Analytics", 20,
                "Navigating YouTube Studio and Meta Professional Insights, reading graphs, and filtering date ranges.",
                "1. Understand the 3 main analytical lenses: Overview (Reach), Content (Engagement), and Audience (Demographics).\n2. Choose the right time horizons: 28-day vs 90-day vs Lifetime analysis.\n3. Real-time view charts: Tracking immediate 48-hour velocity after upload.",
                "Do not panic over 24-hour fluctuations; look for multi-month trendlines in your analytics dashboard.",
                "Obsessively refreshing real-time analytics every 30 seconds after publishing.",
                "",
                "Open your analytics dashboard and set your date filter to Last 90 Days.",
                "What is the primary danger of obsessing over 60-minute real-time analytics graphs?",
                "It causes screen burn-in on monitors|It induces emotional volatility and distracts from producing your next video|It lowers your channel's algorithmic rank|It resets your subscriber counter",
                1,
                "Real-time fluctuations reflect natural platform usage cycles. Focus your creative energy on long-term trends."));

        l.add(new LessonEntity(cId, "Module 1: Core Metrics", 2,
                "Understanding Views and Reach", 20,
                "Impressions vs unique viewers, reach funnels, and understanding how content spreads across platform feeds.",
                "1. Impressions: The number of times your thumbnail was shown on a screen for at least 1 second.\n2. Unique Viewers: The estimated number of distinct individuals who watched your content in a time period.\n3. The Funnel: 100,000 Impressions -> 6% CTR -> 6,000 Views -> 400 New Subscribers.",
                "If impressions are high but views are low, your thumbnail/title needs work; if impressions are low, the topic has niche appeal.",
                "Assuming low view count always means the video was badly edited, when the real issue was a low-CTR thumbnail.",
                "",
                "Calculate your channel's impression-to-view conversion funnel percentage.",
                "What does an 'Impression' measure on YouTube?",
                "A viewer who watched the entire video from start to finish|A thumbnail being displayed on a user's screen for at least 1 second with 50% visibility|A viewer leaving a positive comment|A user clicking the subscribe button",
                1,
                "Impressions track how many times the algorithm presented your packaging to potential viewers."));

        l.add(new LessonEntity(cId, "Module 1: Core Metrics", 3,
                "Impressions and Click-Through Rate", 25,
                "Interpreting CTR benchmarks (2% to 10%), impression surges, and diagnosing packaging performance.",
                "1. CTR Benchmarks: 2-4% is typical for broad recommendations; 5-8% is good; 10%+ is exceptional.\n2. Inverse CTR Law: As impressions surge to broader audiences, CTR naturally drops.\n3. A/B Testing: When a video underperforms in the first 6 hours, swap to a higher-contrast backup thumbnail.",
                "If your video gets 8% CTR with 500 impressions, but drops to 4.5% when impressions hit 50,000, that is normal and healthy.",
                "Changing a thumbnail that is already pulling a 9% CTR on a broad impression surge.",
                "",
                "Identify your highest-CTR video and write down why its packaging succeeded.",
                "What typically happens to Click-Through Rate when the algorithm begins recommending a video to a much broader audience?",
                "CTR rises to 100%|CTR naturally decreases as the thumbnail is shown to people with less specific interest in your channel|Video resolution drops|The title gets deleted",
                1,
                "Broad audiences have more varied interests, so a lower percentage click, even as total view volume increases."));

        l.add(new LessonEntity(cId, "Module 2: Retention & Watch Time", 4,
                "Watch Time and Audience Retention", 30,
                "Analyzing audience retention graphs: intros, spikes (rewinds), dips (drop-offs), and flatlines.",
                "1. Average Percentage Viewed (APV): A 50%+ retention rate on a 10-minute video is elite.\n2. The 30-Second Drop: If 40% leave in 30 seconds, your hook did not match your thumbnail.\n3. Dips: Indicate boring explanations or visual lulls; Spikes indicate funny moments or high-value diagrams that viewers replayed.",
                "Study retention dips to discover exactly what sentences or visual lulls caused viewers to click away, and eliminate them next time.",
                "Never looking at your audience retention curve and continuing to repeat the same 45-second boring intro in every video.",
                "",
                "Analyze the retention graph of your last video and locate your biggest retention drop-off.",
                "On an audience retention graph, what does a sudden downward dip indicate?",
                "A moment where a significant percentage of viewers got bored or confused and clicked away|A moment where viewers shared the video on WhatsApp|An audio volume increase|The start of a sponsor segment that viewers loved",
                0,
                "Dips pinpoint the exact seconds where your pacing faltered or your content failed to hold attention."));

        l.add(new LessonEntity(cId, "Module 2: Retention & Watch Time", 5,
                "Followers and Subscribers", 20,
                "Subscriber conversion rate, net subscriber velocity, and understanding the value of active vs passive subscribers.",
                "1. Conversion Rate: (New Subscribers / Total Views) * 100. Standard average is 1-3%.\n2. Focus on loyal active viewers: 10,000 engaged subscribers who watch every video are worth more than 500,000 inactive ghost subscribers.\n3. Study which specific video drove your highest net subscriber gain.",
                "Tutorials that deliver immense step-by-step clarity convert viewers into subscribers at 3x higher rates than generic vlogs.",
                "Buying fake subscribers or engaging in 'sub4sub' schemes, which permanently destroys channel recommendations.",
                "",
                "Calculate your subscriber conversion rate for your top 3 videos.",
                "Why are 'sub4sub' schemes or purchasing fake subscribers catastrophic for your channel?",
                "Fake accounts never watch your videos, signaling to the algorithm that your content is unappealing even to your own subscribers|It costs too little money|It forces your channel to upload daily|It changes your language settings",
                0,
                "When your own subscribers scroll past your new uploads without clicking, recommendation engines stop testing the video with new viewers."));

        l.add(new LessonEntity(cId, "Module 2: Retention & Watch Time", 6,
                "Engagement Rate", 20,
                "Likes, comments, shares, saves: How platforms weight engagement signals and how to encourage active participation.",
                "1. The Engagement Hierarchy: Shares > Saves > Meaningful Comments > Likes.\n2. Shares signal high real-world value: 'This was so good I must show my friend'.\n3. Saves signal utility: 'I need to reference this tutorial again tomorrow'.",
                "In Cooking or Coding: 'Save this reel so you have the exact syntax/ingredient measurements when you cook tonight'.",
                "Begging for likes every 60 seconds without delivering actual value that warrants a like.",
                "",
                "Design a specific 'Save this for later' call to action into your next tutorial script.",
                "Which engagement metric indicates the highest level of audience endorsement and shareability?",
                "Passive view count|User shares to external messaging apps or social feeds|Video duration|Audio bitrate",
                1,
                "When viewers share your content with friends, they become organic distribution ambassadors for your channel."));

        l.add(new LessonEntity(cId, "Module 3: Advanced Diagnosis", 7,
                "Understanding Audience Demographics", 20,
                "Age brackets, gender distribution, geographic regions, top languages, and viewer subtitle habits.",
                "1. Geography: Tier 1 countries (US, UK, Canada) pay 5x-10x higher AdSense CPMs than emerging markets.\n2. Age: Content catering to working adults (25-44) commands higher brand sponsorship budgets than kids' content.\n3. Subtitles: Adding English subtitles to Hindi videos expands your global reach to NRI and international audiences.",
                "If 30% of your Indian channel's viewers are in the US or UAE, your RPM will be substantially higher than average.",
                "Assuming your audience is identical to you without verifying the actual age and gender analytics data.",
                "",
                "Inspect your top 3 audience geographic regions and top viewer age brackets.",
                "Why is audience demographic age important for creator business monetization?",
                "Older adult demographics possess independent purchasing power, making them highly attractive to premium brand sponsors|Platforms ban viewers under 18|Older viewers type faster comments|It changes video compression",
                0,
                "Sponsors pay premium rates to reach audiences with disposable income who purchase software, financial tools, and consumer goods."));

        l.add(new LessonEntity(cId, "Module 3: Advanced Diagnosis", 8,
                "Identifying Successful Content", 25,
                "Finding patterns in your top 10% videos: Topic themes, editing pace, thumbnail styles, and title structures.",
                "1. The 80/20 rule: 20% of your videos will generate 80% of your channel's total views and revenue.\n2. Extract the formula: What specific problem, emotion, or visual treatment made those winners resonate?\n3. Double down: Create sequels, follow-up parts, or updated 2026 editions of your winning topics.",
                "If 'How to edit videos in CapCut' gets 50,000 views, immediately produce 'Top 5 CapCut text animation secrets' and 'CapCut color grading masterclass'.",
                "Finding a massive winner and then never touching that topic or format again.",
                "",
                "Identify your #1 best performing video and outline 3 logical follow-up videos expanding on that success.",
                "What should a creator do after identifying a breakout winning video on their channel?",
                "Delete the video to keep the channel clean|Double down by creating complementary follow-ups and sequels on that validated topic|Switch immediately to an unrelated niche|Stop uploading for 6 months",
                1,
                "Breakout videos prove audience demand. Creating sequels capitalizes on platform recommendation momentum."));

        l.add(new LessonEntity(cId, "Module 3: Advanced Diagnosis", 9,
                "Diagnosing Poor Performance", 25,
                "Troubleshooting underperforming videos: Low CTR vs low retention, thumbnail swaps, and objective self-audits.",
                "1. Diagnostic Quadrant:\n- Low CTR + High Retention: Packaging failure (Swap thumbnail and title immediately).\n- High CTR + Low Retention: Clickbait/Hook failure (The packaging promised something the video failed to deliver).\n- Low CTR + Low Retention: Topic mismatch or poor quality.\n- High CTR + High Retention: Outlier winner.",
                "If your video has 2.1% CTR but 65% retention, change your thumbnail and title! The content is great; the packaging is hiding it.",
                "Deleting a video because it performed poorly on day 1. Deleting videos harms channel metadata and watch time.",
                "",
                "Take an underperforming video and diagnose whether its primary bottleneck is Low CTR or Low Retention.",
                "If a video has exceptional 65% retention but a terrible 1.8% CTR, what is the correct corrective action?",
                "Delete the video immediately|Change the thumbnail and title packaging to make it more compelling and clickable|Re-record the entire video from scratch|Complain to customer support",
                1,
                "High retention proves viewers who clicked loved the video. A fresh thumbnail gives the video a second chance to win clicks."));

        l.add(new LessonEntity(cId, "Module 3: Advanced Diagnosis", 10,
                "Improving Your Content Strategy Using Analytics", 25,
                "Building an iterative data-informed feedback loop: Hypothesize -> Execute -> Measure -> Refine.",
                "1. Treat every video as an experiment with an explicit hypothesis (e.g. 'Adding sound effects will reduce 30-second drop-off').\n2. Measure the exact analytical metric corresponding to your test.\n3. Refine your production guidelines based on objective data rather than guesswork.",
                "Over 6 months, this scientific iteration turns amateur creators into broadcast-level media producers.",
                "Making random changes without tracking which specific change influenced the analytics.",
                "",
                "Formulate 1 specific hypothesis for your next video and document how you will measure its success in analytics.",
                "What is the core philosophy of data-informed content creation?",
                "Letting numbers dictate every word you say without creative passion|Using analytics as an objective mirror to identify bottlenecks and iteratively improve audience satisfaction|Ignoring all analytics completely|Only uploading when algorithms command you to",
                1,
                "Analytics provide objective feedback on where your storytelling succeeded or stumbled, guiding your creative improvement."));

        return l;
    }

    // ==========================================
    // COURSE 7: Monetization (9 Lessons)
    // ==========================================
    private static List<LessonEntity> getCourse7Lessons(long cId) {
        List<LessonEntity> l = new ArrayList<>();
        l.add(new LessonEntity(cId, "Module 1: Advertising & Platform Pay", 1,
                "Understanding Creator Monetization", 25,
                "The creator revenue ecosystem: Ad revenue, sponsorships, affiliate marketing, digital goods, and direct fan funding.",
                "1. The Revenue Pyramid: AdSense is the foundation; Brand deals are the accelerator; Owned digital products are the fortress.\n2. Diversification: Never rely 100% on platform ad share, which can fluctuate wildly based on seasonal advertiser budgets.\n3. The 1,000 True Fans principle: 1,000 fans paying ₹2,000/year creates a sustainable ₹20,00,000 creator business.",
                "A channel with only 10,000 subscribers selling a ₹1,500 coding course to 200 people makes ₹3,00,000 — far more than AdSense from 500k views.",
                "Waiting until you have 100,000 subscribers before thinking about monetization.",
                "",
                "Calculate your potential income across 3 diversified revenue streams based on your current audience goals.",
                "Why is relying solely on platform ad revenue (AdSense) risky for full-time creators?",
                "AdSense revenue fluctuates based on seasonal advertiser budgets, policy changes, and algorithmic shifts|AdSense payments are illegal|Platforms ban creators who take AdSense|Ad revenue only pays once every 5 years",
                0,
                "Diversified income (affiliates, products, sponsorships) ensures financial stability regardless of platform ad rate changes."));

        l.add(new LessonEntity(cId, "Module 1: Advertising & Platform Pay", 2,
                "YouTube Partner Program Fundamentals", 25,
                "YPP eligibility thresholds (1k subs + 4k watch hours or 10M Shorts views), AdSense linking, and CPM vs RPM.",
                "1. Thresholds: 1,000 subscribers AND either 4,000 valid public watch hours in 12 months OR 10M Shorts views in 90 days.\n2. CPM (Cost Per Mille): What advertisers pay per 1,000 ad impressions.\n3. RPM (Revenue Per Mille): What you actually earn per 1,000 total video views after YouTube's 45% revenue split.\n4. Avoid reused content: Ensure all commentary, reactions, and tutorials include significant original educational value.",
                "Finance and Tech channels often have RPMs of ₹200 - ₹600 per 1,000 views; entertainment and comedy channels typically earn ₹30 - ₹80 per 1,000 views.",
                "Uploading unedited clips of movies or cricket matches and expecting to be approved for YouTube monetization.",
                "https://support.google.com/youtube/answer/72851",
                "Check your current progress toward 1,000 subscribers and 4,000 watch hours in YouTube Studio Earn tab.",
                "What is the difference between CPM and RPM in YouTube monetization?",
                "CPM is what advertisers pay; RPM is the creator's actual take-home earnings per 1,000 total views|They are identical terms|RPM is only for mobile apps|CPM is paid only in cryptocurrency",
                0,
                "RPM reflects your net revenue per 1,000 views after YouTube deducts its 45% platform fee and accounts for non-monetized views."));

        l.add(new LessonEntity(cId, "Module 1: Advertising & Platform Pay", 3,
                "Instagram Monetization Opportunities", 20,
                "Gifts, subscriptions, branded content tools, and driving off-platform sales through direct messages and stories.",
                "1. Instagram Subscriptions: Recurring monthly badges for exclusive stories, reels, and broadcast channel access.\n2. Paid Partnership Label: Required by law and platform rules when featuring sponsored products.\n3. Story-to-DM funnels: Use automated keyword responders (ManyChat) to deliver lead magnets directly into DMs.",
                "Post a Reel: 'Comment ROADMAP and I will DM you the free PDF guide'. The automated DM creates a private relationship with the follower.",
                "Posting undisclosed sponsored brand ads without the official 'Paid Partnership' label, risking FTC/ASCI penalties.",
                "https://help.instagram.com/488582725173994",
                "Verify your Instagram Account Status and Brand Content eligibility in professional settings.",
                "What tool allows creators to transparently disclose commercial relationships on Instagram?",
                "The 'Paid Partnership' tag label|A private direct message|Writing '#sp' in invisible white text|Deleting the video after 24 hours",
                0,
                "The Paid Partnership tag ensures legal transparency and provides sponsors with access to reach metrics."));

        l.add(new LessonEntity(cId, "Module 2: Direct Partnerships & Products", 4,
                "Brand Collaborations and Sponsorships", 30,
                "Media kits, pitching brands, pricing formulas (CPVs of ₹0.5 - ₹3 per view), contract terms, and deliverables.",
                "1. The Media Kit: 1-page PDF displaying audience demographics, top views, previous brand case studies, and contact email.\n2. Pricing Formula: Baseline pricing = (Average 30-day views / 1000) * Industry CPM rate + Production fee.\n3. Deliverables: Integrated segment (60-90s) vs Dedicated video.\n4. Payment terms: Always require 50% deposit upfront before recording, with 50% balance upon final review.",
                "If your videos reliably get 10,000 views in Tech (CPM ₹1,500), an integrated brand segment is worth ₹15,000 - ₹25,000.",
                "Signing a brand contract that hands over perpetual worldwide rights to your name, voice, and likeness forever.",
                "",
                "Design a clean 1-page creator media kit highlighting your audience niche and engagement stats.",
                "What payment term should professional creators mandate when working with new brand sponsors?",
                "Accepting 100% payment 6 months after publishing|Requiring a 50% deposit upfront before filming, with balance before final delivery|Working for free exposure only|Accepting payment in discounted company t-shirts only",
                1,
                "An upfront deposit protects you from non-paying clients and confirms the sponsor's commercial commitment."));

        l.add(new LessonEntity(cId, "Module 2: Direct Partnerships & Products", 5,
                "Affiliate Marketing", 25,
                "Amazon Associates, software affiliate programs (SaaS 20-40% recurring), tracking links, and ethical recommendations.",
                "1. Amazon Associates: 2-8% commission on physical hardware, books, and accessories.\n2. Software/SaaS Affiliates: 20-40% recurring monthly commission for software, web hosting, and digital tools.\n3. Disclosure: Always disclose affiliate links clearly to comply with ASCI and FTC consumer guidelines.",
                "If 50 viewers subscribe to a ₹2,000/month project management tool via your link with a 30% commission, you earn ₹30,000 every single month recurring.",
                "Recommending low-quality or scam products solely because they offer a high affiliate payout.",
                "https://affiliate-program.amazon.in/",
                "Sign up for Amazon Associates or a relevant software affiliate program in your creator niche.",
                "What makes software (SaaS) affiliate programs particularly lucrative for educational creators?",
                "Software expires every 24 hours|SaaS programs often pay recurring monthly commissions for as long as the customer stays subscribed|Software is only sold in retail stores|Software pays zero commissions",
                1,
                "Recurring software commissions compound monthly, generating stable predictable baseline revenue."));

        l.add(new LessonEntity(cId, "Module 2: Direct Partnerships & Products", 6,
                "Digital Products and Services", 30,
                "E-books, templates (Notion, Figma), video LUTs, presets, cohort courses, and 1-on-1 coaching consultations.",
                "1. Zero marginal cost of reproduction: Build once, sell an infinite number of copies with 95% profit margins.\n2. Notion / Productivity templates: Outstanding entry-level digital product for organized creators.\n3. Consultation calls: Charge ₹2,000 - ₹5,000 for a 45-minute 1-on-1 career or portfolio review call.",
                "A fitness creator selling a ₹499 downloadable '12-Week Home Dumbbell Workout PDF' sells 500 copies and earns ₹2,49,500 with zero inventory cost.",
                "Spending 9 months building a 50-hour course before validating whether a single person wants to buy it.",
                "",
                "Outline a simple ₹499 digital product (guide, template, or checklist) that solves one acute problem for your audience.",
                "What is the primary economic advantage of selling digital products over physical merchandise?",
                "Digital products require expensive warehouse storage|Digital products have near-zero marginal reproduction and shipping costs with 90%+ profit margins|Digital products cannot be sold online|Digital products take 10 years to build",
                1,
                "Once created, a digital file can be downloaded thousands of times worldwide with virtually zero additional production cost."));

        l.add(new LessonEntity(cId, "Module 3: Community & Scale", 7,
                "Memberships and Subscriptions", 25,
                "YouTube Channel Memberships, Patreon, Discord VIP tiers, exclusive community perks, and retention.",
                "1. Tiered pricing: ₹89 Supporter -> ₹299 Insider (Monthly live Q&A) -> ₹999 VIP (Direct feedback).\n2. Sustainable perks: Offer community recognition (badges, emojis, Discord roles, early access) rather than committing to unscalable 1-on-1 labor.\n3. Churn management: Keep community discussions lively to maintain high subscriber retention.",
                "500 loyal community members paying ₹299/month generates ₹1,49,500 monthly recurring revenue from your superfans.",
                "Promising weekly personal 1-on-1 phone calls to 200 membership subscribers, causing instant exhaustion.",
                "",
                "Draft 3 membership tiers with sustainable perks that do not burn you out.",
                "What type of membership perks are most sustainable for a solo creator?",
                "Promising to film a personalized movie for every subscriber|Community perks like exclusive Discord roles, badges, behind-the-scenes updates, and group Q&As|Answering phone calls at 2 AM|Cleaning subscribers' apartments",
                1,
                "Group perks scale effortlessly whether you have 10 members or 1,000 members."));

        l.add(new LessonEntity(cId, "Module 3: Community & Scale", 8,
                "Understanding Creator Payments and Taxes", 25,
                "GST for Indian creators, export of services (foreign AdSense), business bank accounts, expense write-offs, and invoicing.",
                "1. Sole Proprietorship vs LLP/Private Limited: Start as a sole proprietorship, upgrade when revenue exceeds ₹20 Lakhs.\n2. GST Registration: Mandatory when turnover exceeds statutory limits (₹20L in India); foreign AdSense counts as Zero-Rated Export of Services with LUT.\n3. Legitimate Business Expenses: Cameras, computers, microphones, internet, and editing software are deductible business expenses.",
                "Always separate your personal savings account from your creator business account. Open a dedicated current account.",
                "Failing to save 25-30% of sponsorship income for quarterly advance income taxes, resulting in massive penalties.",
                "",
                "Set up a dedicated folder/spreadsheet to log all equipment purchases and software receipts for tax deductions.",
                "Why should creators maintain a dedicated business bank account separate from personal spending?",
                "It enables clear accounting, audit trails, and clean tracking of deductible business expenses|Platforms require a business credit card to upload videos|Personal accounts cannot receive rupees|To avoid paying all taxes forever",
                0,
                "Separating business finances streamlines tax filings, protects liability, and simplifies deduction accounting."));

        l.add(new LessonEntity(cId, "Module 3: Community & Scale", 9,
                "Building Multiple Revenue Streams", 25,
                "The resilient creator revenue architecture: Balancing ad revenue, sponsors, affiliates, products, and services.",
                "1. The 33% Rule: Ideal health is when no single revenue source accounts for more than 33% of your total income.\n2. Counter-cyclical income: When ad CPMs drop in January, digital product sales and consultations keep your cashflow stable.\n3. Reinvestment: Allocate 20% of profits into hiring an editor or thumbnail designer to buy back your creative time.",
                "Example balanced creator: ₹50k AdSense + ₹80k Brand Deals + ₹40k Software Affiliates + ₹60k Digital Templates = ₹2,30,000/month.",
                "Reinvesting 0% of your earnings back into better storytelling, editing help, or high-leverage business assets.",
                "",
                "Map your 12-month revenue target across at least 3 distinct monetization categories.",
                "According to the 33% Rule of creator revenue resilience, what is the key objective?",
                "Ensure that 99% of your income comes from AdSense alone|Ensure no single revenue stream accounts for more than roughly one-third of your total income|Spend 33% of your day checking bank balances|Only work 33 days per year",
                1,
                "Diversification shields you from being financially wiped out if a single platform changes its algorithm or terms."));

        return l;
    }

    // ==========================================
    // COURSE 8: Building a Creator Business (10 Lessons)
    // ==========================================
    private static List<LessonEntity> getCourse8Lessons(long cId) {
        List<LessonEntity> l = new ArrayList<>();
        l.add(new LessonEntity(cId, "Module 1: Entrepreneurship", 1,
                "Thinking Like a Creator Entrepreneur", 25,
                "Mindset shift: Moving from employee/hobbyist to media company CEO, operational systems, and leverage.",
                "1. You are not just a video editor; you are running a digital media and education company.\n2. The 3 Forms of Leverage: Code, Media, and Capital. Media has zero marginal replication cost.\n3. Protect your primary asset: Your creative energy and clarity of thought.",
                "MrBeast, MKBHD, and Think Media operate structured production pipelines with project management boards, not chaotic panic.",
                "Treating content creation as an unpredictable hobby while expecting professional corporate-level income.",
                "",
                "Write your company mission statement: What problem does your media brand solve for the world?",
                "What is the foundational mindset shift required to build an enduring creator business?",
                "Viewing yourself as a digital media entrepreneur who builds systems and leverage, rather than a frantic solo worker|Refusing to ever delegate tasks|Only caring about short-term viral views|Working 20 hours a day without sleep",
                0,
                "Entrepreneurs build repeatable systems, delegate low-leverage tasks, and focus on long-term enterprise value."));

        l.add(new LessonEntity(cId, "Module 1: Entrepreneurship", 2,
                "Building Your Personal Brand", 25,
                "Reputation, trust equity, intellectual honesty, handling public criticism, and long-term brand equity.",
                "1. Trust is the rarest currency online: It takes 5 years to build and 5 minutes of scam promotion to destroy.\n2. The Golden Rule of Brand Deals: If you would not enthusiastically recommend the product to your mother, refuse the sponsor.\n3. Handling criticism: Differentiate between constructive creative feedback and anonymous noise.",
                "Creators who protect their audience trust can launch physical products, coffee brands, and software decades later with instant adoption.",
                "Promoting shady crypto apps, betting platforms, or fake educational certificates for a quick paycheck.",
                "",
                "Write down 3 brand sponsorship categories you will strictly refuse to promote under any circumstances.",
                "Why is audience trust considered a creator's most valuable long-term asset?",
                "Algorithms track trust scores directly|Trust allows you to build enduring multi-decade businesses, while broken trust ends creator careers overnight|Trust guarantees 4K resolution|Trust removes all copyright claims",
                1,
                "Audience trust is irreplaceable. Once compromised by dishonest endorsements, viewer loyalty and purchasing power vanish."));

        l.add(new LessonEntity(cId, "Module 1: Entrepreneurship", 3,
                "Creating a Long-Term Content Strategy", 30,
                "Annual content roadmaps, quarterly thematic sprints, building intellectual property, and series development.",
                "1. The 12-Month Content Radar: Plan content around seasonal industry events, product launches, and academic cycles.\n2. Proprietary Series: Build named intellectual property (e.g. 'The 30-Day Coding Bootcamp' or 'Extreme Budgeting Challenge').\n3. Evergreen Asset Compounding: Ensure 60% of your catalog continues answering fundamental questions 5 years from today.",
                "A named show like 'Tech Breakdown with [Name]' builds brand equity that can be licensed, syndicated, or sold.",
                "Waking up every Monday with zero idea what you will publish on Wednesday.",
                "",
                "Name and outline a 4-part episodic series that solves a deep problem for your audience.",
                "What is the strategic value of creating a named, recurring episodic series on your channel?",
                "It builds recognizable intellectual property and binge-watching habits that multiply viewer session duration|It lowers video quality|It lets you upload the same video 4 times|It disables viewer dislikes",
                0,
                "Episodic series turn casual viewers into loyal binge-watchers, dramatically increasing watch time and channel loyalty."));

        l.add(new LessonEntity(cId, "Module 2: Operations & Finance", 4,
                "Working with Brands", 30,
                "Negotiating enterprise contracts, usage rights, exclusivity clauses, whitelisting, and delivering ROI.",
                "1. Usage Rights: If a brand wants to run your video as a paid ad (Whitelisting), charge a 30-50% monthly licensing fee.\n2. Exclusivity: If a brand asks you not to work with competitors for 3 months, charge an exclusivity premium.\n3. The Post-Campaign Report: Deliver a polished screenshot PDF of view metrics, CTR, and audience comments within 7 days.",
                "When you deliver post-campaign metrics without being asked, brands immediately book you for recurring quarterly campaigns.",
                "Agreeing to indefinite perpetual exclusivity with a brand for a tiny one-time fee.",
                "",
                "Draft a professional post-campaign email template to send to brand sponsors 7 days after publication.",
                "What should you charge an additional fee for when negotiating a brand sponsorship contract?",
                "Whitelisting / paid ad usage rights and category exclusivity|Uploading the video in 1080p|Speaking the brand name out loud|Adding a link in the description",
                0,
                "Usage rights and exclusivity restrict your future earning potential and amplify brand value, requiring substantial premiums."));

        l.add(new LessonEntity(cId, "Module 2: Operations & Finance", 5,
                "Managing Creator Finances", 25,
                "Cash flow forecasting, profit margins, emergency reserves (6-12 months), and retirement investments for self-employed creators.",
                "1. The 50/30/20 Creator Rule: 50% business operating expenses & taxes, 30% personal living, 20% long-term index investments.\n2. The Feast & Famine Cycle: Build a 12-month emergency reserve to survive algorithm downturns or sponsor droughts.\n3. Professional accounting: Hire a qualified Chartered Accountant (CA) once annual turnover passes ₹15 Lakhs.",
                "Do not upgrade your lifestyle when you receive a huge ₹3,00,000 brand check. Park it in your business emergency fund.",
                "Spending all your brand money immediately on luxury personal lifestyle items before paying your taxes.",
                "",
                "Calculate your exact monthly personal baseline survival number and your 6-month business reserve target.",
                "Why must full-time creators maintain larger emergency cash reserves (6-12 months) than salaried employees?",
                "Creator income is variable and subject to seasonal advertiser spending dips and algorithmic shifts|Banks ban creators with small balances|Platforms fine creators who save money|To pay platform registration fees",
                0,
                "Variable income requires substantial cash cushions so creators never make desperate, brand-compromising content decisions."));

        l.add(new LessonEntity(cId, "Module 2: Operations & Finance", 6,
                "Building a Team", 30,
                "Hiring your first video editor, thumbnail artist, researcher, standard operating procedures (SOPs), and async management.",
                "1. The First Hire: Video Editor or Thumbnail Artist. This buys back 10-15 hours of your week immediately.\n2. Write clear SOPs: Record a 10-minute Loom video documenting your exact file folder naming, cutting style, and export settings.\n3. Pay fair market rates: Great editors multiply your view velocity; paying bargain basement rates costs you views.",
                "A dedicated thumbnail designer can increase your channel CTR from 4% to 8%, doubling your channel's total reach overnight.",
                "Insisting on editing every single cut yourself for 5 years because 'nobody else can do it like me'.",
                "",
                "Draft a 1-page Standard Operating Procedure (SOP) for your editing workflow or thumbnail design rules.",
                "What is the primary role of a Standard Operating Procedure (SOP) when hiring creative team members?",
                "It clearly documents your creative standards and technical workflow so team members execute consistently without constant supervision|It acts as an employment contract|It automatically edits the video using AI|It lowers your internet bill",
                0,
                "SOPs enable seamless delegation, allowing team members to match your editing style and file standards reliably."));

        l.add(new LessonEntity(cId, "Module 3: Leadership & Scale", 7,
                "Managing Time and Productivity", 25,
                "Batching workflows, calendar blocking, avoiding creator burnout, the Eisenhower matrix, and creative rest.",
                "1. Theme your days: Monday = Scripting & Research; Tuesday = Batch Filming; Wednesday = Review edits; Thursday = Business/Admin.\n2. Protect deep work blocks: Turn off notifications during scriptwriting and filming sessions.\n3. Scheduled creative recovery: Rest is not a reward for work; it is an essential prerequisite for high-level creative ideation.",
                "You cannot output world-class creative insights when your brain is perpetually depleted by 80 hours of chaotic multi-tasking.",
                "Checking email, Slack, Instagram comments, and analytics every 10 minutes while trying to write a script.",
                "",
                "Design a themed weekly production schedule blocking dedicated deep work windows for scripting and filming.",
                "In creator time management, what is 'day theming'?",
                "Changing your computer wallpaper daily|Assigning specific production phases (e.g. Scripting Monday, Filming Tuesday) to dedicated full days to eliminate context switching|Uploading videos every 24 hours|Color coding your wardrobe",
                1,
                "Day theming eliminates the mental friction of switching between analytical business tasks and creative filming mindsets."));

        l.add(new LessonEntity(cId, "Module 3: Leadership & Scale", 8,
                "Building a Community", 25,
                "Fostering super-fans, community moderation, Discord/Circle architecture, virtual meetups, and user-generated content.",
                "1. Move from Audience to Community: An audience watches you; a community talks to each other about shared passions.\n2. Establish community guidelines: Zero tolerance for harassment, clear channels for student wins, and feedback loops.\n3. Highlight member success: Celebrate your students' and viewers' breakthroughs on your main platform.",
                "When your community members help each other solve coding bugs or critique each other's photography, your retention becomes unbreakable.",
                "Creating a community space and abandoning it with zero moderation, allowing it to degenerate into spam.",
                "",
                "Draft 3 core community rules that foster constructive, supportive dialogue among your viewers.",
                "What is the fundamental difference between an 'audience' and a 'community'?",
                "An audience only consumes your content; a community connects with each other around shared goals and values|Audience members pay money; community members never pay|Audiences only exist on YouTube|There is no difference",
                0,
                "Communities generate deep emotional loyalty and peer-to-peer relationships that outlast any single social media algorithm."));

        l.add(new LessonEntity(cId, "Module 3: Leadership & Scale", 9,
                "Expanding Across Platforms", 25,
                "Syndication architecture, hiring platform specialists, adapting native culture, and building an owned email list.",
                "1. The Owned Media Imperative: An email list is the only audience asset you truly own and control.\n2. Adapt to platform culture: Do not post a raw YouTube thumbnail on LinkedIn; reformat as a professional text takeaway.\n3. Newsletter flywheel: Convert 2-5% of social media viewers into weekly email newsletter subscribers.",
                "If YouTube or Instagram terminates your account tomorrow, an email list of 25,000 subscribers allows you to rebuild your business in 48 hours.",
                "Relying 100% on rented land (social platforms) with zero direct email or SMS communication channel to your audience.",
                "",
                "Set up a free newsletter account (Substack, Kit) and integrate the signup link into your primary channels.",
                "Why is building an owned email newsletter list considered essential protection against platform risk?",
                "Because algorithms can change or ban accounts overnight, whereas you own and control your email subscriber list directly|Because emails get 100% open rates guaranteed|Because social platforms ban creators without newsletters|Because email hosting is free forever",
                0,
                "An email list provides direct, unmediated communication with your audience that cannot be throttled by algorithmic changes."));

        l.add(new LessonEntity(cId, "Module 3: Leadership & Scale", 10,
                "Developing a Sustainable Creator Business", 30,
                "Enterprise longevity, hiring a general manager, software/physical product spin-offs, and legacy planning.",
                "1. The Ultimate Evolution: From Creator -> Operator -> Investor/Owner.\n2. Launching owned product lines: Software tools, physical consumer products, or specialized training academies.\n3. Work on the business, not just in the business: Design systems that generate educational value even when you take time off.",
                "Master creators like Marques Brownlee and Ali Abdaal run multi-million dollar media companies with full-time teams, proprietary software, and physical studios.",
                "Treating your creator business as a solitary hamster wheel where taking 1 week off stops all revenue.",
                "",
                "Write your 3-year vision: What will your creator business look like when you have systems and a team supporting you?",
                "What characterizes a truly sustainable creator business at the enterprise level?",
                "A company with diversified revenue, clear operational systems, and a team that continues creating value independently|A creator who works 18 hours a day completely alone|A channel that only publishes viral reaction shorts|A business with zero bank accounts",
                0,
                "Sustainable media enterprises decouple daily revenue generation from the creator's physical presence through systems, products, and teams."));

        return l;
    }
}
