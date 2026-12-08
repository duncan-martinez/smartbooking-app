@echo off
setlocal EnableExtensions
cd /d "%~dp0"
title SmartBooking - App Android
color 0B

REM ============================================================
REM  SmartBooking - Abre la app en el celular o en el emulador
REM  Uso: doble clic en este archivo.
REM
REM  Hace todo solo:
REM    1. Busca el Android SDK en la PC
REM    2. Detecta si hay un CELULAR conectado por USB
REM       - si hay celular  -> lo usa (configura el cable con adb reverse)
REM       - si no hay       -> enciende el emulador
REM    3. Compila la app solo la primera vez (o si cambio el codigo)
REM    4. Instala, abre la app y evita que se apague la pantalla
REM ============================================================

echo ============================================================
echo   SmartBooking - Aplicacion Android
echo ============================================================
echo.

REM ------------------------------------------------------------------
REM  1) Buscar el Android SDK
REM ------------------------------------------------------------------
set "SDK="
if defined ANDROID_SDK_ROOT if exist "%ANDROID_SDK_ROOT%\platform-tools\adb.exe" set "SDK=%ANDROID_SDK_ROOT%"
if not defined SDK if defined ANDROID_HOME if exist "%ANDROID_HOME%\platform-tools\adb.exe" set "SDK=%ANDROID_HOME%"
if not defined SDK if exist "%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" set "SDK=%LOCALAPPDATA%\Android\Sdk"
if not defined SDK if exist "%USERPROFILE%\AppData\Local\Android\Sdk\platform-tools\adb.exe" set "SDK=%USERPROFILE%\AppData\Local\Android\Sdk"
if not defined SDK call :leer_local_properties
if not defined SDK goto error_sin_sdk

set "ADB=%SDK%\platform-tools\adb.exe"
set "EMULADOR=%SDK%\emulator\emulator.exe"

REM ------------------------------------------------------------------
REM  Modo interno: latido para mantener despierta la pantalla.
REM  El script se vuelve a llamar a si mismo con --vigilar <serie>.
REM  Se revisa aca, despues de tener la ruta de adb.
REM ------------------------------------------------------------------
if /I "%~1"=="--vigilar" goto vigilante

echo SDK de Android encontrado en:
echo   %SDK%
echo.

REM ------------------------------------------------------------------
REM  2) Generar local.properties (Gradle lo necesita para compilar).
REM     No esta en GitHub porque depende de cada PC.
REM ------------------------------------------------------------------
call :crear_local_properties

echo [1/5] Revisando que dispositivos hay conectados...
"%ADB%" start-server >nul 2>&1

set "SERIAL_CELULAR="
set "SERIAL_EMULADOR="
set "HAY_NO_AUTORIZADO="

for /f "skip=1 tokens=1,2" %%A in ('"%ADB%" devices 2^>nul') do call :ver_dispositivo "%%A" "%%B"

if defined SERIAL_CELULAR goto modo_celular
if defined SERIAL_EMULADOR goto modo_emulador
if defined HAY_NO_AUTORIZADO goto error_no_autorizado
goto arrancar_emulador

REM ------------------------------------------------------------------
REM  Subrutinas de apoyo
REM ------------------------------------------------------------------
:ver_dispositivo
REM %1 = serie del dispositivo, %2 = estado (device / unauthorized / offline)
if /I "%~2"=="unauthorized" set "HAY_NO_AUTORIZADO=1"
if /I not "%~2"=="device" exit /b 0
echo %~1 | findstr /I /C:"emulator-" >nul
if not errorlevel 1 goto vd_es_emulador
set "SERIAL_CELULAR=%~1"
exit /b 0
:vd_es_emulador
set "SERIAL_EMULADOR=%~1"
exit /b 0

:leer_local_properties
if not exist "local.properties" exit /b 0
for /f "usebackq tokens=1,* delims==" %%A in ("local.properties") do if /I "%%A"=="sdk.dir" set "SDK=%%B"
if not defined SDK exit /b 0
set "SDK=%SDK:\:=:%"
set "SDK=%SDK:\\=\%"
if not exist "%SDK%\platform-tools\adb.exe" set "SDK="
exit /b 0

