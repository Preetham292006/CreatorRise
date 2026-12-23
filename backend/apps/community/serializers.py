from rest_framework import serializers
from .models import CommunityPost, CommunityComment, CommunityLike

class CommunityCommentSerializer(serializers.ModelSerializer):
    author_name = serializers.CharField(source='user.full_name', read_only=True)
    author_role = serializers.CharField(source='user.role', read_only=True)

    class Meta:
        model = CommunityComment
        fields = ('id', 'author_name', 'author_role', 'content', 'created_at')
        read_only_fields = ('user', 'created_at')


class CommunityPostSerializer(serializers.ModelSerializer):
    author_name = serializers.CharField(source='user.full_name', read_only=True)
    author_role = serializers.CharField(source='user.role', read_only=True)
    is_liked = serializers.SerializerMethodField()
    comments = CommunityCommentSerializer(many=True, read_only=True)

    class Meta:
        model = CommunityPost
        fields = ('id', 'author_name', 'author_role', 'title', 'content', 'category', 'likes_count', 'comments_count', 'is_pinned', 'is_liked', 'comments', 'created_at')
        read_only_fields = ('user', 'likes_count', 'comments_count', 'is_pinned', 'created_at', 'updated_at')

    def get_is_liked(self, obj):
        user = self.context.get('request').user if 'request' in self.context else None
        if user and user.is_authenticated:
            return CommunityLike.objects.filter(user=user, post=obj).exists()
        return False
