from django.db import models
from django.conf import settings
from django.utils import timezone

class Trend(models.Model):
    topic = models.CharField(max_length=255, db_index=True)
    platform = models.CharField(max_length=50, blank=True, default='YouTube', db_index=True)
    niche = models.CharField(max_length=100, blank=True, default='Technology', db_index=True)
    why_trending = models.TextField(blank=True, default='')
    example_hook = models.TextField(blank=True, default='')
    suggested_title = models.TextField(blank=True, default='')
    recommended_format = models.CharField(max_length=50, blank=True, default='Shorts')
    freshness_indicator = models.CharField(max_length=50, blank=True, default='FRESH')
    source_and_date = models.CharField(max_length=255, blank=True, default='')
    description = models.TextField(blank=True, default='')
    category = models.CharField(max_length=100, blank=True, default='General')
    region = models.CharField(max_length=50, blank=True, default='GLOBAL', db_index=True)
    source_name = models.CharField(max_length=255, blank=True, default='')
    source_url = models.CharField(max_length=500, blank=True, default='')
    first_observed_timestamp = models.BigIntegerField(default=0)
    last_updated_timestamp = models.BigIntegerField(default=0)
    freshness_status = models.CharField(max_length=50, blank=True, default='UNKNOWN', db_index=True)
    evidence_summary = models.TextField(blank=True, default='')
    data_origin = models.CharField(max_length=50, blank=True, default='CURATED_SAMPLE')
    verification_status = models.CharField(max_length=50, blank=True, default='UNVERIFIED')

    class Meta:
        db_table = 'trends'
        ordering = ['-id']

    def __str__(self):
        return f"{self.topic} ({self.platform} - {self.niche}) [{self.verification_status}]"


class SavedTrend(models.Model):
    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name='saved_trends')
    trend = models.ForeignKey(Trend, on_delete=models.CASCADE, related_name='saved_by_users')
    saved_at = models.DateTimeField(default=timezone.now)

    class Meta:
        db_table = 'saved_trends'
        unique_together = ('user', 'trend')

    def __str__(self):
        return f"{self.user.email} saved {self.trend.topic}"
