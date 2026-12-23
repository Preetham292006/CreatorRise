from rest_framework import serializers
from .models import ContentPlan, StudioGeneration

class ContentPlanSerializer(serializers.ModelSerializer):
    class Meta:
        model = ContentPlan
        fields = '__all__'
        read_only_fields = ('user', 'created_at', 'updated_at')


class StudioGenerationSerializer(serializers.ModelSerializer):
    class Meta:
        model = StudioGeneration
        fields = '__all__'
        read_only_fields = ('user', 'created_at', 'updated_at')
