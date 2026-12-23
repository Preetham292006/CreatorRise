import json
from rest_framework.views import APIView
from rest_framework.permissions import IsAuthenticated
from .models import ContentPlan, StudioGeneration
from .serializers import ContentPlanSerializer, StudioGenerationSerializer
from apps.core.responses import success_response, error_response
from apps.coach.ai_service import AIService

class BaseStudioGenerationView(APIView):
    permission_classes = [IsAuthenticated]

    def _save_generation(self, user, gen_type, prompt, content):
        StudioGeneration.objects.create(
            user=user,
            generation_type=gen_type,
            input_prompt=str(prompt),
            output_content=str(content),
            status='SUCCESS'
        )


class IdeaGenerateView(BaseStudioGenerationView):
    def post(self, request):
        topic = request.data.get('topic', 'Emerging Tech & AI Tools')
        format_type = request.data.get('format', 'Short-form Video')
        niche = request.data.get('niche', 'Technology')
        target_audience = request.data.get('target_audience', 'Beginner to Intermediate Creators')

        ideas = AIService.generate_ideas(topic, format_type, niche, target_audience)
        self._save_generation(request.user, 'IDEA', f"Topic: {topic}, Niche: {niche}", json.dumps(ideas))

        return success_response(data={"ideas": ideas}, message="Ideas generated successfully")


class ScriptGenerateView(BaseStudioGenerationView):
    def post(self, request):
        title = request.data.get('title', 'Why Agentic AI Changes Everything')
        topic = request.data.get('topic', title)
        format_type = request.data.get('format', 'Short-form Video')
        tone = request.data.get('tone', 'Energetic & Insightful')

        script = AIService.generate_script(title, topic, format_type, tone)
        self._save_generation(request.user, 'SCRIPT', f"Title: {title}, Format: {format_type}", json.dumps(script))

        return success_response(data=script, message="Script generated successfully")


class HookGenerateView(BaseStudioGenerationView):
    def post(self, request):
        topic = request.data.get('topic', 'Stop Making Boring Videos')
        format_type = request.data.get('format', 'Short-form Video')
        target_style = request.data.get('target_style', 'High Impact')

        hooks = AIService.generate_hooks(topic, format_type, target_style)
        self._save_generation(request.user, 'HOOK', f"Topic: {topic}", json.dumps(hooks))

        return success_response(data={"hooks": hooks}, message="Hooks generated successfully")


class TitleCaptionGenerateView(BaseStudioGenerationView):
    def post(self, request):
        script_summary = request.data.get('script_summary', request.data.get('topic', 'Mobile Videography Tips'))
        platform = request.data.get('platform', 'YouTube')

        titles_captions = AIService.generate_titles_and_captions(script_summary, platform)
        self._save_generation(request.user, 'TITLE_CAPTION', f"Summary: {script_summary}", json.dumps(titles_captions))

        return success_response(data=titles_captions, message="Titles and captions generated successfully")


class ThumbnailGenerateView(BaseStudioGenerationView):
    def post(self, request):
        title = request.data.get('title', '3 AI Tools That Feel Illegal')
        concept = AIService.generate_thumbnail_concept(title)
        self._save_generation(request.user, 'THUMBNAIL', f"Title: {title}", json.dumps(concept))

        return success_response(data=concept, message="Thumbnail concept generated successfully")


class RepurposeView(BaseStudioGenerationView):
    def post(self, request):
        original_text = request.data.get('content', '')
        source_format = request.data.get('source_format', 'Long-form Video')
        target_format = request.data.get('target_format', 'Vertical Short / Reel')

        repurposed = AIService.repurpose_content(original_text, source_format, target_format)
        self._save_generation(request.user, 'REPURPOSE', f"Original: {original_text[:100]}", json.dumps(repurposed))

        return success_response(data=repurposed, message="Content repurposed successfully")


class ImprovementView(BaseStudioGenerationView):
    def post(self, request):
        script_text = request.data.get('script_text', '')
        focus_area = request.data.get('focus_area', 'Retention Pacing & Hook')

        improved = AIService.improve_script(script_text, focus_area)
        self._save_generation(request.user, 'IMPROVEMENT', f"Focus: {focus_area}", json.dumps(improved))

        return success_response(data=improved, message="Script improved successfully")


class ContentCalendarListCreateView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request):
        plans = ContentPlan.objects.filter(user=request.user).order_by('scheduled_date', '-created_at')
        return success_response(data=ContentPlanSerializer(plans, many=True).data)

    def post(self, request):
        serializer = ContentPlanSerializer(data=request.data)
        if serializer.is_valid():
            plan = serializer.save(user=request.user)
            return success_response(data=ContentPlanSerializer(plan).data, status_code=201, message="Content plan created")
        return error_response(message="Failed to create content plan", errors=serializer.errors)


class ContentCalendarDetailView(APIView):
    permission_classes = [IsAuthenticated]

    def get_object(self, pk, user):
        try:
            return ContentPlan.objects.get(id=pk, user=user)
        except ContentPlan.DoesNotExist:
            return None

    def get(self, request, pk):
        plan = self.get_object(pk, request.user)
        if not plan:
            return error_response(message="Content plan not found", status_code=404)
        return success_response(data=ContentPlanSerializer(plan).data)

    def put(self, request, pk):
        plan = self.get_object(pk, request.user)
        if not plan:
            return error_response(message="Content plan not found", status_code=404)
        serializer = ContentPlanSerializer(plan, data=request.data, partial=True)
        if serializer.is_valid():
            serializer.save()
            return success_response(data=serializer.data, message="Content plan updated")
        return error_response(message="Update failed", errors=serializer.errors)

    def delete(self, request, pk):
        plan = self.get_object(pk, request.user)
        if not plan:
            return error_response(message="Content plan not found", status_code=404)
        plan.delete()
        return success_response(message="Content plan deleted successfully")
