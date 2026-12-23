import uuid
from django.utils import timezone
from rest_framework.views import APIView
from rest_framework.permissions import IsAuthenticated, AllowAny
from .models import Course, Lesson, LessonProgress, Certificate, QuizAttempt
from .serializers import CourseSerializer, LessonSerializer, LessonProgressSerializer, CertificateSerializer
from apps.core.responses import success_response, error_response

class CourseListView(APIView):
    permission_classes = [AllowAny]

    def get(self, request):
        courses = Course.objects.filter(is_published=True).order_by('course_number')
        return success_response(data=CourseSerializer(courses, many=True).data)


class CourseDetailView(APIView):
    permission_classes = [AllowAny]

    def get(self, request, pk):
        try:
            course = Course.objects.get(id=pk)
        except Course.DoesNotExist:
            try:
                course = Course.objects.get(course_number=pk)
            except Course.DoesNotExist:
                return error_response(message="Course not found", status_code=404)

        return success_response(data=CourseSerializer(course).data)


class LessonDetailView(APIView):
    permission_classes = [AllowAny]

    def get(self, request, pk):
        try:
            lesson = Lesson.objects.get(id=pk)
            return success_response(data=LessonSerializer(lesson).data)
        except Lesson.DoesNotExist:
            return error_response(message="Lesson not found", status_code=404)


class LessonQuizSubmitView(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request, pk):
        try:
            lesson = Lesson.objects.get(id=pk)
        except Lesson.DoesNotExist:
            return error_response(message="Lesson not found", status_code=404)

        selected_option = request.data.get('selected_option_index')
        if selected_option is None:
            return error_response(message="selected_option_index is required")

        selected_option = int(selected_option)
        is_correct = (selected_option == lesson.correct_option_index)

        # Log attempt
        QuizAttempt.objects.create(
            user=request.user,
            lesson=lesson,
            selected_option_index=selected_option,
            is_correct=is_correct
        )

        # Update lesson progress
        progress, _ = LessonProgress.objects.get_or_create(
            user=request.user,
            lesson=lesson,
            defaults={'course': lesson.course}
        )
        progress.is_completed = True
        progress.quiz_score = 100 if is_correct else 50
        progress.completed_at = timezone.now()
        progress.save()

        # Check if entire course is completed to issue certificate
        total_lessons = lesson.course.lessons.count()
        completed_count = LessonProgress.objects.filter(
            user=request.user,
            course=lesson.course,
            is_completed=True
        ).count()

        certificate_issued = False
        cert_data = None

        if completed_count >= total_lessons and total_lessons > 0:
            cert, created = Certificate.objects.get_or_create(
                user=request.user,
                course=lesson.course,
                defaults={'certificate_code': f"CR-CERT-{lesson.course.course_number}-{uuid.uuid4().hex[:8].upper()}"}
            )
            certificate_issued = True
            cert_data = CertificateSerializer(cert).data

        data = {
            "is_correct": is_correct,
            "correct_option_index": lesson.correct_option_index,
            "explanation": lesson.quiz_explanation,
            "lesson_completed": True,
            "course_completed": (completed_count >= total_lessons),
            "certificate_issued": certificate_issued,
            "certificate": cert_data
        }
        return success_response(data=data, message="Quiz evaluated successfully")


class UserProgressView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request):
        progress = LessonProgress.objects.filter(user=request.user)
        return success_response(data=LessonProgressSerializer(progress, many=True).data)


class CertificateListView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request):
        certs = Certificate.objects.filter(user=request.user)
        return success_response(data=CertificateSerializer(certs, many=True).data)
