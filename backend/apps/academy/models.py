from django.db import models
from django.conf import settings
from django.utils import timezone

class Course(models.Model):
    course_number = models.IntegerField(unique=True, db_index=True)
    title = models.CharField(max_length=255)
    short_description = models.TextField(blank=True, default='')
    full_description = models.TextField(blank=True, default='')
    category = models.CharField(max_length=100, blank=True, default='Foundations')
    total_lessons = models.IntegerField(default=0)
    duration_hours = models.FloatField(default=1.0)
    level = models.CharField(max_length=50, default='Beginner')
    badge_label = models.CharField(max_length=100, blank=True, default='')
    is_published = models.BooleanField(default=True)
    created_at = models.DateTimeField(default=timezone.now)

    class Meta:
        db_table = 'courses'
        ordering = ['course_number']

    def __str__(self):
        return f"Course {self.course_number}: {self.title}"


class Lesson(models.Model):
    course = models.ForeignKey(Course, on_delete=models.CASCADE, related_name='lessons')
    module_title = models.CharField(max_length=200, blank=True, default='')
    lesson_order = models.IntegerField(default=1)
    title = models.CharField(max_length=255)
    duration_minutes = models.IntegerField(default=10)
    overview = models.TextField(blank=True, default='')
    step_by_step = models.TextField(blank=True, default='')
    practical_example = models.TextField(blank=True, default='')
    common_mistakes = models.TextField(blank=True, default='')
    tutorial_url = models.CharField(max_length=500, blank=True, default='')
    practical_assignment = models.TextField(blank=True, default='')
    quiz_question = models.TextField(blank=True, default='')
    quiz_options = models.JSONField(default=list, blank=True)
    correct_option_index = models.IntegerField(default=0)
    quiz_explanation = models.TextField(blank=True, default='')

    class Meta:
        db_table = 'lessons'
        ordering = ['course', 'lesson_order']
        unique_together = ('course', 'lesson_order')

    def __str__(self):
        return f"C{self.course.course_number}L{self.lesson_order}: {self.title}"


class LessonProgress(models.Model):
    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name='lesson_progress')
    course = models.ForeignKey(Course, on_delete=models.CASCADE)
    lesson = models.ForeignKey(Lesson, on_delete=models.CASCADE)
    is_completed = models.BooleanField(default=False)
    quiz_score = models.IntegerField(default=0)
    completed_at = models.DateTimeField(null=True, blank=True)

    class Meta:
        db_table = 'lesson_progress'
        unique_together = ('user', 'lesson')

    def __str__(self):
        return f"{self.user.email} - {self.lesson.title} ({'Done' if self.is_completed else 'In Progress'})"


class Certificate(models.Model):
    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name='certificates')
    course = models.ForeignKey(Course, on_delete=models.CASCADE)
    certificate_code = models.CharField(max_length=100, unique=True)
    issued_at = models.DateTimeField(default=timezone.now)

    class Meta:
        db_table = 'certificates'
        unique_together = ('user', 'course')

    def __str__(self):
        return f"Certificate {self.certificate_code} for {self.user.email} ({self.course.title})"


class QuizAttempt(models.Model):
    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE)
    lesson = models.ForeignKey(Lesson, on_delete=models.CASCADE)
    selected_option_index = models.IntegerField()
    is_correct = models.BooleanField()
    attempt_timestamp = models.DateTimeField(default=timezone.now)

    class Meta:
        db_table = 'quiz_attempts'
