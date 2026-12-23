from django.utils import timezone
from rest_framework.views import APIView
from rest_framework.permissions import IsAuthenticated
from .models import Roadmap, RoadmapTask
from .serializers import RoadmapSerializer, RoadmapTaskSerializer
from apps.core.responses import success_response, error_response

class RoadmapView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request):
        roadmap, created = Roadmap.objects.get_or_create(user=request.user)
        if created or not roadmap.tasks.exists():
            default_tasks = [
                ("Complete Creator DNA Assessment", "Define your niche, platforms, and goals.", "FOUNDATIONS", 1, True),
                ("Set Up YouTube Channel & Bio", "Configure custom URL and branding.", "FOUNDATIONS", 2, True),
                ("Publish First 5 Structured Shorts", "Apply the 3-second hook framework.", "CREATION", 3, False),
                ("Conduct First Retention Curve Audit", "Spot drop-off points in your videos.", "CREATION", 4, False),
                ("Establish 3x Weekly Publishing Cadence", "Batch record and schedule in calendar.", "GROWTH", 5, False),
                ("Reach 1,000 Subscribers & 4,000 Watch Hours", "Unlock monetization partner tiers.", "MONETIZATION", 6, False),
            ]
            for title, desc, cat, order, comp in default_tasks:
                RoadmapTask.objects.create(
                    user=request.user, roadmap=roadmap,
                    title=title, description=desc, category=cat, order=order, is_completed=comp
                )

        # Update percentage
        total = roadmap.tasks.count()
        done = roadmap.tasks.filter(is_completed=True).count()
        roadmap.overall_progress_percentage = int((done / total) * 100) if total > 0 else 0
        roadmap.save()

        return success_response(data=RoadmapSerializer(roadmap).data)


class RoadmapTaskCompleteView(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request, pk):
        try:
            task = RoadmapTask.objects.get(id=pk, user=request.user)
            task.is_completed = not task.is_completed # Toggle
            task.completed_at = timezone.now() if task.is_completed else None
            task.save()

            roadmap = task.roadmap
            total = roadmap.tasks.count()
            done = roadmap.tasks.filter(is_completed=True).count()
            roadmap.overall_progress_percentage = int((done / total) * 100) if total > 0 else 0
            roadmap.save()

            return success_response(
                data=RoadmapTaskSerializer(task).data,
                message=f"Task {'completed' if task.is_completed else 'marked pending'}"
            )
        except RoadmapTask.DoesNotExist:
            return error_response(message="Roadmap task not found", status_code=404)