:crear_local_properties
set "SDKTMP=%SDK:\=\\%"
set "SDKTMP=%SDKTMP::=\:%"
> "local.properties" echo sdk.dir=%SDKTMP%
echo Archivo local.properties preparado.
exit /b 0


REM ==================================================================
REM  MODO CELULAR  (hay un telefono conectado por cable USB)
REM ==================================================================
:modo_celular
set "MODO=CELULAR"
set "SERIE=-s %SERIAL_CELULAR%"
echo.
echo   CELULAR DETECTADO por USB: %SERIAL_CELULAR%
echo   Se va a usar el celular (no hace falta el emulador).
echo.
call :revisar_backend

echo [2/5] Conectando el celular con la PC por el cable...
"%ADB%" -s %SERIAL_CELULAR% reverse --remove-all >nul 2>&1
"%ADB%" -s %SERIAL_CELULAR% reverse tcp:8000 tcp:8000 >nul 2>&1
"%ADB%" -s %SERIAL_CELULAR% reverse --list 2>nul | findstr /C:"tcp:8000" >nul
if errorlevel 1 goto error_reverse
echo   Listo: el celular ya ve el backend en 127.0.0.1:8000
echo.
goto buscar_apk

REM ==================================================================
REM  MODO EMULADOR  (ya hay un emulador encendido)
REM ==================================================================
:modo_emulador
set "MODO=EMULADOR"
set "SERIE=-s %SERIAL_EMULADOR%"
echo.
echo   EMULADOR DETECTADO y ya encendido: %SERIAL_EMULADOR%
echo   (si queres usar tu celular, conectalo por USB y volve a ejecutar este archivo)
echo.
if defined HAY_NO_AUTORIZADO call :aviso_celular_sin_autorizar
call :revisar_backend
call :traer_emulador
call :revisar_red_emulador
echo [2/5] El emulador ya estaba encendido.
echo.
goto buscar_apk

REM ==================================================================
REM  No hay nada encendido: arrancar el emulador
REM ==================================================================
:arrancar_emulador
set "MODO=EMULADOR"
echo   No hay ningun celular conectado por USB.
echo   Se va a encender el emulador de Android.
echo.
call :revisar_backend

if not exist "%EMULADOR%" goto error_sin_emulador

set "AVD="
if defined SMARTBOOKING_AVD set "AVD=%SMARTBOOKING_AVD%"
if not defined AVD for /f "delims=" %%A in ('"%EMULADOR%" -list-avds 2^>nul') do if not defined AVD set "AVD=%%A"
if not defined AVD goto error_sin_avd

echo [2/5] Encendiendo el emulador "%AVD%" (puede tardar 1 o 2 minutos)...
start "Emulador Android" "%EMULADOR%" -avd %AVD% -gpu auto >nul 2>&1

set "SERIAL_EMULADOR="
set /a ESPERA=0
:esperando_emulador
ping -n 6 127.0.0.1 >nul
set /a ESPERA+=1
for /f "tokens=1,2" %%A in ('"%ADB%" devices 2^>nul') do call :buscar_emulador "%%A" "%%B"
if not defined SERIAL_EMULADOR goto revisar_tiempo_emulador
"%ADB%" -s %SERIAL_EMULADOR% shell getprop sys.boot_completed 2>nul | findstr /C:"1" >nul
if not errorlevel 1 goto emulador_listo
:revisar_tiempo_emulador
if %ESPERA% GEQ 40 goto error_emulador_lento
goto esperando_emulador

:emulador_listo
set "SERIE=-s %SERIAL_EMULADOR%"
echo   Emulador encendido y listo (%SERIAL_EMULADOR%).
echo.
call :traer_emulador
call :revisar_red_emulador
goto buscar_apk

