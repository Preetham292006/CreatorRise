from django.contrib import admin
from .models import ContentPlan, StudioGeneration

@admin.register(ContentPlan)
class ContentPlanAdmin(admin.ModelAdmin):
    list_display = ('id', 'title', 'user', 'format', 'niche', 'status', 'scheduled_date')
    list_filter = ('status', 'format', 'niche')
    search_fields = ('title', 'hook', 'user__email')

@admin.register(StudioGeneration)
class StudioGenerationAdmin(admin.ModelAdmin):
    list_display = ('id', 'generation_type', 'user', 'status', 'created_at')
    list_filter = ('generation_type', 'status')
    search_fields = ('input_prompt', 'output_content', 'user__email')
