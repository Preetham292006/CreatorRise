from django.urls import path
from .views import (
    MentorListView, MentorDetailView,
    BookingListCreateView, BookingDetailView
)

urlpatterns = [
    path('mentors/', MentorListView.as_view(), name='mentor-list'),
    path('mentors/<int:pk>/', MentorDetailView.as_view(), name='mentor-detail'),
    path('mentors/bookings/', BookingListCreateView.as_view(), name='booking-list-create'),
    path('mentors/bookings/<int:pk>/', BookingDetailView.as_view(), name='booking-detail'),
]
