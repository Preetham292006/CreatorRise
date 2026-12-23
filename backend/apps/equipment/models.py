from django.db import models
from django.conf import settings
from django.utils import timezone

class Equipment(models.Model):
    CATEGORY_CHOICES = (
        ('CAMERA', 'Camera & Lenses'),
        ('AUDIO', 'Microphones & Audio'),
        ('LIGHTING', 'Lighting & Softboxes'),
        ('ACCESSORY', 'Tripods & Mounts'),
        ('SOFTWARE', 'Editing Software & Apps'),
    )

    LEVEL_CHOICES = (
        ('BEGINNER', 'Beginner / Zero-Budget'),
        ('INTERMEDIATE', 'Intermediate / Prosumer'),
        ('PRO', 'Studio Pro'),
    )

    name = models.CharField(max_length=255)
    category = models.CharField(max_length=50, choices=CATEGORY_CHOICES)
    estimated_price_inr = models.IntegerField(default=0)
    creator_level = models.CharField(max_length=50, choices=LEVEL_CHOICES, default='BEGINNER')
    description = models.TextField(blank=True, default='')
    key_specs = models.TextField(blank=True, default='')
    pros = models.TextField(blank=True, default='')
    cons = models.TextField(blank=True, default='')
    buy_url = models.CharField(max_length=500, blank=True, default='')

    class Meta:
        db_table = 'equipment'
        ordering = ['category', 'estimated_price_inr']

    def __str__(self):
        return f"{self.name} ({self.category} - ₹{self.estimated_price_inr})"


class SavedEquipment(models.Model):
    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name='saved_equipment')
    equipment = models.ForeignKey(Equipment, on_delete=models.CASCADE)
    saved_at = models.DateTimeField(default=timezone.now)

    class Meta:
        db_table = 'saved_equipment'
        unique_together = ('user', 'equipment')

    def __str__(self):
        return f"{self.user.email} saved {self.equipment.name}"
