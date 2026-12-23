from django.urls import path
from .views import (
    CourseListView, CourseDetailView, LessonDetailView,
    LessonQuizSubmitView, UserProgressView, CertificateListView
)

urlpatterns = [
    path('academy/courses/', CourseListView.as_view(), name='academy-courses'),
    path('academy/courses/<int:pk>/', CourseDetailView.as_view(), name='academy-course-detail'),
    path('academy/lessons/<int:pk>/', LessonDetailView.as_view(), name='academy-lesson-detail'),
    path('academy/lessons/<int:pk>/quiz/', LessonQuizSubmitView.as_view(), name='academy-lesson-quiz'),
    path('academy/progress/', UserProgressView.as_view(), name='academy-progress'),
    path('academy/certificates/', CertificateListView.as_view(), name='academy-certificates'),
]
