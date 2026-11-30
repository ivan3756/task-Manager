@echo off
setlocal
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0BACKUP.ps1"
if errorlevel 1 (
  echo Backup failed. Check that the database folder is accessible.
  pause
  exit /b 1
)
echo.
echo Backup finished.
pause
