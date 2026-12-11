@echo off
setlocal EnableExtensions
cd /d "%~dp0"
title SmartBooking - App Android
color 0B

REM ============================================================
REM  SmartBooking - Abre la app en el telefono o en el emulador
REM  Uso: doble clic en este archivo.
REM
REM  Hace todo solo:
REM    1. Busca el Android Studio (SDK) en la PC
REM    2. Detecta si hay un CELULAR conectado por USB
REM       - si hay celular  -> lo usa (configura el cable)
REM       - si no hay       -> enciende el emulador
REM       - si no hay ninguno creado -> lo crea solo
REM    3. Usa la app ya compilada (carpeta apk) o la compila
REM    4. Instala, abre la app y evita que se apague la pantalla
REM
REM  Deja un archivo ultimo_arranque.txt con todo lo que paso,
REM  para poder revisarlo si algo falla.
REM ============================================================

echo ============================================================
echo   SmartBooking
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
if not defined SDK if exist "C:\Android\Sdk\platform-tools\adb.exe" set "SDK=C:\Android\Sdk"
if not defined SDK if exist "%ProgramFiles%\Android\Sdk\platform-tools\adb.exe" set "SDK=%ProgramFiles%\Android\Sdk"
if not defined SDK call :leer_local_properties
if not defined SDK goto error_sin_sdk

set "ADB=%SDK%\platform-tools\adb.exe"
set "EMULADOR=%SDK%\emulator\emulator.exe"
set "ANDROID_SDK_ROOT=%SDK%"
set "ANDROID_HOME=%SDK%"

REM ------------------------------------------------------------------
REM  Modo interno: latido para mantener despierta la pantalla.
REM  El script se vuelve a llamar a si mismo con --vigilar <serie>.
REM  Se revisa aca, despues de tener la ruta de adb.
REM ------------------------------------------------------------------
if /I "%~1"=="--vigilar" goto vigilante

REM ------------------------------------------------------------------
REM  Registro de lo que va pasando (queda en ultimo_arranque.txt).
REM  Ojo: el modo vigilante vuelve a entrar a este archivo, por eso el
REM  registro se crea DESPUES de ese control y no se borra solo.
REM ------------------------------------------------------------------
> "ultimo_arranque.txt" echo SmartBooking - registro de este arranque
>> "ultimo_arranque.txt" echo Fecha: %DATE% %TIME%
>> "ultimo_arranque.txt" echo PC: %COMPUTERNAME%   Usuario de Windows: %USERNAME%
call :log "SDK encontrado: %SDK%"

echo Android Studio encontrado.
echo.
call :buscar_java

REM ------------------------------------------------------------------
REM  2) Generar local.properties (Gradle lo necesita para compilar).
REM     No esta en GitHub porque depende de cada PC.
REM ------------------------------------------------------------------
call :crear_local_properties

echo   Revisando que telefono hay conectado...
"%ADB%" start-server >nul 2>&1

set "SERIAL_CELULAR="
set "SERIAL_EMULADOR="
set "HAY_NO_AUTORIZADO="

for /f "skip=1 tokens=1,2" %%A in ('"%ADB%" devices 2^>nul') do call :ver_dispositivo "%%A" "%%B"

call :log "Dispositivos: celular=%SERIAL_CELULAR% emulador=%SERIAL_EMULADOR% sin_autorizar=%HAY_NO_AUTORIZADO%"
if defined SERIAL_CELULAR goto modo_celular
if defined SERIAL_EMULADOR goto modo_emulador
if defined HAY_NO_AUTORIZADO call :aviso_celular_sin_autorizar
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

REM ------------------------------------------------------------------
REM  Anotar una linea en ultimo_arranque.txt
REM ------------------------------------------------------------------
:log
>> "ultimo_arranque.txt" echo   %~1
exit /b 0

