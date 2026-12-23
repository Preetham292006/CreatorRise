from django.db import models
from django.conf import settings
from django.utils import timezone

class AIConversation(models.Model):
    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name='ai_conversations')
    title = models.CharField(max_length=255, default='Coaching Session')
    summary = models.TextField(blank=True, default='')
    created_at = models.DateTimeField(default=timezone.now)
    updated_at = models.DateTimeField(auto_now=True)

    class Meta:
        db_table = 'coach_conversations'
        ordering = ['-updated_at']

    def __str__(self):
        return f"{self.title} - {self.user.email}"


class AIMessage(models.Model):
    SENDER_CHOICES = (
        ('USER', 'User'),
        ('COACH', 'Coach'),
    )

    conversation = models.ForeignKey(AIConversation, on_delete=models.CASCADE, related_name='messages')
    sender = models.CharField(max_length=20, choices=SENDER_CHOICES)
    text = models.TextField()
    context_tag = models.CharField(max_length=100, blank=True, default='')
    recommended_course_id = models.IntegerField(default=0)
    timestamp = models.DateTimeField(default=timezone.now)

    class Meta:
        db_table = 'coach_messages'
        ordering = ['timestamp']

    def __str__(self):
        return f"{self.sender} in {self.conversation.id}: {self.text[:30]}..."


class CoachActionPlan(models.Model):
    PRIORITY_CHOICES = (
        ('HIGH', 'High'),
        ('MEDIUM', 'Medium'),
        ('LOW', 'Low'),
    )

    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name='coach_action_plans')
    conversation = models.ForeignKey(AIConversation, on_delete=models.SET_NULL, null=True, blank=True)
    title = models.CharField(max_length=255)
    description = models.TextField(blank=True, default='')
    estimated_time_minutes = models.IntegerField(default=15)
    priority = models.CharField(max_length=20, choices=PRIORITY_CHOICES, default='MEDIUM')
    expected_outcome = models.TextField(blank=True, default='')
    is_completed = models.BooleanField(default=False)
    scheduled_date = models.DateField(null=True, blank=True)
    completed_at = models.DateTimeField(null=True, blank=True)
    created_at = models.DateTimeField(default=timezone.now)

    class Meta:
        db_table = 'coach_action_plans'
        ordering = ['-created_at']

    def __str__(self):
        return f"{self.title} ({self.priority}) - {self.user.email}"
