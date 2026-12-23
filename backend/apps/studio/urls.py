from django.urls import path
from .views import (
    IdeaGenerateView, ScriptGenerateView, HookGenerateView,
    TitleCaptionGenerateView, ThumbnailGenerateView, RepurposeView,
    ImprovementView, ContentCalendarListCreateView, ContentCalendarDetailView
)

urlpatterns = [
    path('studio/ideas/generate/', IdeaGenerateView.as_view(), name='studio-ideas-generate'),
    path('studio/scripts/generate/', ScriptGenerateView.as_view(), name='studio-scripts-generate'),
    path('studio/hooks/generate/', HookGenerateView.as_view(), name='studio-hooks-generate'),
    path('studio/titles/generate/', TitleCaptionGenerateView.as_view(), name='studio-titles-generate'),
    path('studio/thumbnails/generate/', ThumbnailGenerateView.as_view(), name='studio-thumbnails-generate'),
    path('studio/repurpose/', RepurposeView.as_view(), name='studio-repurpose'),
    path('studio/improve/', ImprovementView.as_view(), name='studio-improve'),
    path('studio/calendar/', ContentCalendarListCreateView.as_view(), name='studio-calendar-list'),
    path('studio/calendar/<int:pk>/', ContentCalendarDetailView.as_view(), name='studio-calendar-detail'),
]
