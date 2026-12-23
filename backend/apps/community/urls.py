from django.urls import path
from .views import (
    PostListCreateView, PostDetailView,
    CommentListCreateView, LikePostView, ReportPostView
)

urlpatterns = [
    path('community/posts/', PostListCreateView.as_view(), name='community-post-list'),
    path('community/posts/<int:pk>/', PostDetailView.as_view(), name='community-post-detail'),
    path('community/posts/<int:pk>/comments/', CommentListCreateView.as_view(), name='community-post-comments'),
    path('community/posts/<int:pk>/like/', LikePostView.as_view(), name='community-post-like'),
    path('community/posts/<int:pk>/report/', ReportPostView.as_view(), name='community-post-report'),
]
