from django.contrib import admin
from .models import AIConversation, AIMessage, CoachActionPlan

@admin.register(AIConversation)
class AIConversationAdmin(admin.ModelAdmin):
    list_display = ('id', 'title', 'user', 'created_at', 'updated_at')
    search_fields = ('title', 'summary', 'user__email')

@admin.register(AIMessage)
class AIMessageAdmin(admin.ModelAdmin):
    list_display = ('id', 'conversation', 'sender', 'timestamp')
    list_filter = ('sender',)
    search_fields = ('text', 'conversation__user__email')

@admin.register(CoachActionPlan)
class CoachActionPlanAdmin(admin.ModelAdmin):
    list_display = ('id', 'title', 'user', 'priority', 'estimated_time_minutes', 'is_completed', 'scheduled_date')
    list_filter = ('priority', 'is_completed')
    search_fields = ('title', 'description', 'user__email')
