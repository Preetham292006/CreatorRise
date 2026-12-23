from rest_framework.views import APIView
from rest_framework.permissions import IsAuthenticated, AllowAny
from .models import MentorProfile, Booking
from .serializers import MentorProfileSerializer, BookingSerializer
from apps.core.responses import success_response, error_response

class MentorListView(APIView):
    permission_classes = [AllowAny]

    def get(self, request):
        mentors = MentorProfile.objects.filter(is_verified=True)
        return success_response(data=MentorProfileSerializer(mentors, many=True).data)


class MentorDetailView(APIView):
    permission_classes = [AllowAny]

    def get(self, request, pk):
        try:
            mentor = MentorProfile.objects.get(id=pk)
            return success_response(data=MentorProfileSerializer(mentor).data)
        except MentorProfile.DoesNotExist:
            return error_response(message="Mentor profile not found", status_code=404)


class BookingListCreateView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request):
        bookings = Booking.objects.filter(user=request.user).order_by('-session_date', '-created_at')
        return success_response(data=BookingSerializer(bookings, many=True).data)

    def post(self, request):
        serializer = BookingSerializer(data=request.data)
        if serializer.is_valid():
            # Check for overlapping confirmed booking for this mentor at the same session date/time
            mentor_id = request.data.get('mentor')
            session_date = request.data.get('session_date')
            session_time = request.data.get('session_time')

            conflict = Booking.objects.filter(
                mentor_id=mentor_id,
                session_date=session_date,
                session_time=session_time,
                status='CONFIRMED'
            ).exists()

            if conflict:
                return error_response(message="This mentor is already booked for this specific date and time slot. Please choose another time.")

            booking = serializer.save(user=request.user, status='CONFIRMED')
            return success_response(data=BookingSerializer(booking).data, status_code=201, message="Mentorship session booked successfully")
        return error_response(message="Failed to book session", errors=serializer.errors)


class BookingDetailView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request, pk):
        try:
            booking = Booking.objects.get(id=pk, user=request.user)
            return success_response(data=BookingSerializer(booking).data)
        except Booking.DoesNotExist:
            return error_response(message="Booking not found", status_code=404)

    def put(self, request, pk):
        try:
            booking = Booking.objects.get(id=pk, user=request.user)
            serializer = BookingSerializer(booking, data=request.data, partial=True)
            if serializer.is_valid():
                serializer.save()
                return success_response(data=serializer.data, message="Booking updated")
            return error_response(message="Update failed", errors=serializer.errors)
        except Booking.DoesNotExist:
            return error_response(message="Booking not found", status_code=404)
