from django.contrib import admin
from .models import Domain, CreatorDNA

@admin.register(Domain)
class DomainAdmin(admin.ModelAdmin):
    list_display = ('id', 'name', 'icon_name')
    search_fields = ('name', 'description')

@admin.register(CreatorDNA)
class CreatorDNAAdmin(admin.ModelAdmin):
    list_display = ('id', 'user', 'primary_domain', 'experience_level', 'progress_score', 'updated_at')
    list_filter = ('experience_level', 'confidence_level')
    search_fields = ('user__email', 'primary_domain')
