#!/usr/bin/env bash
set -e

echo "=============================================================================="
echo "CreatorRise Backend Automated Setup and Server Launcher"
echo "=============================================================================="

if [ ! -d "venv" ]; then
    echo "[1/4] Creating Python virtual environment..."
    python3 -m venv venv
else
    echo "[1/4] Virtual environment exists."
fi

source venv/bin/activate

echo "[2/4] Installing backend dependencies..."
pip install -r requirements.txt

echo "[3/4] Running database migrations..."
python manage.py migrate

echo "[4/4] Seeding initial demonstration data..."
python seed_data.py

echo ""
echo "=============================================================================="
echo "CreatorRise Backend is Ready!"
echo "Starting Django development server at http://0.0.0.0:8000/"
echo "For Android Emulator access: http://10.0.2.2:8000/"
echo "For physical device access:  http://YOUR_LOCAL_IP:8000/"
echo "=============================================================================="
python manage.py runserver 0.0.0.0:8000
