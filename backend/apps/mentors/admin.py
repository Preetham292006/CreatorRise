from django.contrib import admin
from .models import MentorProfile, MentorPackage, Booking

@admin.register(MentorProfile)
class MentorProfileAdmin(admin.ModelAdmin):
    list_display = ('id', 'user', 'title', 'years_of_experience', 'rating', 'hourly_rate_inr', 'is_verified')
    list_filter = ('is_verified',)
    search_fields = ('user__full_name', 'user__email', 'title', 'expertise')

@admin.register(MentorPackage)
class MentorPackageAdmin(admin.ModelAdmin):
    list_display = ('id', 'title', 'mentor', 'session_count', 'duration_minutes', 'price_inr')
    search_fields = ('title', 'mentor__user__full_name')

@admin.register(Booking)
class BookingAdmin(admin.ModelAdmin):
    list_display = ('id', 'user', 'mentor', 'session_date', 'session_time', 'status')
    list_filter = ('status', 'session_date')
    search_fields = ('user__email', 'mentor__user__full_name')
