@echo off
setlocal EnableExtensions
cd /d "%~dp0"
title SmartBooking - Compilar APK

echo ============================================================
echo   SmartBooking - Compilar la app Android
echo ============================================================
echo.
echo Esto genera el APK de la app. Tarda 1 o 2 minutos.
echo.

if exist "%JAVA_HOME%\bin\java.exe" goto java_ok
echo Aviso: JAVA_HOME no esta definido. Se intentara con el JDK del PATH.
echo.

:java_ok
call gradlew.bat assembleDebug --console=plain
if errorlevel 1 goto error

echo.
echo COMPILADO OK.
echo APK generado en:
echo   app\build\outputs\apk\debug\app-debug.apk
echo.
pause
exit /b 0

:error
echo.
echo ERROR: la compilacion fallo. Lee los mensajes de arriba.
echo.
pause
exit /b 1
