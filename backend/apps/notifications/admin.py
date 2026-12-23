from django.contrib import admin
from .models import Notification, SavedResource

@admin.register(Notification)
class NotificationAdmin(admin.ModelAdmin):
    list_display = ('id', 'title', 'user', 'notification_type', 'is_read', 'created_at')
    list_filter = ('notification_type', 'is_read')
    search_fields = ('title', 'message', 'user__email')

@admin.register(SavedResource)
class SavedResourceAdmin(admin.ModelAdmin):
    list_display = ('id', 'user', 'resource_type', 'resource_id', 'title', 'saved_at')
    list_filter = ('resource_type',)
    search_fields = ('title', 'notes', 'user__email')
