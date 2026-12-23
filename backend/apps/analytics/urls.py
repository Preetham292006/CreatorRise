from django.urls import path
from .views import (
    PerformanceRecordListCreateView, PerformanceRecordDetailView,
    AnalyticsSummaryView, AIDoctorView
)

urlpatterns = [
    path('analytics/records/', PerformanceRecordListCreateView.as_view(), name='analytics-records-list'),
    path('analytics/records/<int:pk>/', PerformanceRecordDetailView.as_view(), name='analytics-records-detail'),
    path('analytics/summary/', AnalyticsSummaryView.as_view(), name='analytics-summary'),
    path('analytics/doctor/', AIDoctorView.as_view(), name='analytics-doctor'),
]
