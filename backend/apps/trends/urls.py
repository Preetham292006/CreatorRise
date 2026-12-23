from django.urls import path
from .views import (
    TrendListView, TrendDetailView, TrendAnalysisView,
    SaveTrendView, SavedTrendsListView
)

urlpatterns = [
    path('trends/', TrendListView.as_view(), name='trend-list'),
    path('trends/saved/', SavedTrendsListView.as_view(), name='saved-trends-list'),
    path('trends/<int:pk>/', TrendDetailView.as_view(), name='trend-detail'),
    path('trends/<int:pk>/analyze/', TrendAnalysisView.as_view(), name='trend-analyze'),
    path('trends/<int:pk>/save/', SaveTrendView.as_view(), name='trend-save'),
]
