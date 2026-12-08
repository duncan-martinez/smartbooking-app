@echo off
setlocal EnableExtensions
cd /d "%~dp0"
title SmartBooking
color 0B

REM ============================================================
REM  SmartBooking - UN SOLO DOBLE CLIC
REM
REM  Hace todo solo:
REM    1. Busca la carpeta del servidor (backend) al lado
REM    2. Si el servidor no esta encendido, lo enciende
REM    3. Abre la app en el telefono o en el emulador
REM
REM  La primera vez tarda unos minutos. Despues es rapido.
REM ============================================================

echo ============================================================
echo   SmartBooking
echo ============================================================
echo.
echo   Espera, no cierres esta ventana. Se abre todo solo.
echo.

REM ------------------------------------------------------------------
REM  1) Buscar la carpeta del servidor
REM     Se aceptan las dos formas de carpeta mas comunes.
REM ------------------------------------------------------------------
set "BACKEND="
if exist "..\smartbooking-backend\smartbooking-backend\manage.py" set "BACKEND=..\smartbooking-backend\smartbooking-backend"
if not defined BACKEND if exist "..\smartbooking-backend\manage.py" set "BACKEND=..\smartbooking-backend"
if not defined BACKEND if exist "..\smartbooking-backend\iniciar_servidor.bat" set "BACKEND=..\smartbooking-backend"

REM ------------------------------------------------------------------
REM  2) Si el servidor ya responde, no hace falta encenderlo
REM ------------------------------------------------------------------
call :servidor_responde
if not errorlevel 1 goto servidor_listo
if not defined BACKEND goto aviso_sin_carpeta

echo   Encendiendo el servidor...
echo.
start "SmartBooking - Servidor" /min /d "%BACKEND%" "%BACKEND%\iniciar_servidor.bat"

set /a ESPERA=0
:esperando_servidor
ping -n 4 127.0.0.1 >nul
set /a ESPERA+=1
call :servidor_responde
if not errorlevel 1 goto servidor_listo
if %ESPERA% GEQ 45 goto aviso_servidor_lento
goto esperando_servidor

:servidor_listo
echo   Servidor encendido.
echo.
goto abrir_app

:aviso_sin_carpeta
echo   ATENCION: no se encontro la carpeta del servidor.
echo.
echo   La app se abre igual, pero para que muestre los datos
echo   las dos carpetas tienen que estar juntas:
echo.
echo      SmartBooking
echo        smartbooking-app        (esta carpeta)
echo        smartbooking-backend    (la otra)
echo.
echo   La app se abre ahora igual.
echo.
goto abrir_app

:aviso_servidor_lento
echo.
echo   El servidor esta tardando mas de lo normal.
echo.
echo   La app se abre igual. Si muestra un error de conexion:
echo     1. Mira la otra ventana que se abrio (la del servidor).
echo     2. Si dice algo de Python, avisale al profesor.
echo.

:abrir_app
echo   Abriendo la app...
echo.
call "%~dp0iniciar_app.bat"

echo.
echo ============================================================
echo   Listo.
echo ============================================================
echo.
echo   Esta ventana la podes cerrar.
echo   Pero NO cierres la ventana del servidor.
echo.
pause
exit /b 0

REM ------------------------------------------------------------------
REM  Responde el servidor?  0 = si  1 = no
REM ------------------------------------------------------------------
:servidor_responde
powershell -NoProfile -Command "$ProgressPreference='SilentlyContinue'; try{ $r=Invoke-WebRequest -Uri 'http://127.0.0.1:8000/api/servicios/' -TimeoutSec 5 -UseBasicParsing; if($r.StatusCode -eq 200){exit 0}else{exit 1} }catch{ exit 1 }" >nul 2>&1
exit /b %errorlevel%