:revisar_red_emulador
REM El emulador puede arrancar sin red: la app mostraria "datos de ejemplo".
"%ADB%" -s %SERIAL_EMULADOR% shell ping -c 1 -W 2 10.0.2.2 2>nul | findstr /C:"1 received" >nul
if not errorlevel 1 exit /b 0
echo.
echo   OJO: el emulador arranco SIN RED (la app mostraria datos de ejemplo).
echo   Reiniciando Android dentro del emulador para recuperar la red...
"%ADB%" -s %SERIAL_EMULADOR% reboot >nul 2>&1
set /a ESPERA_RED=0
:esperando_red
ping -n 8 127.0.0.1 >nul
set /a ESPERA_RED+=1
"%ADB%" -s %SERIAL_EMULADOR% shell getprop sys.boot_completed 2>nul | findstr /C:"1" >nul
if errorlevel 1 goto revisar_tiempo_red
"%ADB%" -s %SERIAL_EMULADOR% shell ping -c 1 -W 2 10.0.2.2 2>nul | findstr /C:"1 received" >nul
if not errorlevel 1 goto red_recuperada
:revisar_tiempo_red
if %ESPERA_RED% GEQ 20 goto red_sin_recuperar
goto esperando_red
:red_recuperada
echo   Red del emulador recuperada.
echo.
exit /b 0
:red_sin_recuperar
echo.
echo   ATENCION: el emulador sigue sin red.
echo   La app va a mostrar "datos de ejemplo" en vez de la base de datos.
echo   Solucion: cerrar el emulador con la X y volver a ejecutar este archivo.
echo.
exit /b 0

:buscar_emulador
if defined SERIAL_EMULADOR exit /b 0
if /I not "%~2"=="device" exit /b 0
echo %~1 | findstr /I /C:"emulator-" >nul
if errorlevel 1 exit /b 0
set "SERIAL_EMULADOR=%~1"
exit /b 0

REM ==================================================================
REM  Revisar que el backend este respondiendo
REM ==================================================================
:revisar_backend
powershell -NoProfile -Command "$ProgressPreference='SilentlyContinue'; try{ $r=Invoke-WebRequest -Uri 'http://127.0.0.1:8000/api/servicios/' -TimeoutSec 6 -UseBasicParsing; if($r.StatusCode -eq 200){exit 0}else{exit 1} }catch{ exit 1 }" >nul 2>&1
if not errorlevel 1 goto backend_ok
echo.
echo   ATENCION: el backend no responde en http://127.0.0.1:8000
echo   Abri primero iniciar_servidor.bat (carpeta smartbooking-backend).
echo   La app va a abrir igual, pero va a mostrar error de conexion
echo   hasta que el servidor este encendido.
echo.
exit /b 0
:backend_ok
echo   Backend OK: http://127.0.0.1:8000 responde.
exit /b 0

:traer_emulador
if exist "mostrar_emulador.ps1" powershell -NoProfile -ExecutionPolicy Bypass -File "mostrar_emulador.ps1" >nul 2>&1
exit /b 0

:aviso_celular_sin_autorizar
echo   OJO: hay un celular conectado por USB pero NO autorizo a esta PC.
echo   Por eso se va a usar el emulador.
echo   Para usar el celular: desbloquealo, acepta el cartel
echo   "Permitir depuracion USB" y volve a ejecutar este archivo.
echo.
exit /b 0

REM ==================================================================
REM  La app ya esta compilada?  (si falta, se compila)
REM ==================================================================
:buscar_apk
set "APK=app\build\outputs\apk\debug\app-debug.apk"
set "APK_EXTERNO=apk\app-debug.apk"
if exist "%APK%" echo [3/5] La app ya estaba compilada.
if exist "%APK%" goto instalar
if exist "%APK_EXTERNO%" goto usar_apk_externo
goto compilar

:usar_apk_externo
echo [3/5] Usando el APK ya compilado que esta en la carpeta "apk".
echo.
set "APK=%APK_EXTERNO%"
goto instalar

:compilar
echo [3/5] Compilando la app...
echo   Solo tarda la primera vez. Puede pasar varios minutos sin mostrar nada.
echo.
if not exist "gradlew.bat" goto error_sin_gradle

