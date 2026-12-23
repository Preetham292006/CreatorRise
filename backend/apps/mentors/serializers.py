from rest_framework import serializers
from .models import MentorProfile, MentorPackage, Booking

class MentorPackageSerializer(serializers.ModelSerializer):
    class Meta:
        model = MentorPackage
        fields = '__all__'


class MentorProfileSerializer(serializers.ModelSerializer):
    name = serializers.CharField(source='user.full_name', read_only=True)
    email = serializers.CharField(source='user.email', read_only=True)
    packages = MentorPackageSerializer(many=True, read_only=True)

    class Meta:
        model = MentorProfile
        fields = '__all__'


class BookingSerializer(serializers.ModelSerializer):
    mentor_name = serializers.CharField(source='mentor.user.full_name', read_only=True)
    user_name = serializers.CharField(source='user.full_name', read_only=True)

    class Meta:
        model = Booking
        fields = '__all__'
        read_only_fields = ('user', 'created_at')
