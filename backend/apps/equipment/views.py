from rest_framework.views import APIView
from rest_framework.permissions import IsAuthenticated, AllowAny
from .models import Equipment, SavedEquipment
from .serializers import EquipmentSerializer, SavedEquipmentSerializer
from apps.core.responses import success_response, error_response

class EquipmentListView(APIView):
    permission_classes = [AllowAny]

    def get(self, request):
        category = request.query_params.get('category')
        level = request.query_params.get('level')
        qs = Equipment.objects.all()

        if category and category != 'ALL':
            qs = qs.filter(category__iexact=category)
        if level:
            qs = qs.filter(creator_level__iexact=level)

        return success_response(data=EquipmentSerializer(qs, many=True).data)


class EquipmentRecommendationsView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request):
        budget = 15000
        level = 'BEGINNER'

        if hasattr(request.user, 'creator_dna'):
            dna = request.user.creator_dna
            budget = dna.equipment_budget_inr or budget
            level = dna.experience_level or level

        qs = Equipment.objects.filter(estimated_price_inr__lte=budget + 5000).order_by('estimated_price_inr')
        if not qs.exists():
            qs = Equipment.objects.all()[:4]

        data = {
            "creator_budget_inr": budget,
            "creator_level": level,
            "recommendations": EquipmentSerializer(qs, many=True).data,
            "priority_recommendation": "Audio is 50% of the video experience. Upgrade your microphone before camera bodies."
        }
        return success_response(data=data)


class SavedEquipmentView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request):
        saved = SavedEquipment.objects.filter(user=request.user)
        return success_response(data=SavedEquipmentSerializer(saved, many=True).data)

    def post(self, request):
        equipment_id = request.data.get('equipment_id')
        if not equipment_id:
            return error_response(message="equipment_id is required")
        try:
            eq = Equipment.objects.get(id=equipment_id)
            SavedEquipment.objects.get_or_create(user=request.user, equipment=eq)
            return success_response(message="Equipment saved to your gear kit")
        except Equipment.DoesNotExist:
            return error_response(message="Equipment not found", status_code=404)

    def delete(self, request):
        equipment_id = request.data.get('equipment_id') or request.query_params.get('equipment_id')
        if not equipment_id:
            return error_response(message="equipment_id is required")
        SavedEquipment.objects.filter(user=request.user, equipment_id=equipment_id).delete()
        return success_response(message="Equipment removed from your saved gear")
