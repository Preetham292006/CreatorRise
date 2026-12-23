from django.contrib import admin
from .models import Trend, SavedTrend

@admin.register(Trend)
class TrendAdmin(admin.ModelAdmin):
    list_display = ('id', 'topic', 'platform', 'niche', 'region', 'freshness_status', 'verification_status', 'data_origin')
    list_filter = ('platform', 'niche', 'region', 'freshness_status', 'verification_status', 'data_origin')
    search_fields = ('topic', 'why_trending', 'example_hook', 'suggested_title')

@admin.register(SavedTrend)
class SavedTrendAdmin(admin.ModelAdmin):
    list_display = ('id', 'user', 'trend', 'saved_at')
    search_fields = ('user__email', 'trend__topic')
