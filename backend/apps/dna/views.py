from rest_framework.views import APIView
from rest_framework.permissions import IsAuthenticated, AllowAny
from .models import Domain, CreatorDNA
from .serializers import DomainSerializer, CreatorDNASerializer
from apps.core.responses import success_response, error_response

class CreatorDNAView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request):
        dna, created = CreatorDNA.objects.get_or_create(user=request.user)
        return success_response(data=CreatorDNASerializer(dna).data)

    def post(self, request):
        return self._save_dna(request)

    def put(self, request):
        return self._save_dna(request)

    def _save_dna(self, request):
        dna, _ = CreatorDNA.objects.get_or_create(user=request.user)
        data = request.data.copy()

        # Handle list conversions if passed as arrays from Retrofit
        if isinstance(data.get('selected_platforms'), list):
            data['selected_platforms'] = ", ".join(data['selected_platforms'])
        if isinstance(data.get('selected_domains'), list):
            data['selected_domains'] = ", ".join(data['selected_domains'])
        if isinstance(data.get('secondary_domains'), list):
            data['secondary_domains'] = ", ".join(data['secondary_domains'])

        # Compute dynamic Creator Progress / Readiness Score (0-100)
        score = 40
        exp = str(data.get('experience_level', dna.experience_level)).upper()
        if 'ADVANCED' in exp or 'PRO' in exp:
            score += 25
        elif 'INTERMEDIATE' in exp:
            score += 15
        else:
            score += 5

        comfort = str(data.get('camera_comfort', dna.camera_comfort)).upper()
        if 'HIGH' in comfort:
            score += 15
        elif 'MEDIUM' in comfort:
            score += 10
        else:
            score += 5

        daily_hrs = float(data.get('daily_hours', dna.daily_hours) or 2.0)
        if daily_hrs >= 4:
            score += 10
        elif daily_hrs >= 2:
            score += 7
        else:
            score += 3

        budget = int(data.get('equipment_budget_inr', dna.equipment_budget_inr) or 0)
        if budget > 20000:
            score += 10
        elif budget > 5000:
            score += 7
        else:
            score += 3

        data['progress_score'] = min(score, 100)

        serializer = CreatorDNASerializer(dna, data=data, partial=True)
        if serializer.is_valid():
            saved_dna = serializer.save(user=request.user, is_synced=True)
            res_data = {
                "user_id": request.user.id,
                "readiness_score": saved_dna.progress_score,
                "archetype": "High-Growth Visual Creator" if saved_dna.camera_comfort == "HIGH" else "Strategic Tech Storyteller",
                "recommended_focus": saved_dna.primary_domain or "Technology & Gadgets",
                "personalized_summary": f"Your DNA reflects strong readiness for {saved_dna.primary_domain or 'short-form video'}. Start with Course 4 in the Academy to master hook velocity.",
                "dna": CreatorDNASerializer(saved_dna).data
            }
            return success_response(data=res_data, message="Creator DNA saved successfully")
        return error_response(message="Failed to save Creator DNA", errors=serializer.errors)


class DomainListView(APIView):
    permission_classes = [AllowAny]

    def get(self, request):
        domains = Domain.objects.all()
        return success_response(data=DomainSerializer(domains, many=True).data)
