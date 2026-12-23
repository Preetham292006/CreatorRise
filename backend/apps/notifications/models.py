from django.db import models
from django.conf import settings
from django.utils import timezone

class Notification(models.Model):
    TYPE_CHOICES = (
        ('SYSTEM', 'System Alert'),
        ('COACH', 'AI Coach Update'),
        ('ACADEMY', 'Academy Progress'),
        ('COMMUNITY', 'Community Activity'),
        ('MENTOR', 'Mentorship Booking'),
    )

    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name='notifications')
    title = models.CharField(max_length=255)
    message = models.TextField()
    notification_type = models.CharField(max_length=50, choices=TYPE_CHOICES, default='SYSTEM')
    is_read = models.BooleanField(default=False)
    action_url = models.CharField(max_length=255, blank=True, default='')
    created_at = models.DateTimeField(default=timezone.now)

    class Meta:
        db_table = 'notifications'
        ordering = ['-created_at']

    def __str__(self):
        return f"{self.title} for {self.user.email} [{'READ' if self.is_read else 'UNREAD'}]"


class SavedResource(models.Model):
    TYPE_CHOICES = (
        ('TREND', 'Trend Radar Item'),
        ('EQUIPMENT', 'Gear Recommendation'),
        ('LESSON', 'Academy Lesson'),
        ('CONTENT', 'Studio Script / Idea'),
    )

    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name='saved_resources')
    resource_type = models.CharField(max_length=50, choices=TYPE_CHOICES)
    resource_id = models.IntegerField()
    title = models.CharField(max_length=255, blank=True, default='')
    notes = models.TextField(blank=True, default='')
    saved_at = models.DateTimeField(default=timezone.now)

    class Meta:
        db_table = 'saved_resources'
        ordering = ['-saved_at']

    def __str__(self):
        return f"{self.resource_type} #{self.resource_id} saved by {self.user.email}"
