from rest_framework import serializers
from .models import Roadmap, RoadmapTask

class RoadmapTaskSerializer(serializers.ModelSerializer):
    class Meta:
        model = RoadmapTask
        fields = ('id', 'title', 'description', 'category', 'order', 'is_completed', 'completed_at')


class RoadmapSerializer(serializers.ModelSerializer):
    tasks = RoadmapTaskSerializer(many=True, read_only=True)

    class Meta:
        model = Roadmap
        fields = ('id', 'current_stage', 'overall_progress_percentage', 'tasks', 'updated_at')
