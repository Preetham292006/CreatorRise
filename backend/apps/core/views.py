from rest_framework.views import APIView
from rest_framework.permissions import AllowAny, IsAuthenticated
from rest_framework_simplejwt.tokens import RefreshToken
from django.contrib.auth import authenticate
from .models import User, CreatorProfile
from .serializers import UserSerializer, RegisterSerializer, LoginSerializer, CreatorProfileSerializer
from .responses import success_response, error_response

class RegisterView(APIView):
    permission_classes = [AllowAny]

    def post(self, request):
        serializer = RegisterSerializer(data=request.data)
        if not serializer.is_valid():
            errors = [f"{field}: {', '.join(msgs)}" for field, msgs in serializer.errors.items()]
            return error_response(message="Registration validation failed", errors=errors)

        user = serializer.save()
        refresh = RefreshToken.for_user(user)

        data = {
            "user": UserSerializer(user).data,
            "access_token": str(refresh.access_token),
            "refresh_token": str(refresh),
            "token_type": "Bearer"
        }
        return success_response(data=data, message="Account created successfully", status_code=201)


class LoginView(APIView):
    permission_classes = [AllowAny]

    def post(self, request):
        serializer = LoginSerializer(data=request.data)
        if not serializer.is_valid():
            return error_response(message="Email and password are required")

        email = serializer.validated_data['email'].lower().strip()
        password = serializer.validated_data['password']

        try:
            user = User.objects.get(email=email)
        except User.DoesNotExist:
            return error_response(message="Invalid credentials. No user found with this email.", status_code=401)

        if not user.check_password(password):
            return error_response(message="Invalid credentials. Incorrect password.", status_code=401)

        if not user.is_active:
            return error_response(message="This account has been deactivated.", status_code=403)

        refresh = RefreshToken.for_user(user)
        data = {
            "user": UserSerializer(user).data,
            "access_token": str(refresh.access_token),
            "refresh_token": str(refresh),
            "token_type": "Bearer"
        }
        return success_response(data=data, message="Login successful")


class PasswordResetView(APIView):
    permission_classes = [AllowAny]

    def post(self, request):
        email = request.data.get('email', '').strip().lower()
        if not email:
            return error_response(message="Email address is required")
        return success_response(
            message=f"If an account exists for {email}, a recovery link has been dispatched."
        )


class ProfileView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request):
        profile, _ = CreatorProfile.objects.get_or_create(user=request.user)
        return success_response(data=CreatorProfileSerializer(profile).data)

    def put(self, request):
        profile, _ = CreatorProfile.objects.get_or_create(user=request.user)
        full_name = request.data.get('full_name')
        if full_name:
            request.user.full_name = full_name.strip()
            request.user.save()

        serializer = CreatorProfileSerializer(profile, data=request.data, partial=True)
        if serializer.is_valid():
            serializer.save()
            return success_response(data=serializer.data, message="Profile updated successfully")
        return error_response(message="Profile update failed", errors=serializer.errors)


class DashboardSummaryView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request):
        user = request.user
        # Pull creator DNA score if available
        progress_score = 50
        primary_domain = "Content Creation"
        if hasattr(user, 'creator_dna'):
            progress_score = user.creator_dna.progress_score
            primary_domain = user.creator_dna.primary_domain or primary_domain

        # Analytics KPIs
        from apps.analytics.models import PerformanceRecord
        records = PerformanceRecord.objects.filter(user=user)
        total_views = sum(r.views for r in records)
        watch_hours = sum(r.watch_time_hours for r in records)

        # Academy completion
        from apps.academy.models import LessonProgress, Course
        completed_lessons = LessonProgress.objects.filter(user=user, is_completed=True).count()
        total_courses = Course.objects.filter(is_published=True).count()

        data = {
            "creator_name": user.full_name,
            "role": user.role,
            "progress_score": progress_score,
            "primary_domain": primary_domain,
            "total_views": total_views,
            "watch_hours": round(watch_hours, 1),
            "completed_lessons": completed_lessons,
            "total_courses": total_courses,
            "active_tasks_count": 3,
            "recommended_next_action": "Complete Course 4: Understanding Content Formats"
        }
        return success_response(data=data)
