@echo off
set ROOT=%~dp0\..
if not exist "%ROOT%\StockTracker.jar" (
  echo Build StockTracker.jar first (run scripts\build.bat or use javac)
  pause
  exit /b 1
)
set INPUT_DIR=%ROOT%\input
set OUTPUT_DIR=%ROOT%\output
if not "%1"=="" set INPUT_DIR=%1
if not "%2"=="" set OUTPUT_DIR=%2
java -jar "%ROOT%\StockTracker.jar" "%INPUT_DIR%" "%OUTPUT_DIR%"
pause
