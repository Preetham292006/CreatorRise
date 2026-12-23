from django.urls import path
from .views import CreatorDNAView, DomainListView

urlpatterns = [
    path('dna/assessment/', CreatorDNAView.as_view(), name='dna-assessment'),
    path('academy/domains/', DomainListView.as_view(), name='academy-domains'),
]
