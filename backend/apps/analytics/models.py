from django.db import models
from django.conf import settings
from django.utils import timezone

class PerformanceRecord(models.Model):
    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name='performance_records')
    platform = models.CharField(max_length=50, default='YouTube')
    video_title = models.CharField(max_length=255)
    format = models.CharField(max_length=50, default='Short-form Video')
    views = models.IntegerField(default=0)
    watch_time_hours = models.FloatField(default=0.0)
    retention_rate = models.FloatField(default=0.0) # Percentage e.g. 55.4
    ctr_rate = models.FloatField(default=0.0)       # Percentage e.g. 6.2
    followers_gained = models.IntegerField(default=0)
    engagement_rate = models.FloatField(default=0.0) # Percentage e.g. 8.5
    publish_date = models.DateField(default=timezone.now)
    notes = models.TextField(blank=True, default='')
    created_at = models.DateTimeField(default=timezone.now)

    class Meta:
        db_table = 'performance_records'
        ordering = ['-publish_date', '-created_at']

    def __str__(self):
        return f"{self.video_title} ({self.views} views) - {self.user.email}"
