from rest_framework.views import APIView
from rest_framework.permissions import IsAuthenticated
from .models import Notification, SavedResource
from .serializers import NotificationSerializer, SavedResourceSerializer
from apps.core.responses import success_response, error_response

class NotificationListView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request):
        notes = Notification.objects.filter(user=request.user).order_by('-created_at')
        unread_count = notes.filter(is_read=False).count()
        return success_response(
            data={"notifications": NotificationSerializer(notes, many=True).data, "unread_count": unread_count}
        )


class NotificationMarkReadView(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request, pk):
        try:
            note = Notification.objects.get(id=pk, user=request.user)
            note.is_read = True
            note.save()
            return success_response(message="Notification marked read")
        except Notification.DoesNotExist:
            return error_response(message="Notification not found", status_code=404)


class SavedResourceListView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request):
        res_type = request.query_params.get('type')
        qs = SavedResource.objects.filter(user=request.user)
        if res_type:
            qs = qs.filter(resource_type__iexact=res_type)
        return success_response(data=SavedResourceSerializer(qs, many=True).data)

    def post(self, request):
        serializer = SavedResourceSerializer(data=request.data)
        if serializer.is_valid():
            saved = serializer.save(user=request.user)
            return success_response(data=SavedResourceSerializer(saved).data, status_code=201, message="Resource saved")
        return error_response(message="Failed to save resource", errors=serializer.errors)
