from django.urls import path
from .views import NotificationListView, NotificationMarkReadView, SavedResourceListView

urlpatterns = [
    path('notifications/', NotificationListView.as_view(), name='notification-list'),
    path('notifications/<int:pk>/read/', NotificationMarkReadView.as_view(), name='notification-read'),
    path('resources/saved/', SavedResourceListView.as_view(), name='saved-resources-list'),
]
