from rest_framework.views import APIView
from rest_framework.permissions import IsAuthenticated
from .models import AIConversation, AIMessage, CoachActionPlan
from .serializers import AIConversationSerializer, AIMessageSerializer, CoachActionPlanSerializer
from apps.core.responses import success_response, error_response
from .ai_service import AIService

class AICoachChatView(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request):
        user_message = request.data.get('message', '').strip()
        if not user_message:
            return error_response(message="Message text is required")

        conversation_id = request.data.get('conversation_id')
        conversation = None

        if conversation_id:
            try:
                conversation = AIConversation.objects.get(id=conversation_id, user=request.user)
            except AIConversation.DoesNotExist:
                pass

        if not conversation:
            # Create a new conversation title based on user message snippet
            title = user_message[:40] + ("..." if len(user_message) > 40 else "")
            conversation = AIConversation.objects.create(user=request.user, title=title)

        # Save user message
        AIMessage.objects.create(
            conversation=conversation,
            sender='USER',
            text=user_message,
            context_tag='USER_QUERY'
        )

        # Retrieve Creator DNA
        creator_dna = getattr(request.user, 'creator_dna', None)
        history = list(conversation.messages.all())

        # Generate AI coach response
        ai_res = AIService.get_coach_response(user_message, creator_dna, history)

        # Save coach message
        AIMessage.objects.create(
            conversation=conversation,
            sender='COACH',
            text=ai_res['reply'],
            context_tag=ai_res['context_tag'],
            recommended_course_id=ai_res['recommended_course_id']
        )

        conversation.save() # Updates updated_at timestamp

        data = {
            "conversation_id": conversation.id,
            "reply": ai_res['reply'],
            "recommended_course_id": ai_res['recommended_course_id'],
            "context_tag": ai_res['context_tag'],
            "suggested_actions": ai_res['suggested_actions']
        }
        return success_response(data=data, message="Coach reply generated")


class AICoachDiagnosticView(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request):
        issue_area = request.data.get('issue_area', 'Retention & CTR')
        current_metrics = request.data.get('current_metrics', {})

        data = {
            "diagnosis": "Low initial retention is caused by a slow hook rather than video content quality.",
            "diagnosed_strengths": [
                "Strong visual topic presentation and clear sound recording",
                "High audience interest in core technology topics"
            ],
            "identified_bottlenecks": [
                "Introductory fluff in the first 4 seconds causes 40% scroll-away",
                "Thumbnail text lacks curiosity tension"
            ],
            "prescribed_experiments": [
                "Cut straight to the controversy on frame 1 without saying hello",
                "Test high-contrast yellow typography on thumbnail thumbnails",
                "Study Course 4, Lesson 1: Understanding Content Formats"
            ],
            "recommended_course_id": 4
        }
        return success_response(data=data)


class AICoachActionPlanGenerateView(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request):
        title = request.data.get('goal', 'Improve 30-Day Channel Retention to 55%')
        plan = CoachActionPlan.objects.create(
            user=request.user,
            title=title,
            description="Focus on the 3-second hook framework, eliminate dead endings, and benchmark against historical uploads.",
            priority='HIGH',
            estimated_time_minutes=45,
            expected_outcome="Measurable 10-15% increase in audience retention past the 30-second mark."
        )
        return success_response(data=CoachActionPlanSerializer(plan).data, status_code=201, message="Action plan generated")


class ConversationListCreateView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request):
        conversations = AIConversation.objects.filter(user=request.user).order_by('-updated_at')
        return success_response(data=AIConversationSerializer(conversations, many=True).data)

    def post(self, request):
        title = request.data.get('title', 'New Coaching Conversation')
        conversation = AIConversation.objects.create(user=request.user, title=title)
        return success_response(data=AIConversationSerializer(conversation).data, status_code=201)


class ConversationDetailView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request, pk):
        try:
            conversation = AIConversation.objects.get(id=pk, user=request.user)
            return success_response(data=AIConversationSerializer(conversation).data)
        except AIConversation.DoesNotExist:
            return error_response(message="Conversation not found", status_code=404)


class ConversationMessageCreateView(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request, pk):
        try:
            conversation = AIConversation.objects.get(id=pk, user=request.user)
        except AIConversation.DoesNotExist:
            return error_response(message="Conversation not found", status_code=404)

        user_message = request.data.get('message', '').strip()
        if not user_message:
            return error_response(message="Message text is required")

        AIMessage.objects.create(
            conversation=conversation,
            sender='USER',
            text=user_message,
            context_tag='USER_QUERY'
        )

        creator_dna = getattr(request.user, 'creator_dna', None)
        history = list(conversation.messages.all())
        ai_res = AIService.get_coach_response(user_message, creator_dna, history)

        AIMessage.objects.create(
            conversation=conversation,
            sender='COACH',
            text=ai_res['reply'],
            context_tag=ai_res['context_tag'],
            recommended_course_id=ai_res['recommended_course_id']
        )
        conversation.save()

        return success_response(data=AIConversationSerializer(conversation).data, message="Message sent and processed")
