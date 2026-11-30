@echo off
setlocal
cd /d "%~dp0"
where javac >nul 2>nul
if errorlevel 1 (
  echo ERROR: JDK is not installed or javac is not in PATH.
  pause
  exit /b 1
)
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0BUILD.ps1"
if errorlevel 1 (
  echo.
  echo BUILD FAILED. Copy the error text and send it to ChatGPT.
  pause
  exit /b 1
)
echo.
echo BUILD SUCCESSFUL.
exit /b 0
