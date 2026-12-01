@echo off
setlocal
cd /d "%~dp0"
node "%~dp0tools\Generate-SoundReview.cjs"
if errorlevel 1 (
  pause
  exit /b 1
)
start "" "%~dp0local\sound-review\index.html"
