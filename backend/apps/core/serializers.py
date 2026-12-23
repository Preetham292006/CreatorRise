from rest_framework import serializers
from .models import User, CreatorProfile

class UserSerializer(serializers.ModelSerializer):
    class Meta:
        model = User
        fields = ('id', 'email', 'full_name', 'role', 'created_at')
        read_only_fields = ('id', 'created_at')


class RegisterSerializer(serializers.Serializer):
    email = serializers.EmailField()
    password = serializers.CharField(min_length=8, write_only=True)
    full_name = serializers.CharField(max_length=255)
    role = serializers.ChoiceField(choices=User.ROLE_CHOICES, default='CREATOR')

    def validate_email(self, value):
        norm = value.lower().strip()
        if User.objects.filter(email=norm).exists():
            raise serializers.ValidationError("An account with this email address already exists.")
        return norm

    def create(self, validated_data):
        user = User.objects.create_user(
            email=validated_data['email'],
            password=validated_data['password'],
            full_name=validated_data['full_name'],
            role=validated_data.get('role', 'CREATOR')
        )
        CreatorProfile.objects.create(user=user)
        return user


class LoginSerializer(serializers.Serializer):
    email = serializers.EmailField()
    password = serializers.CharField(write_only=True)


class CreatorProfileSerializer(serializers.ModelSerializer):
    email = serializers.EmailField(source='user.email', read_only=True)
    full_name = serializers.CharField(source='user.full_name', read_only=True)
    role = serializers.CharField(source='user.role', read_only=True)

    class Meta:
        model = CreatorProfile
        fields = ('id', 'email', 'full_name', 'role', 'bio', 'website', 'avatar_url', 'social_handles', 'total_followers', 'created_at')
        read_only_fields = ('id', 'created_at')
