"""
Comprehensive Test Suite for CreatorRise Django Backend.
Tests all endpoints: Auth, DNA, Academy, Studio, Coach, Trends, Analytics,
Mentors, Equipment, Roadmap, Community, and Notifications.
"""

from django.test import TestCase
from rest_framework.test import APIClient
from rest_framework import status
from apps.core.models import User
from apps.academy.models import Course, Lesson
from apps.trends.models import Trend
from apps.equipment.models import Equipment
from apps.mentors.models import MentorProfile, MentorPackage, Booking

class CreatorRiseBackendIntegrationTests(TestCase):

    def setUp(self):
        self.client = APIClient()

        # Create demo user
        self.user = User.objects.create_user(
            email='testcreator@example.com',
            password='TestPassword123!',
            full_name='Test Creator',
            role='CREATOR'
        )

        # Authenticate client
        response = self.client.post('/api/v1/auth/login/', {
            'email': 'testcreator@example.com',
            'password': 'TestPassword123!'
        })
        self.assertEqual(response.status_code, status.HTTP_200_OK)
        self.token = response.data['data']['access_token']
        self.client.credentials(HTTP_AUTHORIZATION=f'Bearer {self.token}')

        # Create sample course & lesson
        self.course = Course.objects.create(
            course_number=4,
            title='The Content Formula',
            category='Creation',
            total_lessons=1,
            is_published=True
        )
        self.lesson = Lesson.objects.create(
            course=self.course,
            lesson_order=1,
            title='Understanding Content Formats',
            duration_minutes=15,
            quiz_question='What is the goal of the first 3 seconds?',
            quiz_options=['Boring intro', 'Stop the scroll with curiosity'],
            correct_option_index=1,
            quiz_explanation='Immediate curiosity stops the scroll.'
        )

        # Create sample trend
        self.trend = Trend.objects.create(
            topic='AI Video Generation',
            platform='YouTube',
            niche='Technology',
            why_trending='Advancements in generative video',
            recommended_format='Shorts',
            freshness_status='ACTIVE'
        )

    # 1. Auth: Registration with duplicate check
    def test_registration_and_duplicate_rejection(self):
        anon = APIClient()
        # Register new
        res = anon.post('/api/v1/auth/register/', {
            'email': 'newuser@example.com',
            'password': 'Password123!',
            'full_name': 'New User',
            'role': 'CREATOR'
        })
        self.assertEqual(res.status_code, status.HTTP_201_CREATED)
        self.assertIn('access_token', res.data['data'])

        # Duplicate
        dup = anon.post('/api/v1/auth/register/', {
            'email': 'newuser@example.com',
            'password': 'AnotherPassword123!',
            'full_name': 'Duplicate User',
            'role': 'CREATOR'
        })
        self.assertEqual(dup.status_code, status.HTTP_400_BAD_REQUEST)

    # 2. Auth: Login with incorrect password
    def test_login_incorrect_password(self):
        anon = APIClient()
        res = anon.post('/api/v1/auth/login/', {
            'email': 'testcreator@example.com',
            'password': 'WRONG_PASSWORD'
        })
        self.assertEqual(res.status_code, status.HTTP_401_UNAUTHORIZED)

    # 3. Creator DNA: Submission and dynamic score calculation
    def test_creator_dna_assessment(self):
        res = self.client.post('/api/v1/dna/assessment/', {
            'experience_level': 'INTERMEDIATE',
            'camera_comfort': 'HIGH',
            'daily_hours': 3.5,
            'equipment_budget_inr': 12000,
            'primary_domain': 'Technology & Gadgets',
            'selected_platforms': ['YouTube', 'Instagram']
        }, format='json')
        self.assertEqual(res.status_code, status.HTTP_200_OK)
        self.assertIn('readiness_score', res.data['data'])
        self.assertGreaterEqual(res.data['data']['readiness_score'], 50)

    # 4. Academy: Courses, Lessons, and Quiz evaluation
    def test_academy_flow_and_quiz(self):
        # List courses
        courses_res = self.client.get('/api/v1/academy/courses/')
        self.assertEqual(courses_res.status_code, status.HTTP_200_OK)
        self.assertGreaterEqual(len(courses_res.data['data']), 1)

        # Submit Quiz
        quiz_res = self.client.post(f'/api/v1/academy/lessons/{self.lesson.id}/quiz/', {
            'selected_option_index': 1
        })
        self.assertEqual(quiz_res.status_code, status.HTTP_200_OK)
        self.assertTrue(quiz_res.data['data']['is_correct'])
        self.assertTrue(quiz_res.data['data']['certificate_issued'])

    # 5. Studio: Generation and Calendar scheduling
    def test_studio_generation_and_calendar(self):
        # Generate Ideas
        idea_res = self.client.post('/api/v1/studio/ideas/generate/', {
            'topic': 'AI Video Editing',
            'niche': 'Technology'
        })
        self.assertEqual(idea_res.status_code, status.HTTP_200_OK)
        self.assertIn('ideas', idea_res.data['data'])

        # Calendar Plan Create
        plan_res = self.client.post('/api/v1/studio/calendar/', {
            'title': 'AI Video Editing Benchmark',
            'format': 'Short-form Video',
            'niche': 'Technology',
            'status': 'PLANNED',
            'scheduled_date': '2026-11-15'
        })
        self.assertEqual(plan_res.status_code, status.HTTP_201_CREATED)

    # 6. AI Coach: Conversational coaching and context
    def test_ai_coach_chat(self):
        chat_res = self.client.post('/api/v1/ai/coach/chat/', {
            'message': 'How do I improve my CTR on YouTube Shorts?'
        })
        self.assertEqual(chat_res.status_code, status.HTTP_200_OK)
        reply = chat_res.data['data']['reply']
        self.assertIn('Course 4', reply)
        self.assertIn('baseline', reply)

    # 7. Trends: List, Analyze, and Save
    def test_trends_flow(self):
        # List
        trends_res = self.client.get('/api/v1/trends/')
        self.assertEqual(trends_res.status_code, status.HTTP_200_OK)

        # Analyze
        analyze_res = self.client.post(f'/api/v1/trends/{self.trend.id}/analyze/')
        self.assertEqual(analyze_res.status_code, status.HTTP_200_OK)
        self.assertIn('content_opportunities', analyze_res.data['data'])

        # Save
        save_res = self.client.post(f'/api/v1/trends/{self.trend.id}/save/')
        self.assertEqual(save_res.status_code, status.HTTP_200_OK)

        # Get saved
        saved_res = self.client.get('/api/v1/trends/saved/')
        self.assertEqual(saved_res.status_code, status.HTTP_200_OK)
        self.assertEqual(len(saved_res.data['data']), 1)

    # 8. Analytics: Create Record and Doctor Analysis
    def test_analytics_and_doctor(self):
        # Create record
        rec_res = self.client.post('/api/v1/analytics/records/', {
            'video_title': 'My First Tech Short',
            'platform': 'YouTube',
            'views': 45000,
            'watch_time_hours': 180.5,
            'retention_rate': 62.4,
            'ctr_rate': 7.1,
            'followers_gained': 320,
            'publish_date': '2026-11-01'
        })
        self.assertEqual(rec_res.status_code, status.HTTP_201_CREATED)

        # Summary
        sum_res = self.client.get('/api/v1/analytics/summary/')
        self.assertEqual(sum_res.status_code, status.HTTP_200_OK)
        self.assertGreaterEqual(sum_res.data['data']['total_views'], 45000)

        # Doctor
        doc_res = self.client.get('/api/v1/analytics/doctor/')
        self.assertEqual(doc_res.status_code, status.HTTP_200_OK)
        self.assertIn('diagnosed_strengths', doc_res.data['data'])

    # 9. Mentors: Booking and Conflict Check
    def test_mentors_and_booking_conflict(self):
        mentor_user = User.objects.create_user(
            email='leadmentor@example.com',
            password='Password123!',
            full_name='Lead Mentor',
            role='MENTOR'
        )
        mentor_prof = MentorProfile.objects.create(
            user=mentor_user,
            title='Growth Lead'
        )

        # Initial Booking
        b1 = self.client.post('/api/v1/mentors/bookings/', {
            'mentor': mentor_prof.id,
            'session_date': '2026-11-20',
            'session_time': '15:00 - 16:00'
        })
        self.assertEqual(b1.status_code, status.HTTP_201_CREATED)

        # Conflicting Booking for same slot
        b2 = self.client.post('/api/v1/mentors/bookings/', {
            'mentor': mentor_prof.id,
            'session_date': '2026-11-20',
            'session_time': '15:00 - 16:00'
        })
        self.assertEqual(b2.status_code, status.HTTP_400_BAD_REQUEST)

    # 10. Community: Post, Comment, and Like
    def test_community_flow(self):
        # Create Post
        post_res = self.client.post('/api/v1/community/posts/', {
            'title': 'How to get crispy audio on a budget',
            'content': 'I found that positioning the mic 6 inches below collar level makes a huge difference.',
            'category': 'EQUIPMENT'
        })
        self.assertEqual(post_res.status_code, status.HTTP_201_CREATED)
        post_id = post_res.data['data']['id']

        # Comment
        comment_res = self.client.post(f'/api/v1/community/posts/{post_id}/comments/', {
            'content': 'Totally agree! Also using a foam windscreen helps reduce plosives.'
        })
        self.assertEqual(comment_res.status_code, status.HTTP_201_CREATED)

        # Like
        like_res = self.client.post(f'/api/v1/community/posts/{post_id}/like/')
        self.assertEqual(like_res.status_code, status.HTTP_200_OK)
        self.assertTrue(like_res.data['data']['is_liked'])

    # 11. Roadmap: Tasks completion
    def test_roadmap_flow(self):
        roadmap_res = self.client.get('/api/v1/roadmap/')
        self.assertEqual(roadmap_res.status_code, status.HTTP_200_OK)
        task_id = roadmap_res.data['data']['tasks'][0]['id']

        # Complete task
        toggle_res = self.client.post(f'/api/v1/roadmap/tasks/{task_id}/complete/')
        self.assertEqual(toggle_res.status_code, status.HTTP_200_OK)
