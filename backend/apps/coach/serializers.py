from rest_framework import serializers
from .models import AIConversation, AIMessage, CoachActionPlan

class AIMessageSerializer(serializers.ModelSerializer):
    class Meta:
        model = AIMessage
        fields = ('id', 'sender', 'text', 'context_tag', 'recommended_course_id', 'timestamp')


class AIConversationSerializer(serializers.ModelSerializer):
    messages = AIMessageSerializer(many=True, read_only=True)

    class Meta:
        model = AIConversation
        fields = ('id', 'title', 'summary', 'messages', 'created_at', 'updated_at')
        read_only_fields = ('user', 'created_at', 'updated_at')


class CoachActionPlanSerializer(serializers.ModelSerializer):
    class Meta:
        model = CoachActionPlan
        fields = '__all__'
        read_only_fields = ('user', 'completed_at', 'created_at')
