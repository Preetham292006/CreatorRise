from rest_framework.views import APIView
from rest_framework.permissions import IsAuthenticated, AllowAny
from .models import CommunityPost, CommunityComment, CommunityLike, CommunityReport
from .serializers import CommunityPostSerializer, CommunityCommentSerializer
from apps.core.responses import success_response, error_response

class PostListCreateView(APIView):
    def get_permissions(self):
        if self.request.method == 'GET':
            return [AllowAny()]
        return [IsAuthenticated()]

    def get(self, request):
        category = request.query_params.get('category')
        qs = CommunityPost.objects.all()
        if category and category != 'ALL':
            qs = qs.filter(category__iexact=category)

        serializer = CommunityPostSerializer(qs, many=True, context={'request': request})
        return success_response(data=serializer.data)

    def post(self, request):
        serializer = CommunityPostSerializer(data=request.data, context={'request': request})
        if serializer.is_valid():
            post = serializer.save(user=request.user)
            return success_response(data=CommunityPostSerializer(post, context={'request': request}).data, status_code=201, message="Post published to community")
        return error_response(message="Failed to create post", errors=serializer.errors)


class PostDetailView(APIView):
    def get_permissions(self):
        if self.request.method == 'GET':
            return [AllowAny()]
        return [IsAuthenticated()]

    def get(self, request, pk):
        try:
            post = CommunityPost.objects.get(id=pk)
            return success_response(data=CommunityPostSerializer(post, context={'request': request}).data)
        except CommunityPost.DoesNotExist:
            return error_response(message="Post not found", status_code=404)

    def put(self, request, pk):
        try:
            post = CommunityPost.objects.get(id=pk, user=request.user)
            serializer = CommunityPostSerializer(post, data=request.data, partial=True, context={'request': request})
            if serializer.is_valid():
                serializer.save()
                return success_response(data=serializer.data, message="Post updated")
            return error_response(message="Update failed", errors=serializer.errors)
        except CommunityPost.DoesNotExist:
            return error_response(message="Post not found or unauthorized", status_code=404)

    def delete(self, request, pk):
        try:
            post = CommunityPost.objects.get(id=pk, user=request.user)
            post.delete()
            return success_response(message="Post deleted successfully")
        except CommunityPost.DoesNotExist:
            return error_response(message="Post not found or unauthorized", status_code=404)


class CommentListCreateView(APIView):
    def get_permissions(self):
        if self.request.method == 'GET':
            return [AllowAny()]
        return [IsAuthenticated()]

    def get(self, request, pk):
        try:
            post = CommunityPost.objects.get(id=pk)
            return success_response(data=CommunityCommentSerializer(post.comments.all(), many=True).data)
        except CommunityPost.DoesNotExist:
            return error_response(message="Post not found", status_code=404)

    def post(self, request, pk):
        try:
            post = CommunityPost.objects.get(id=pk)
            content = request.data.get('content', '').strip()
            if not content:
                return error_response(message="Comment content is required")

            comment = CommunityComment.objects.create(
                user=request.user,
                post=post,
                content=content
            )
            post.comments_count = post.comments.count()
            post.save()

            return success_response(data=CommunityCommentSerializer(comment).data, status_code=201, message="Comment posted")
        except CommunityPost.DoesNotExist:
            return error_response(message="Post not found", status_code=404)


class LikePostView(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request, pk):
        try:
            post = CommunityPost.objects.get(id=pk)
            like = CommunityLike.objects.filter(user=request.user, post=post).first()
            if like:
                like.delete()
                liked = False
            else:
                CommunityLike.objects.create(user=request.user, post=post)
                liked = True

            post.likes_count = post.likes.count()
            post.save()

            return success_response(data={"is_liked": liked, "likes_count": post.likes_count})
        except CommunityPost.DoesNotExist:
            return error_response(message="Post not found", status_code=404)


class ReportPostView(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request, pk):
        try:
            post = CommunityPost.objects.get(id=pk)
            reason = request.data.get('reason', 'Community guidelines violation')
            CommunityReport.objects.create(user=request.user, post=post, reason=reason)
            return success_response(message="Report received and submitted to moderators")
        except CommunityPost.DoesNotExist:
            return error_response(message="Post not found", status_code=404)
