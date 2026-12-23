from django.contrib import admin
from .models import PerformanceRecord

@admin.register(PerformanceRecord)
class PerformanceRecordAdmin(admin.ModelAdmin):
    list_display = ('id', 'video_title', 'user', 'platform', 'views', 'retention_rate', 'ctr_rate', 'publish_date')
    list_filter = ('platform', 'format')
    search_fields = ('video_title', 'user__email')
