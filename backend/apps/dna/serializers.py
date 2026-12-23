from rest_framework import serializers
from .models import Domain, CreatorDNA

class DomainSerializer(serializers.ModelSerializer):
    class Meta:
        model = Domain
        fields = '__all__'


class CreatorDNASerializer(serializers.ModelSerializer):
    class Meta:
        model = CreatorDNA
        exclude = ('user',)
        read_only_fields = ('id', 'is_synced', 'updated_at')
