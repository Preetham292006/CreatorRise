from django.db import models
from django.conf import settings
from django.utils import timezone

class Roadmap(models.Model):
    user = models.OneToOneField(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name='roadmap')
    current_stage = models.CharField(max_length=100, default='Foundations & Setup')
    overall_progress_percentage = models.IntegerField(default=15)
    updated_at = models.DateTimeField(auto_now=True)

    class Meta:
        db_table = 'roadmaps'

    def __str__(self):
        return f"Roadmap for {self.user.email} ({self.overall_progress_percentage}%)"


class RoadmapTask(models.Model):
    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name='roadmap_tasks')
    roadmap = models.ForeignKey(Roadmap, on_delete=models.CASCADE, related_name='tasks')
    title = models.CharField(max_length=255)
    description = models.TextField(blank=True, default='')
    category = models.CharField(max_length=100, default='FOUNDATIONS')
    order = models.IntegerField(default=1)
    is_completed = models.BooleanField(default=False)
    completed_at = models.DateTimeField(null=True, blank=True)

    class Meta:
        db_table = 'roadmap_tasks'
        ordering = ['order']

    def __str__(self):
        return f"{self.title} [{'DONE' if self.is_completed else 'PENDING'}]"
