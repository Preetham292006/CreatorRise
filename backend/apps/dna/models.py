from django.db import models
from django.conf import settings
from django.utils import timezone

class Domain(models.Model):
    name = models.CharField(max_length=200, unique=True, db_index=True)
    description = models.TextField(blank=True, default='')
    target_audience = models.TextField(blank=True, default='')
    beginner_opportunities = models.TextField(blank=True, default='')
    content_ideas = models.TextField(blank=True, default='')
    recommended_equipment = models.TextField(blank=True, default='')
    growth_strategy = models.TextField(blank=True, default='')
    monetization_options = models.TextField(blank=True, default='')
    icon_name = models.CharField(max_length=100, blank=True, default='')

    class Meta:
        db_table = 'domains'
        ordering = ['name']

    def __str__(self):
        return self.name


class CreatorDNA(models.Model):
    user = models.OneToOneField(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name='creator_dna')
    experience_level = models.CharField(max_length=50, blank=True, default='BEGINNER')
    camera_comfort = models.CharField(max_length=50, blank=True, default='MEDIUM')
    selected_platforms = models.TextField(blank=True, default='')
    selected_domains = models.TextField(blank=True, default='')
    daily_hours = models.FloatField(default=2.0)
    monthly_budget = models.FloatField(default=0.0)
    current_equipment = models.TextField(blank=True, default='')
    primary_goal = models.CharField(max_length=255, blank=True, default='')
    content_language = models.CharField(max_length=100, blank=True, default='English')
    progress_score = models.IntegerField(default=50)
    has_created_content = models.BooleanField(default=False)
    experience_duration = models.CharField(max_length=100, blank=True, default='')
    current_challenges = models.TextField(blank=True, default='')
    confidence_level = models.CharField(max_length=50, blank=True, default='MEDIUM')
    primary_domain = models.CharField(max_length=200, blank=True, default='')
    secondary_domains = models.TextField(blank=True, default='')
    platform_handles = models.TextField(blank=True, default='')
    camera_type = models.CharField(max_length=100, blank=True, default='')
    mic_type = models.CharField(max_length=100, blank=True, default='')
    lighting_type = models.CharField(max_length=100, blank=True, default='')
    editing_device = models.CharField(max_length=100, blank=True, default='')
    equipment_budget_inr = models.IntegerField(default=0)
    content_formats = models.TextField(blank=True, default='')
    publishing_frequency = models.CharField(max_length=100, blank=True, default='')
    short_term_ambition = models.TextField(blank=True, default='')
    long_term_ambition = models.TextField(blank=True, default='')
    is_synced = models.BooleanField(default=True)
    updated_at = models.DateTimeField(auto_now=True)

    class Meta:
        db_table = 'creator_dna'

    def __str__(self):
        return f"CreatorDNA of {self.user.email} (Score: {self.progress_score})"
