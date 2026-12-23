from rest_framework import serializers
from .models import Trend, SavedTrend

class TrendSerializer(serializers.ModelSerializer):
    is_saved = serializers.SerializerMethodField()
    personalized_relevance_score = serializers.SerializerMethodField()

    class Meta:
        model = Trend
        fields = '__all__'

    def get_is_saved(self, obj):
        user = self.context.get('request').user if 'request' in self.context else None
        if user and user.is_authenticated:
            return SavedTrend.objects.filter(user=user, trend=obj).exists()
        return False

    def get_personalized_relevance_score(self, obj):
        user = self.context.get('request').user if 'request' in self.context else None
        score = 65
        if user and user.is_authenticated and hasattr(user, 'creator_dna'):
            dna = user.creator_dna
            if dna.primary_domain and dna.primary_domain.lower() in (obj.niche or '').lower():
                score += 25
            if dna.selected_platforms and (obj.platform or '').lower() in dna.selected_platforms.lower():
                score += 10
        return min(score, 100)
