# smartbooking-app

App Android (**Java**) del proyecto **SmartBooking**. Consume la API del backend
Django y permite ver servicios, reservar turnos y ver los turnos reservados.

## Requisitos

- **Android Studio** instalado (incluye el SDK de Android y el emulador).
- Conexión a internet **solo la primera vez** (para bajar dependencias de Gradle).

## Cómo ejecutarlo

1. Abrir **Android Studio** → **Open** → seleccionar la carpeta de este proyecto.
2. Esperar a que termine el **Gradle Sync** (la primera vez baja dependencias; puede tardar).
3. Arrancar el **backend** primero (ver el repo `smartbooking-backend`, `iniciar_servidor.bat`).
4. Elegir un dispositivo y presionar **Run ▶**:
   - **Emulador**: encender un AVD y correr. No hay que tocar nada (la app usa
     `http://10.0.2.2:8000/`, que es el PC visto desde el emulador).
   - **Celular físico por cable USB**: conectar el teléfono (Depuración USB activada),
     ejecutar en una terminal `adb reverse tcp:8000 tcp:8000`, y cambiar en
     `app/src/main/java/com/smartbooking/app/api/ApiClient.java` la `BASE_URL` a
     `http://127.0.0.1:8000/`.
   - **Celular físico por Wi-Fi**: cambiar `BASE_URL` a la IP LAN del PC,
     ej. `http://192.168.1.6:8000/` (celular y PC en la misma red).

## Pantallas

- **Ver Servicios**: lista de servicios (`GET /api/servicios/`).
- **Reservar Turno**: formulario para crear un turno (`POST /api/turnos/`).
- **Mis Turnos**: turnos reservados (`GET /api/turnos/`).
- Si el backend no responde, la app usa datos de respaldo locales (`DatosRespaldo`).

## Notas

- El manifest ya incluye `android:usesCleartextTraffic="true"` para permitir HTTP en
  desarrollo (Android 9+). No quitarlo en desarrollo.
- Documentación extra de la demo en `DEMO.md`.
