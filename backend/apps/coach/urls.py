from django.urls import path
from .views import (
    AICoachChatView, AICoachDiagnosticView, AICoachActionPlanGenerateView,
    ConversationListCreateView, ConversationDetailView, ConversationMessageCreateView
)

urlpatterns = [
    path('ai/coach/chat/', AICoachChatView.as_view(), name='ai-coach-chat'),
    path('ai/coach/diagnose/', AICoachDiagnosticView.as_view(), name='ai-coach-diagnose'),
    path('ai/coach/action-plans/generate/', AICoachActionPlanGenerateView.as_view(), name='ai-coach-action-plans-generate'),
    path('ai/conversations/', ConversationListCreateView.as_view(), name='ai-conversations-list'),
    path('ai/conversations/<int:pk>/', ConversationDetailView.as_view(), name='ai-conversation-detail'),
    path('ai/conversations/<int:pk>/messages/', ConversationMessageCreateView.as_view(), name='ai-conversation-message'),
]
