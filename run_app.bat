@echo off
cd /d "%~dp0"
echo Building APK...
call gradlew.bat assembleDebug
echo.
echo Build complete!
echo APK location: app\build\outputs\apk\debug\app-debug.apk
pause
