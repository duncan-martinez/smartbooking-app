# smartbooking-app

App Android (**Java**) del proyecto **SmartBooking**. Consume la API del backend
Django y permite ver servicios, reservar turnos y ver los turnos reservados.

## Requisitos

- **Android Studio** instalado (trae el SDK de Android, el Java y el emulador).
- Conexión a internet **solo la primera vez** (Gradle baja dependencias).

## Cómo ejecutarlo (con doble clic)

1. Encender **primero el backend**: en la carpeta del backend, doble clic en
   `iniciar_servidor.bat` y **dejar esa ventana abierta**.
2. En esta carpeta, doble clic en **`iniciar_app.bat`**.

El script hace todo solo. **No hace falta abrir Android Studio.**

| Paso | Qué hace |
|---|---|
| 1 | Busca el Android SDK en la PC y genera `local.properties` |
| 2 | Detecta si hay un **celular conectado por USB** |
| 3 | Compila la app (solo la primera vez o si cambió el código) |
| 4 | Instala y abre la app |
| 5 | Evita que se apague la pantalla mientras dura la demo |

### Celular o emulador: lo elige solo

- Si hay un **celular conectado por cable USB** -> usa el celular. Configura el
  cable con `adb reverse tcp:8000 tcp:8000`, así el celular llega al backend del
  PC sin importar la red WiFi ni el firewall de Windows.
- Si **no hay celular conectado** -> enciende el **emulador** que ya tengas
  creado en Android Studio.

`app/src/main/java/com/smartbooking/app/api/ApiClient.java` elige solo la
dirección del backend según el dispositivo:

| Dispositivo | Dirección usada |
|---|---|
| Emulador | `http://10.0.2.2:8000/` (10.0.2.2 = localhost del PC visto desde el emulador) |
| Celular por cable USB | `http://127.0.0.1:8000/` (lo redirige `adb reverse`) |

No hay que cambiar nada a mano ni compilar dos veces.

### Preparar el celular (una sola vez)

**Xiaomi / Redmi / POCO**

1. Ajustes -> Sobre el teléfono -> tocar **"Versión MIUI"** 7 veces.
2. Ajustes -> Ajustes adicionales -> **Opciones de desarrollador** ->
   activar **"Depuración USB"**.
3. En la misma pantalla activar **"Depuración USB (Ajustes de seguridad)"**
   (es un interruptor aparte y sin él la instalación falla).
4. Activar **"Instalar vía USB"** si aparece.
5. Conectar el cable y aceptar el cartel **"¿Permitir depuración USB?"**.

**Samsung**

1. Ajustes -> Información del teléfono -> Información del software ->
   tocar **"Número de compilación"** 7 veces.
2. Ajustes -> Opciones de desarrollador -> activar **"Depuración USB"**.
3. Conectar el cable y aceptar el cartel **"¿Permitir depuración USB?"**.

En los dos casos, si el celular queda en **"Solo carga"**, cambiarlo a
**"Transferir archivos"**: en modo carga adb no lo detecta.

## Si la PC es lenta y no puede compilar

Compilar Gradle la primera vez puede tardar mucho en una PC modesta. Alternativa:
copiar el archivo `app-debug.apk` ya compilado dentro de la carpeta `apk/` de este
proyecto. `iniciar_app.bat` lo detecta y lo instala **sin compilar nada**.

## Pantallas

- **Iniciar sesión**: `POST /api/auth/login/` con `admin` / `admin12345`
  (administrador) o `cliente` / `cliente12345` (cliente).
- **Ver Servicios**: lista de servicios (`GET /api/v2/servicios/`).
- **Reservar turno** (requiere sesión): elige servicio, fecha y un horario
  libre (`GET /api/v2/disponibilidad/` + `POST /api/v2/turnos/`).
- **Mis turnos** (requiere sesión): turnos del usuario (`GET /api/v2/mis-turnos/`),
  con opciones de **reprogramar** (`PATCH /api/v2/turnos/{id}/`) y **cancelar**
  (`DELETE /api/v2/turnos/{id}/`) mientras estén pendientes.
- **Reservar la sala** / **Mis reservas**: flujo anterior sobre `/api/reservas/`
  (se mantiene para la demo de la sala única).

Todas las pantallas leen y escriben en el backend. Si el backend está apagado, la
app abre igual pero muestra un mensaje de error de conexión.

El login guarda el **access token JWT** en `SessionManager` y la app lo envía como
`Authorization: Bearer <token>`, aceptado por las rutas v2 del backend.

## Actualizar el proyecto después de un cambio (`git pull`)

1. Cerrar la app y **todas** las ventanas negras del servidor.
2. En la carpeta del backend: `git pull`
3. En esta carpeta: `git pull`
4. Doble clic en `INICIAR_TODO.bat`.

El script instala la app **más nueva** entre la compilada en esta PC y la que
viene en `apk/app-debug.apk`, así después de un `git pull` nunca queda instalada
una versión vieja. Si el servidor que está encendido es el anterior, el script
avisa y no abre la app (esa versión fallaba con `404 Not Found` al iniciar sesión).

Versión actual de la app: **1.2** (`versionCode 3`).

## Notas

- El manifest ya incluye `android:usesCleartextTraffic="true"` para permitir HTTP
  en desarrollo (Android 9+). No quitarlo en desarrollo.
- `local.properties` no está en el repo (depende de cada PC): lo genera
  `iniciar_app.bat` automáticamente.
- Documentación extra de la demo en `DEMO.md`.
