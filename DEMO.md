# SmartBooking - Guia para la demo (examen)

Esta app Android (carpeta `smartbooking-app`) se conecta a un backend Django
(carpeta `smartbooking-backend`) usando una API REST (JSON).

## Estructura del proyecto

- `smartbooking-backend/smartbooking-backend/` -> Backend Django (SQLite)
- `smartbooking-app/` ............................> App Android (Retrofit)

## Como arrancar TODO para la demo (2 pasos)

### 1) Encender el BACKEND (servidor de datos)

1. Entra a la carpeta `smartbooking-backend/smartbooking-backend/`
2. Haz **doble clic** en `iniciar_servidor.bat`
   - Se abre una ventana negra. **Dejala abierta.**
   - Deberia decir: `Starting development server at http://0.0.0.0:8000/`
3. (Opcional) Abre en el navegador del PC: http://localhost:8000/api/servicios/
   para confirmar que devuelve la lista de servicios en JSON.

### 2) Encender la APP (Android Studio)

1. Abre el proyecto `smartbooking-app` en Android Studio.
2. Inicia el emulador (Pixel_7).
3. Click en "Run" (triangulo verde).
4. Proba los 3 botones:
   - **Ver Servicios** -> lista de servicios (traidos del servidor).
   - **Reservar Turno** -> completa el form y confirma (crea el turno de verdad).
   - **Mis Turnos** -> ver todos los turnos guardados.

## Conexion (IMPORTANTE)

- La app en el **emulador** llega al backend por `http://10.0.2.2:8000/`
  (`10.0.2.2` = "localhost" de tu PC visto desde el emulador).
  Esto ya esta configurado en `api/ApiClient.java`.
- Si probas en un **celular fisico**, cambia en `ApiClient.java` la
  `BASE_URL` por `http://TU_IP_LOCAL:8000/` (tu IP de la PC, la ves con `ipconfig`)
  y asegurate de que el celular y la PC esten en la misma red WiFi.

## Datos de ejemplo ya cargados

- 5 servicios (Corte de pelo, Consulta general, Manicura, Masaje, Clase de ingles).
- 2 turnos de ejemplo (Juan Perez, Maria Lopez).

Si necesitas recargar los datos de ejemplo:
```
venv\Scripts\python.exe manage.py seed_data
```

## Panel de administracion (opcional)

- http://localhost:8000/admin/  usuario: `admin`  contrasena: `admin12345`

## Red de seguridad (si algo falla el dia del examen)

- La pantalla "Ver Servicios" tiene **datos de respaldo locales**: si el
  servidor no responde, igual muestra la lista de servicios para que la demo
  no quede vacia.
- Si el servidor no arranca, verifica que la carpeta `venv` exista dentro de
  `smartbooking-backend/smartbooking-backend/`.
