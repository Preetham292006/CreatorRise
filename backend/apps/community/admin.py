from django.contrib import admin
from .models import CommunityPost, CommunityComment, CommunityLike, CommunityReport

@admin.register(CommunityPost)
class CommunityPostAdmin(admin.ModelAdmin):
    list_display = ('id', 'title', 'user', 'category', 'likes_count', 'comments_count', 'is_pinned', 'created_at')
    list_filter = ('category', 'is_pinned')
    search_fields = ('title', 'content', 'user__email')

@admin.register(CommunityComment)
class CommunityCommentAdmin(admin.ModelAdmin):
    list_display = ('id', 'user', 'post', 'created_at')
    search_fields = ('content', 'user__email')

@admin.register(CommunityLike)
class CommunityLikeAdmin(admin.ModelAdmin):
    list_display = ('id', 'user', 'post', 'created_at')

@admin.register(CommunityReport)
class CommunityReportAdmin(admin.ModelAdmin):
    list_display = ('id', 'user', 'post', 'reason', 'created_at')
