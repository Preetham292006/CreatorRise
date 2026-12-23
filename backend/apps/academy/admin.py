from django.contrib import admin
from .models import Course, Lesson, LessonProgress, Certificate, QuizAttempt

@admin.register(Course)
class CourseAdmin(admin.ModelAdmin):
    list_display = ('course_number', 'title', 'category', 'total_lessons', 'level', 'is_published')
    list_filter = ('category', 'level', 'is_published')
    search_fields = ('title', 'short_description')

@admin.register(Lesson)
class LessonAdmin(admin.ModelAdmin):
    list_display = ('id', 'course', 'lesson_order', 'title', 'duration_minutes')
    list_filter = ('course',)
    search_fields = ('title', 'overview')

@admin.register(LessonProgress)
class LessonProgressAdmin(admin.ModelAdmin):
    list_display = ('id', 'user', 'lesson', 'is_completed', 'quiz_score', 'completed_at')
    list_filter = ('is_completed', 'course')
    search_fields = ('user__email', 'lesson__title')

@admin.register(Certificate)
class CertificateAdmin(admin.ModelAdmin):
    list_display = ('certificate_code', 'user', 'course', 'issued_at')
    search_fields = ('certificate_code', 'user__email')

@admin.register(QuizAttempt)
class QuizAttemptAdmin(admin.ModelAdmin):
    list_display = ('id', 'user', 'lesson', 'selected_option_index', 'is_correct', 'attempt_timestamp')
