from django.db import models
from django.conf import settings
from django.utils import timezone

class MentorProfile(models.Model):
    user = models.OneToOneField(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name='mentor_profile')
    title = models.CharField(max_length=200, default='Top Creator Mentor')
    bio = models.TextField(blank=True, default='')
    expertise = models.CharField(max_length=255, default='Shorts Growth, Storytelling, Monetization')
    years_of_experience = models.IntegerField(default=3)
    rating = models.FloatField(default=4.9)
    total_reviews = models.IntegerField(default=120)
    hourly_rate_inr = models.IntegerField(default=1499)
    is_verified = models.BooleanField(default=True)
    availability_schedule = models.JSONField(default=dict, blank=True)
    created_at = models.DateTimeField(default=timezone.now)

    class Meta:
        db_table = 'mentor_profiles'

    def __str__(self):
        return f"{self.user.full_name} - {self.title}"


class MentorPackage(models.Model):
    mentor = models.ForeignKey(MentorProfile, on_delete=models.CASCADE, related_name='packages')
    title = models.CharField(max_length=200)
    description = models.TextField(blank=True, default='')
    session_count = models.IntegerField(default=1)
    duration_minutes = models.IntegerField(default=45)
    price_inr = models.IntegerField(default=1499)
    features = models.JSONField(default=list, blank=True)

    class Meta:
        db_table = 'mentor_packages'

    def __str__(self):
        return f"{self.title} by {self.mentor.user.full_name} (₹{self.price_inr})"


class Booking(models.Model):
    STATUS_CHOICES = (
        ('PENDING', 'Pending Confirmation'),
        ('CONFIRMED', 'Confirmed'),
        ('COMPLETED', 'Completed'),
        ('CANCELLED', 'Cancelled'),
    )

    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name='mentor_bookings')
    mentor = models.ForeignKey(MentorProfile, on_delete=models.CASCADE, related_name='received_bookings')
    package = models.ForeignKey(MentorPackage, on_delete=models.SET_NULL, null=True, blank=True)
    session_date = models.DateField()
    session_time = models.CharField(max_length=50, default='16:00 - 17:00')
    status = models.CharField(max_length=20, choices=STATUS_CHOICES, default='CONFIRMED')
    notes = models.TextField(blank=True, default='')
    meeting_link = models.CharField(max_length=500, blank=True, default='https://meet.google.com/cr-mentor-demo')
    created_at = models.DateTimeField(default=timezone.now)

    class Meta:
        db_table = 'mentor_bookings'
        ordering = ['-session_date', '-created_at']

    def __str__(self):
        return f"Booking #{self.id}: {self.user.email} with {self.mentor.user.full_name} on {self.session_date}"
