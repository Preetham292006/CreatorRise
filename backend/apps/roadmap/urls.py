from django.urls import path
from .views import RoadmapView, RoadmapTaskCompleteView

urlpatterns = [
    path('roadmap/', RoadmapView.as_view(), name='roadmap-detail'),
    path('roadmap/tasks/<int:pk>/complete/', RoadmapTaskCompleteView.as_view(), name='roadmap-task-complete'),
]
