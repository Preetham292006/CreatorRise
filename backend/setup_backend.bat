@echo off
echo ==============================================================================
echo CreatorRise Backend Automated Setup and Server Launcher
echo ==============================================================================

if not exist venv (
    echo [1/4] Creating Python virtual environment...
    python -m venv venv
) else (
    echo [1/4] Virtual environment exists.
)

echo [2/4] Installing backend dependencies...
venv\Scripts\pip install -r requirements.txt

echo [3/4] Running database migrations...
venv\Scripts\python manage.py migrate

echo [4/4] Seeding initial demonstration data...
venv\Scripts\python seed_data.py

echo.
echo ==============================================================================
echo CreatorRise Backend is Ready!
echo Starting Django development server at http://0.0.0.0:8000/
echo For Android Emulator access: http://10.0.2.2:8000/
echo For physical device access:  http://YOUR_LOCAL_IP:8000/
echo ==============================================================================
venv\Scripts\python manage.py runserver 0.0.0.0:8000
