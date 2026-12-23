from rest_framework import serializers
from .models import Course, Lesson, LessonProgress, Certificate

class LessonSerializer(serializers.ModelSerializer):
    course_number = serializers.IntegerField(source='course.course_number', read_only=True)

    class Meta:
        model = Lesson
        fields = '__all__'


class CourseSerializer(serializers.ModelSerializer):
    lessons = LessonSerializer(many=True, read_only=True)

    class Meta:
        model = Course
        fields = '__all__'


class LessonProgressSerializer(serializers.ModelSerializer):
    class Meta:
        model = LessonProgress
        fields = '__all__'
        read_only_fields = ('user', 'completed_at')


class CertificateSerializer(serializers.ModelSerializer):
    course_title = serializers.CharField(source='course.title', read_only=True)
    recipient_name = serializers.CharField(source='user.full_name', read_only=True)

    class Meta:
        model = Certificate
        fields = ('id', 'certificate_code', 'course_title', 'recipient_name', 'issued_at')
