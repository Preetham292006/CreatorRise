from django.urls import path
from rest_framework_simplejwt.views import TokenRefreshView
from .views import RegisterView, LoginView, PasswordResetView, ProfileView, DashboardSummaryView

urlpatterns = [
    path('auth/register/', RegisterView.as_view(), name='auth-register'),
    path('auth/login/', LoginView.as_view(), name='auth-login'),
    path('auth/password-reset/', PasswordResetView.as_view(), name='auth-password-reset'),
    path('auth/token/refresh/', TokenRefreshView.as_view(), name='token-refresh'),
    path('auth/profile/', ProfileView.as_view(), name='auth-profile'),
    path('dashboard/', DashboardSummaryView.as_view(), name='dashboard-summary'),
]
