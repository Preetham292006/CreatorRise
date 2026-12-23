from django.contrib import admin
from .models import Roadmap, RoadmapTask

@admin.register(Roadmap)
class RoadmapAdmin(admin.ModelAdmin):
    list_display = ('id', 'user', 'current_stage', 'overall_progress_percentage', 'updated_at')
    search_fields = ('user__email',)

@admin.register(RoadmapTask)
class RoadmapTaskAdmin(admin.ModelAdmin):
    list_display = ('id', 'roadmap', 'title', 'category', 'order', 'is_completed')
    list_filter = ('category', 'is_completed')
    search_fields = ('title', 'description')
