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
REM     Ojo: tiene que ser el servidor NUEVO. Si en el puerto 8000 quedo
REM     uno viejo, la app nueva falla al iniciar sesion con 404.
REM ------------------------------------------------------------------
call :servidor_actual
if not errorlevel 1 goto servidor_listo
call :servidor_viejo
if not errorlevel 1 goto aviso_servidor_viejo
if not defined BACKEND goto aviso_sin_carpeta

echo   Encendiendo el servidor...
echo.
start "SmartBooking - Servidor" /min /d "%BACKEND%" "%BACKEND%\iniciar_servidor.bat"

set /a ESPERA=0
:esperando_servidor
ping -n 4 127.0.0.1 >nul
set /a ESPERA+=1
call :servidor_actual
if not errorlevel 1 goto servidor_listo
call :servidor_viejo
if not errorlevel 1 goto aviso_servidor_viejo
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
REM  El servidor NUEVO esta respondiendo?  0 = si  1 = no
REM  /api/health/ existe solo en el backend nuevo: es la forma segura de
REM  saber que no quedo encendido un servidor viejo.
REM ------------------------------------------------------------------
:servidor_actual
powershell -NoProfile -Command "$ProgressPreference='SilentlyContinue'; try{ $r=Invoke-WebRequest -Uri 'http://127.0.0.1:8000/api/health/' -TimeoutSec 5 -UseBasicParsing; if($r.StatusCode -eq 200){exit 0}else{exit 1} }catch{ exit 1 }" >nul 2>&1
exit /b %errorlevel%

REM ------------------------------------------------------------------
REM  Responde un servidor VIEJO?  0 = si  1 = no
REM  /api/servicios/ existe en las dos versiones del backend, asi que si
REM  responde y /api/health/ no, el que esta encendido es el viejo.
REM ------------------------------------------------------------------
:servidor_viejo
powershell -NoProfile -Command "$ProgressPreference='SilentlyContinue'; try{ $r=Invoke-WebRequest -Uri 'http://127.0.0.1:8000/api/servicios/' -TimeoutSec 5 -UseBasicParsing; if($r.StatusCode -eq 200){exit 0}else{exit 1} }catch{ exit 1 }" >nul 2>&1
exit /b %errorlevel%

REM ------------------------------------------------------------------
REM  Aviso: en el puerto 8000 hay un backend viejo
REM ------------------------------------------------------------------
:aviso_servidor_viejo
echo.
echo ============================================================
echo   ATENCION: HAY UN SERVIDOR VIEJO ENCENDIDO
echo ============================================================
echo.
echo   En el puerto 8000 quedo encendido el backend ANTERIOR
echo   (el que no tiene /api/health/).
echo.
echo   Con ese servidor la app nueva NO puede iniciar sesion:
echo   muestra "404 Not Found" al entrar con admin / admin12345.
echo.
echo   Que hacer:
echo     1. Busca la otra ventana negra del servidor y cerrala
echo        (o apreta Ctrl+C en esa ventana).
echo     2. Volve a hacer doble clic en este archivo.
echo.
echo   No se abre la app para no mostrar ese error.
echo.
pause
exit /b 1
