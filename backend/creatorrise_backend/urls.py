"""
CreatorRise Backend Root URL Configuration.
All API endpoints organized under /api/v1/
"""

from django.contrib import admin
from django.urls import path, include
from apps.core.responses import success_response

def api_root(request):
    return success_response(
        data={
            "app": "CreatorRise API",
            "version": "v1.0",
            "status": "online",
            "documentation": "/api/v1/docs/",
            "endpoints": [
                "/api/v1/auth/register/",
                "/api/v1/auth/login/",
                "/api/v1/auth/profile/",
                "/api/v1/dna/assessment/",
                "/api/v1/academy/courses/",
                "/api/v1/studio/scripts/generate/",
                "/api/v1/ai/coach/chat/",
                "/api/v1/trends/",
                "/api/v1/analytics/records/",
                "/api/v1/mentors/",
                "/api/v1/equipment/",
                "/api/v1/roadmap/",
                "/api/v1/community/posts/",
                "/api/v1/notifications/",
                "/api/v1/dashboard/"
            ]
        },
        message="CreatorRise Backend API Gateway is operational."
    )

urlpatterns = [
    path('admin/', admin.site.urls),
    path('', api_root, name='root'),
    path('api/v1/', api_root, name='api-v1-root'),

    # Modular apps endpoints under api/v1/
    path('api/v1/', include('apps.core.urls')),
    path('api/v1/', include('apps.dna.urls')),
    path('api/v1/', include('apps.academy.urls')),
    path('api/v1/', include('apps.studio.urls')),
    path('api/v1/', include('apps.coach.urls')),
    path('api/v1/', include('apps.trends.urls')),
    path('api/v1/', include('apps.analytics.urls')),
    path('api/v1/', include('apps.mentors.urls')),
    path('api/v1/', include('apps.equipment.urls')),
    path('api/v1/', include('apps.roadmap.urls')),
    path('api/v1/', include('apps.community.urls')),
    path('api/v1/', include('apps.notifications.urls')),
]