REM ------------------------------------------------------------------
REM  Buscar un Java utilizable. Android Studio trae el suyo (jbr).
REM ------------------------------------------------------------------
:buscar_java
if exist "%JAVA_HOME%\bin\java.exe" exit /b 0
if exist "%ProgramFiles%\Android\Android Studio\jbr\bin\java.exe" set "JAVA_HOME=%ProgramFiles%\Android\Android Studio\jbr"
if not defined JAVA_HOME if exist "%LOCALAPPDATA%\Programs\Android Studio\jbr\bin\java.exe" set "JAVA_HOME=%LOCALAPPDATA%\Programs\Android Studio\jbr"
if not defined JAVA_HOME if exist "%ProgramFiles%\Android\Android Studio1\jbr\bin\java.exe" set "JAVA_HOME=%ProgramFiles%\Android\Android Studio1\jbr"
if not defined JAVA_HOME if exist "%ProgramFiles%\Android\Android Studio Preview\jbr\bin\java.exe" set "JAVA_HOME=%ProgramFiles%\Android\Android Studio Preview\jbr"
if not defined JAVA_HOME exit /b 0
set "PATH=%JAVA_HOME%\bin;%PATH%"
call :log "Java: %JAVA_HOME%"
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

echo   Conectando el celular con la PC por el cable...
"%ADB%" -s %SERIAL_CELULAR% reverse --remove-all >nul 2>&1
"%ADB%" -s %SERIAL_CELULAR% reverse tcp:8000 tcp:8000 >nul 2>&1
"%ADB%" -s %SERIAL_CELULAR% reverse --list 2>nul | findstr /C:"tcp:8000" >nul
if errorlevel 1 goto error_reverse
echo   Listo, el celular ya esta conectado.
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
echo   El telefono de la pantalla ya estaba encendido.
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
if not defined AVD call :crear_avd
if not defined AVD goto error_sin_avd
call :log "AVD elegido: %AVD%"

echo   Encendiendo el telefono. Tarda 1 o 2 minutos, espera...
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
echo   Listo, el telefono ya esta encendido.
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
REM  No hay ningun telefono virtual creado: se crea uno solo.
REM  Usa la primera imagen de Android que ya tenga Android Studio.
REM ==================================================================
:crear_avd
set "AVDMANAGER="
if exist "%SDK%\cmdline-tools\latest\bin\avdmanager.bat" set "AVDMANAGER=%SDK%\cmdline-tools\latest\bin\avdmanager.bat"
if not defined AVDMANAGER if exist "%SDK%\cmdline-tools\bin\avdmanager.bat" set "AVDMANAGER=%SDK%\cmdline-tools\bin\avdmanager.bat"
if not defined AVDMANAGER if exist "%SDK%\tools\bin\avdmanager.bat" set "AVDMANAGER=%SDK%\tools\bin\avdmanager.bat"
if not defined AVDMANAGER call :log "No se encontro avdmanager en el SDK."
if not defined AVDMANAGER exit /b 0

echo.
echo   No habia ningun telefono virtual. Se crea uno solo ahora.
echo.

set "IMAGEN_AVD="
set "SMARTBOOKING_SDK=%SDK%"
for /f "delims=" %%I in ('powershell -NoProfile -Command "$b=Join-Path $env:SMARTBOOKING_SDK 'system-images'; $r=''; if(Test-Path $b){ $d=Get-ChildItem $b -Recurse -Directory -ErrorAction SilentlyContinue; $m=$null; foreach($x in $d){ if($x.Name -eq 'x86_64' -and -not $m){ $m=$x } }; if(-not $m){ foreach($x in $d){ if($x.Name -eq 'x86' -and -not $m){ $m=$x } } }; if($m){ $r=$m.FullName.Substring($b.Length+1) .Replace([char]92,';') } }; $r" 2^>nul') do if not defined IMAGEN_AVD set "IMAGEN_AVD=%%I"
if not defined IMAGEN_AVD call :log "No hay imagenes de Android instaladas (system-images)."
if not defined IMAGEN_AVD exit /b 0
call :log "Imagen de Android para el telefono virtual: %IMAGEN_AVD%"

