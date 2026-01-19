@echo off
echo Starting Face Embedding Service...
cd /d "%~dp0"
if exist venv rmdir /s /q venv
python -m venv venv
call venv\Scripts\activate
pip install --upgrade pip
pip install -r requirements.txt
python app.py