REM Gradle necesita Java 17. Si esta instalado Android Studio, se usa su Java.
if exist "%ProgramFiles%\Android\Android Studio\jbr\bin\java.exe" set "JAVA_HOME=%ProgramFiles%\Android\Android Studio\jbr"
if not defined JAVA_HOME if exist "%LOCALAPPDATA%\Programs\Android Studio\jbr\bin\java.exe" set "JAVA_HOME=%LOCALAPPDATA%\Programs\Android Studio\jbr"
if defined JAVA_HOME echo   Usando Java de: %JAVA_HOME%

call gradlew.bat assembleDebug
if errorlevel 1 goto error_compilar
if not exist "%APK%" goto error_compilar
echo.
echo   App compilada correctamente.
echo.

REM ==================================================================
REM  Instalar y abrir
REM ==================================================================
:instalar
echo [4/5] Instalando la app en el dispositivo...
echo   Si el telefono muestra un cartel pidiendo permiso, aceptalo.
"%ADB%" %SERIE% install -r "%APK%"
if errorlevel 1 goto error_instalar
echo.
echo [5/5] Abriendo SmartBooking...
goto abrir_app

REM Abre la app y confirma que quedo adelante.
REM En un emulador recien encendido el sistema puede volver al inicio
REM durante unos segundos, por eso se reintenta hasta 3 veces.
:abrir_app
set /a INTENTOS_APP=0
:abrir_app_loop
set /a INTENTOS_APP+=1
"%ADB%" %SERIE% shell am start -n com.smartbooking.app/.MainActivity >nul 2>&1
ping -n 7 127.0.0.1 >nul
"%ADB%" %SERIE% shell dumpsys window 2>nul | findstr /C:"mCurrentFocus" | findstr /C:"com.smartbooking.app" >nul
if not errorlevel 1 goto app_visible
if %INTENTOS_APP% GEQ 3 goto error_abrir
echo   La app todavia no quedo adelante, reintentando...
goto abrir_app_loop

:app_visible
REM Que no se apague la pantalla (emulador)
if /I "%MODO%"=="CELULAR" goto fin_ok

REM Emulador: que no se apague la pantalla y que quede adelante
"%ADB%" %SERIE% shell svc power stayon true >nul 2>&1
"%ADB%" %SERIE% shell dumpsys battery set ac 1 >nul 2>&1
"%ADB%" %SERIE% shell dumpsys battery set status 2 >nul 2>&1
call :traer_emulador
start "SmartBooking pantalla despierta" /min "%~f0" --vigilar %SERIAL_EMULADOR%
goto fin_ok

REM ==================================================================
REM  Latido: cada 10 segundos despierta la pantalla del emulador
REM ==================================================================
:vigilante
set "SERIAL_V=%~2"
if not defined SERIAL_V exit /b 0
set "SERIEV=-s %SERIAL_V%"
for /l %%N in (1,1,720) do (
    "%ADB%" %SERIEV% shell input keyevent KEYCODE_WAKEUP >nul 2>&1
    "%ADB%" %SERIEV% shell wm dismiss-keyguard >nul 2>&1
    ping -n 11 127.0.0.1 >nul
)
exit /b 0

REM ==================================================================
REM  Final correcto
REM ==================================================================
:fin_ok
echo.
echo ============================================================
echo   LISTO. La app SmartBooking ya esta abierta.
echo ============================================================
echo.
if /I "%MODO%"=="CELULAR" echo   IMPORTANTE: no desconectes el cable USB mientras mostras la app.
if /I "%MODO%"=="CELULAR" echo   Si se desconecta, volve a ejecutar este archivo.
if /I "%MODO%"=="EMULADOR" echo   IMPORTANTE: deja el emulador abierto, no lo cierres.
echo.
echo   Esta ventana la podes cerrar cuando quieras.
echo   El backend (iniciar_servidor.bat) tiene que quedar abierto aparte.
echo.
pause
exit /b 0

REM ==================================================================
REM  Errores (mensaje en pantalla y espera de un Enter)
REM ==================================================================
:error_sin_sdk
echo.
echo ERROR: no se encontro el Android SDK en esta PC.
echo.
echo Que hacer:
echo   1. Instala Android Studio desde https://developer.android.com/studio
echo   2. Abrilo una vez y deja que termine de descargar el SDK.
echo   3. Volve a ejecutar este archivo.
echo.
pause
exit /b 1