echo no | call "%AVDMANAGER%" create avd -n SmartBooking -k "system-images;%IMAGEN_AVD%" -d pixel_5 --force >> "ultimo_arranque.txt" 2>&1

set "AVD="
for /f "delims=" %%A in ('"%EMULADOR%" -list-avds 2^>nul') do if not defined AVD set "AVD=%%A"
if not defined AVD call :log "No se pudo crear el telefono virtual."
if defined AVD call :log "Telefono virtual creado: %AVD%"
exit /b 0

REM ==================================================================
REM  Revisar que el backend este respondiendo
REM ==================================================================
:revisar_backend
call :backend_actual
if not errorlevel 1 goto backend_ok
call :backend_viejo
if not errorlevel 1 goto backend_viejo_encendido
echo.
echo   ATENCION: el backend no responde en http://127.0.0.1:8000
echo   Abri primero iniciar_servidor.bat (carpeta smartbooking-backend).
echo   La app va a abrir igual, pero va a mostrar error de conexion
echo   hasta que el servidor este encendido.
echo.
call :log "ATENCION: el backend no responde"
exit /b 0
:backend_viejo_encendido
echo.
echo   ATENCION: en el puerto 8000 hay un backend VIEJO encendido
echo   (el anterior, sin /api/health/).
echo.
echo   La app se abre igual, pero al iniciar sesion va a mostrar
echo   "404 Not Found" porque esa ruta no existe en el servidor viejo.
echo.
echo   Solucion: cerra esa ventana del servidor y volve a abrir
echo   INICIAR_TODO.bat (o iniciar_servidor.bat) para levantar el nuevo.
echo.
call :log "ATENCION: backend viejo encendido en el puerto 8000"
exit /b 0
:backend_ok
echo   Backend OK: http://127.0.0.1:8000 responde (version nueva).
call :log "Backend OK (/api/health/ responde)"
exit /b 0

REM El backend NUEVO responde?  0 = si  1 = no
:backend_actual
powershell -NoProfile -Command "$ProgressPreference='SilentlyContinue'; try{ $r=Invoke-WebRequest -Uri 'http://127.0.0.1:8000/api/health/' -TimeoutSec 6 -UseBasicParsing; if($r.StatusCode -eq 200){exit 0}else{exit 1} }catch{ exit 1 }" >nul 2>&1
exit /b %errorlevel%

REM Responde un backend VIEJO?  0 = si  1 = no
:backend_viejo
powershell -NoProfile -Command "$ProgressPreference='SilentlyContinue'; try{ $r=Invoke-WebRequest -Uri 'http://127.0.0.1:8000/api/servicios/' -TimeoutSec 6 -UseBasicParsing; if($r.StatusCode -eq 200){exit 0}else{exit 1} }catch{ exit 1 }" >nul 2>&1
exit /b %errorlevel%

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
REM  Que app se instala?  (la mas nueva entre la compilada y la que
REM  viene en la carpeta apk). Asi, despues de un "git pull", nunca
REM  se instala por error una app compilada vieja en esta PC.
REM ==================================================================
:buscar_apk
set "APK_BUILD=app\build\outputs\apk\debug\app-debug.apk"
set "APK_REPO=apk\app-debug.apk"
set "APK="
set "ELEGIDO="

if not exist "%APK_BUILD%" goto buscar_apk_repo
if not exist "%APK_REPO%" goto usar_apk_compilado

for /f "delims=" %%R in ('powershell -NoProfile -Command "if((Get-Item '%APK_BUILD%').LastWriteTime -ge (Get-Item '%APK_REPO%').LastWriteTime){'build'}else{'repo'}"') do set "ELEGIDO=%%R"
if /I "%ELEGIDO%"=="build" goto usar_apk_compilado
goto usar_apk_repo

:usar_apk_compilado
set "APK=%APK_BUILD%"
echo   La app ya estaba preparada en esta PC.
call :log "APK elegido: %APK%"
goto instalar

