from rest_framework.views import APIView
from rest_framework.permissions import IsAuthenticated, AllowAny
from django.db.models import Q
from .models import Trend, SavedTrend
from .serializers import TrendSerializer
from apps.core.responses import success_response, error_response

class TrendListView(APIView):
    permission_classes = [AllowAny]

    def get(self, request):
        qs = Trend.objects.all()

        platform = request.query_params.get('platform')
        if platform and platform != 'All':
            qs = qs.filter(platform__iexact=platform)

        niche = request.query_params.get('niche')
        if niche and niche != 'All':
            qs = qs.filter(niche__icontains=niche)

        region = request.query_params.get('region')
        if region:
            qs = qs.filter(region__iexact=region)

        freshness = request.query_params.get('freshness')
        if freshness:
            qs = qs.filter(freshness_status__iexact=freshness)

        search = request.query_params.get('search')
        if search:
            qs = qs.filter(Q(topic__icontains=search) | Q(why_trending__icontains=search) | Q(niche__icontains=search))

        serializer = TrendSerializer(qs, many=True, context={'request': request})
        return success_response(data=serializer.data)


class TrendDetailView(APIView):
    permission_classes = [AllowAny]

    def get(self, request, pk):
        try:
            trend = Trend.objects.get(id=pk)
            return success_response(data=TrendSerializer(trend, context={'request': request}).data)
        except Trend.DoesNotExist:
            return error_response(message="Trend not found", status_code=404)


class TrendAnalysisView(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request, pk):
        try:
            trend = Trend.objects.get(id=pk)
        except Trend.DoesNotExist:
            return error_response(message="Trend not found", status_code=404)

        data = {
            "trend_id": trend.id,
            "topic": trend.topic,
            "personalized_score": 85,
            "score_rationale": "High topical overlap with your primary niche (Technology) and chosen format (Shorts).",
            "content_opportunities": [
                {
                    "angle": "Beginner Teardown",
                    "hook": f"Everyone is talking about {trend.topic}, but here is what nobody mentions.",
                    "format": "Shorts (60s)"
                },
                {
                    "angle": "Contrarian Review",
                    "hook": f"Why 90% of people using {trend.topic} are wasting their time.",
                    "format": "Long-form Video (8m)"
                },
                {
                    "angle": "Actionable Cheat Sheet",
                    "hook": f"The exact 3-step checklist to leverage {trend.topic} today.",
                    "format": "Carousel & Reel"
                }
            ],
            "originality_guidance": "Add your personal project experience; do not regurgitate press releases."
        }
        return success_response(data=data, message="Trend analysis completed")


class SaveTrendView(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request, pk):
        try:
            trend = Trend.objects.get(id=pk)
            SavedTrend.objects.get_or_create(user=request.user, trend=trend)
            return success_response(message="Trend saved successfully")
        except Trend.DoesNotExist:
            return error_response(message="Trend not found", status_code=404)

    def delete(self, request, pk):
        try:
            trend = Trend.objects.get(id=pk)
            SavedTrend.objects.filter(user=request.user, trend=trend).delete()
            return success_response(message="Trend unsaved successfully")
        except Trend.DoesNotExist:
            return error_response(message="Trend not found", status_code=404)


class SavedTrendsListView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request):
        saved = SavedTrend.objects.filter(user=request.user).select_related('trend')
        trends = [s.trend for s in saved]
        serializer = TrendSerializer(trends, many=True, context={'request': request})
        return success_response(data=serializer.data)
