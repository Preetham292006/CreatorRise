from rest_framework import serializers
from .models import Notification, SavedResource

class NotificationSerializer(serializers.ModelSerializer):
    class Meta:
        model = Notification
        fields = '__all__'
        read_only_fields = ('user', 'created_at')


class SavedResourceSerializer(serializers.ModelSerializer):
    class Meta:
        model = SavedResource
        fields = '__all__'
        read_only_fields = ('user', 'saved_at')
