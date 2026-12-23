from django.db import models
from django.conf import settings
from django.utils import timezone

class CommunityPost(models.Model):
    CATEGORY_CHOICES = (
        ('GENERAL', 'General Discussion'),
        ('FEEDBACK', 'Video & Script Feedback'),
        ('COLLABORATION', 'Creator Collaboration'),
        ('EQUIPMENT', 'Gear & Tech Help'),
        ('MILESTONE', 'Wins & Milestones'),
    )

    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name='community_posts')
    title = models.CharField(max_length=255)
    content = models.TextField()
    category = models.CharField(max_length=50, choices=CATEGORY_CHOICES, default='GENERAL')
    likes_count = models.IntegerField(default=0)
    comments_count = models.IntegerField(default=0)
    is_pinned = models.BooleanField(default=False)
    created_at = models.DateTimeField(default=timezone.now)
    updated_at = models.DateTimeField(auto_now=True)

    class Meta:
        db_table = 'community_posts'
        ordering = ['-is_pinned', '-created_at']

    def __str__(self):
        return f"{self.title} by {self.user.full_name}"


class CommunityComment(models.Model):
    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name='community_comments')
    post = models.ForeignKey(CommunityPost, on_delete=models.CASCADE, related_name='comments')
    content = models.TextField()
    created_at = models.DateTimeField(default=timezone.now)

    class Meta:
        db_table = 'community_comments'
        ordering = ['created_at']

    def __str__(self):
        return f"Comment by {self.user.full_name} on {self.post.title}"


class CommunityLike(models.Model):
    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE)
    post = models.ForeignKey(CommunityPost, on_delete=models.CASCADE, related_name='likes')
    created_at = models.DateTimeField(default=timezone.now)

    class Meta:
        db_table = 'community_likes'
        unique_together = ('user', 'post')


class CommunityReport(models.Model):
    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE)
    post = models.ForeignKey(CommunityPost, on_delete=models.CASCADE)
    reason = models.TextField()
    created_at = models.DateTimeField(default=timezone.now)

    class Meta:
        db_table = 'community_reports'
