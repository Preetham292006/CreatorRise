from django.urls import path
from .views import EquipmentListView, EquipmentRecommendationsView, SavedEquipmentView

urlpatterns = [
    path('equipment/', EquipmentListView.as_view(), name='equipment-list'),
    path('equipment/recommendations/', EquipmentRecommendationsView.as_view(), name='equipment-recommendations'),
    path('equipment/saved/', SavedEquipmentView.as_view(), name='equipment-saved'),
]
