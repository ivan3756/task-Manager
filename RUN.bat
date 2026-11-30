@echo off
setlocal
cd /d "%~dp0"
call BUILD.bat
if errorlevel 1 exit /b 1
echo Creating a safety backup...
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0BACKUP.ps1"
echo Starting Task Manager...
java --module-path "lib\javafx" --add-modules javafx.controls,javafx.fxml -cp "out;lib\*" ru.taskmanager.Main
if errorlevel 1 (
  echo.
  echo Application stopped with an error. Send this message to ChatGPT.
  pause
)