:buscar_apk_repo
if not exist "%APK_REPO%" goto compilar
:usar_apk_repo
set "APK=%APK_REPO%"
echo   Usando la app que viene con el proyecto.
call :log "APK elegido: %APK%"
goto instalar

:compilar
echo   Preparando la app (la primera vez tarda varios minutos)...
echo   Solo tarda la primera vez. Puede pasar varios minutos sin mostrar nada.
echo.
if not exist "gradlew.bat" goto error_sin_gradle

REM Gradle necesita Java 17. Si esta instalado Android Studio, se usa su Java.
call :buscar_java
if defined JAVA_HOME echo   Usando Java de Android Studio.

call gradlew.bat assembleDebug
if errorlevel 1 goto error_compilar

set "APK=%APK_BUILD%"
if not exist "%APK%" goto error_compilar
echo.
echo   App compilada correctamente.
call :log "APK compilado ahora: %APK%"
echo.

REM ==================================================================
REM  Instalar y abrir
REM ==================================================================
:instalar
echo   Instalando la app...
echo   Si aparece un cartel en el telefono, apreta Permitir.
"%ADB%" %SERIE% install -r "%APK%" >> "ultimo_arranque.txt" 2>&1
if not errorlevel 1 goto instalado

REM La app instalada puede ser de otra firma/version y Android la rechaza.
REM En ese caso se desinstala (se pierden solo los datos locales) y se
REM instala de cero.
echo.
echo   No se pudo actualizar la app instalada. Se instala de nuevo...
"%ADB%" %SERIE% uninstall com.smartbooking.app >> "ultimo_arranque.txt" 2>&1
"%ADB%" %SERIE% install "%APK%" >> "ultimo_arranque.txt" 2>&1
if errorlevel 1 goto error_instalar
:instalado
call :log "App instalada desde %APK%"
echo.
echo   Abriendo SmartBooking...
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
echo   LISTO. SmartBooking ya esta abierta.
echo ============================================================
echo.
if /I "%MODO%"=="CELULAR" echo   No desconectes el cable mientras mostras la app.
if /I "%MODO%"=="CELULAR" echo   Si se desconecta, volve a hacer doble clic aca.
if /I "%MODO%"=="EMULADOR" echo   No cierres la ventana del telefono.
echo.
echo   Esta ventana la podes cerrar.
echo.
call :log "FIN OK - modo %MODO%"
pause
exit /b 0

REM ==================================================================
REM  Errores (mensaje en pantalla y espera de un Enter)
REM ==================================================================
:error_sin_sdk
echo.
echo NO SE ENCONTRO ANDROID STUDIO EN ESTA PC.
echo.
echo Que hacer:
echo   1. Instala Android Studio desde https://developer.android.com/studio
echo   2. Abrilo una vez y espera a que termine de prepararse.
echo   3. Volve a hacer doble clic en este archivo.
echo.
echo   Si ya lo tenes instalado, avisale al profesor.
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
echo NO SE PUDO PREPARAR EL TELEFONO VIRTUAL.
echo.
echo Que hacer:
echo   1. Abri Android Studio y espera a que termine de cargar.
echo   2. En la pantalla inicial apreta "More Actions" y despues
echo      "Virtual Device Manager" (o "Device Manager").
echo   3. Apreta "Create Virtual Device", elegi un telefono y
echo      anda apretando "Next" hasta el final.
echo   4. Volve a hacer doble clic en este archivo.
echo.
echo   Lo que paso quedo anotado en ultimo_arranque.txt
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
echo NO SE PUDO PREPARAR LA APP.
echo.
echo Que hacer:
echo   1. Pedile al profesor el archivo app-debug.apk
echo   2. Ponelo dentro de la carpeta "apk" de este proyecto
echo      (con ese nombre exacto: app-debug.apk).
echo   3. Volve a hacer doble clic en este archivo.
echo.
echo   Lo que paso quedo anotado en ultimo_arranque.txt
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
