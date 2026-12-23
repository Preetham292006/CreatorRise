from rest_framework import serializers
from .models import Equipment, SavedEquipment

class EquipmentSerializer(serializers.ModelSerializer):
    class Meta:
        model = Equipment
        fields = '__all__'


class SavedEquipmentSerializer(serializers.ModelSerializer):
    equipment = EquipmentSerializer(read_only=True)

    class Meta:
        model = SavedEquipment
        fields = ('id', 'equipment', 'saved_at')
