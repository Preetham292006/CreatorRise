from django.contrib import admin
from .models import Equipment, SavedEquipment

@admin.register(Equipment)
class EquipmentAdmin(admin.ModelAdmin):
    list_display = ('id', 'name', 'category', 'estimated_price_inr', 'creator_level')
    list_filter = ('category', 'creator_level')
    search_fields = ('name', 'description')

@admin.register(SavedEquipment)
class SavedEquipmentAdmin(admin.ModelAdmin):
    list_display = ('id', 'user', 'equipment', 'saved_at')
    search_fields = ('user__email', 'equipment__name')
