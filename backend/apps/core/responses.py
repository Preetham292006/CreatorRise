from rest_framework.response import Response
from rest_framework import status
from django.utils import timezone

def success_response(data=None, message="Operation successful", status_code=status.HTTP_200_OK, meta=None):
    payload = {
        "status": "success",
        "message": message,
        "data": data,
        "meta": meta or {"timestamp": timezone.now().isoformat(), "version": "v1"}
    }
    return Response(payload, status=status_code)

def error_response(message="An error occurred", code="ERROR", errors=None, status_code=status.HTTP_400_BAD_REQUEST):
    payload = {
        "status": "error",
        "code": code,
        "message": message,
        "errors": errors or [],
        "meta": {"timestamp": timezone.now().isoformat()}
    }
    return Response(payload, status=status_code)
