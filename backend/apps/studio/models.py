from django.db import models
from django.conf import settings
from django.utils import timezone

class ContentPlan(models.Model):
    STATUS_CHOICES = (
        ('DRAFT', 'Draft'),
        ('PLANNED', 'Planned'),
        ('SCRIPTED', 'Scripted'),
        ('RECORDED', 'Recorded'),
        ('EDITED', 'Edited'),
        ('PUBLISHED', 'Published'),
    )

    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name='content_plans')
    title = models.CharField(max_length=255)
    format = models.CharField(max_length=50, blank=True, default='Short-form Video')
    niche = models.CharField(max_length=100, blank=True, default='Technology')
    hook = models.TextField(blank=True, default='')
    outline = models.TextField(blank=True, default='')
    call_to_action = models.TextField(blank=True, default='')
    thumbnail_concept = models.TextField(blank=True, default='')
    status = models.CharField(max_length=20, choices=STATUS_CHOICES, default='DRAFT')
    scheduled_date = models.DateField(null=True, blank=True)
    checklist_completed_count = models.IntegerField(default=0)
    created_at = models.DateTimeField(default=timezone.now)
    updated_at = models.DateTimeField(auto_now=True)

    class Meta:
        db_table = 'content_plans'
        ordering = ['-created_at']

    def __str__(self):
        return f"{self.title} ({self.status}) - {self.user.email}"


class StudioGeneration(models.Model):
    TYPE_CHOICES = (
        ('IDEA', 'Idea Generation'),
        ('SCRIPT', 'Script Generation'),
        ('HOOK', 'Hook Generation'),
        ('TITLE_CAPTION', 'Title & Caption Generation'),
        ('THUMBNAIL', 'Thumbnail Concept Generation'),
        ('REPURPOSE', 'Content Repurposing'),
        ('IMPROVEMENT', 'Script Improvement'),
    )

    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name='studio_generations')
    generation_type = models.CharField(max_length=50, choices=TYPE_CHOICES)
    input_prompt = models.TextField()
    output_content = models.TextField()
    status = models.CharField(max_length=50, default='SUCCESS')
    created_at = models.DateTimeField(default=timezone.now)
    updated_at = models.DateTimeField(auto_now=True)

    class Meta:
        db_table = 'studio_generations'
        ordering = ['-created_at']

    def __str__(self):
        return f"{self.generation_type} for {self.user.email} at {self.created_at}"