:error_no_autorizado
echo.
echo ERROR: el celular esta conectado pero todavia no autorizo a esta PC.
echo.
echo Que hacer:
echo   1. Mira la pantalla del celular: tiene que aparecer un cartel
echo      que dice "Permitir depuracion USB?".
echo   2. Toca "Permitir" o "Permitir siempre desde esta computadora".
echo   3. Si el cartel no aparece: desconecta y volve a conectar el cable.
echo   4. Volve a ejecutar este archivo.
echo.
pause
exit /b 1

:error_reverse
echo.
echo ERROR: no se pudo configurar el cable USB (adb reverse).
echo.
echo Que hacer:
echo   1. Desconecta y volve a conectar el cable USB.
echo   2. En el celular elegi "Transferir archivos" (no "Solo carga").
echo   3. Verifica que aceptaste el cartel "Permitir depuracion USB".
echo   4. Volve a ejecutar este archivo.
echo.
pause
exit /b 1

:error_sin_emulador
echo.
echo ERROR: no se encontro el emulador de Android.
echo.
echo Que hacer:
echo   Instala Android Studio y crea un dispositivo virtual (AVD)
echo   desde el "Device Manager". O conecta un celular por USB.
echo.
pause
exit /b 1

:error_sin_avd
echo.
echo ERROR: no hay ningun dispositivo virtual (AVD) creado.
echo.
echo Que hacer:
echo   1. Abri Android Studio.
echo   2. Anda a "Device Manager" y crea un telefono virtual (Create Device).
echo   3. Volve a ejecutar este archivo.
echo.
echo   Alternativa: conecta un celular Android por USB y volve a ejecutar.
echo.
pause
exit /b 1

:error_emulador_lento
echo.
echo ERROR: el emulador no termino de encender.
echo.
echo Que hacer:
echo   1. Fijate si se abrio la ventana del emulador y si muestra algun error.
echo   2. Si la PC esta muy cargada, cerra otros programas.
echo   3. Espera un minuto y volve a ejecutar este archivo.
echo.
pause
exit /b 1

:error_sin_gradle
echo.
echo ERROR: falta el archivo gradlew.bat en esta carpeta.
echo   Estas ejecutando este archivo en la carpeta correcta?
echo   Tiene que estar en la raiz del proyecto smartbooking-app.
echo.
pause
exit /b 1

:error_compilar
echo.
echo ERROR: no se pudo compilar la app.
echo.
echo Que hacer:
echo   1. Revisa los mensajes de error que aparecen arriba.
echo   2. Si habla de JAVA_HOME o de la version de Java: instala
echo      Android Studio, que ya trae el Java necesario.
echo   3. Si habla de conexion: revisa internet (la primera vez
echo      Gradle descarga archivos).
echo   4. Si no podes compilar en esta PC, pedile al profesor el archivo
echo      app-debug.apk y ponelo en la carpeta "apk" de este proyecto.
echo.
pause
exit /b 1

:error_instalar
echo.
echo ERROR: la app no se pudo instalar en el dispositivo.
echo.
echo En un celular XIAOMI / Redmi / POCO:
echo   1. Ajustes - Ajustes adicionales - Opciones de desarrollador
echo   2. Activa "Depuracion USB (Ajustes de seguridad)"
echo   3. Activa "Instalar via USB" si aparece
echo   4. Mira la pantalla del celular: puede pedirte confirmar la instalacion
echo.
echo En un SAMSUNG:
echo   1. Ajustes - Opciones de desarrollador - "Depuracion USB" activada
echo   2. Mira la pantalla: puede pedirte confirmar la instalacion
echo.
echo En cualquier caso: desconecta y volve a conectar el cable,
echo acepta el cartel "Permitir depuracion USB" y reintenta.
echo.
pause
exit /b 1

:error_abrir
echo.
echo ERROR: la app se instalo pero no se pudo abrir sola.
echo   Abrila a mano: busca el icono "SmartBooking" en el menu
echo   de aplicaciones del celular o del emulador.
echo.
pause
exit /b 1
