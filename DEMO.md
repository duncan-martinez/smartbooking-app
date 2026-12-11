# SmartBooking - Guia para la demo (examen)

Esta app Android se conecta a un backend Django usando una API REST (JSON).

## Como arrancar TODO para la demo (2 pasos, todo con doble clic)

### 1) Encender el BACKEND (servidor de datos)

1. Entra a la carpeta del backend (`smartbooking-backend`).
2. Haz **doble clic** en `iniciar_servidor.bat`.
   - Se abre una ventana negra. **Dejala abierta** durante toda la demo.
   - Deberia decir: `Starting development server at http://0.0.0.0:8000/`
3. (Opcional) Abre en el navegador de la PC: http://localhost:8000/api/health/
   para confirmar que el backend nuevo responde `"status": "ok"`.

### 2) Encender la APP

1. Conecta el **celular por cable USB** (recomendado) o deja que se abra el emulador.
2. En esta carpeta, haz **doble clic** en `iniciar_app.bat`.
   - El script detecta el celular o el emulador solo.
   - Compila la app la primera vez (puede tardar unos minutos).
   - Al final dice: **LISTO. La app SmartBooking ya esta abierta.**
3. Proba los botones:
   - **Ver Servicios** -> lista de servicios (traidos del servidor).
   - **Reservar la sala** / **Mis reservas** -> flujo anterior de la sala unica.
   - **Reservar turno** (con sesion iniciada) -> elegi servicio, fecha y horario
     libre; crea el turno de verdad (`/api/v2/turnos/`).
   - **Mis turnos** (con sesion iniciada) -> tus turnos, con botones para
     **reprogramar** y **cancelar** mientras esten pendientes.

## Conexion (IMPORTANTE)

La direccion del backend la elige la app sola, no hay que cambiar nada:

| Donde corre la app | Direccion que usa | Quien la configura |
|---|---|---|
| Emulador | `http://10.0.2.2:8000/` | ya viene en el codigo (10.0.2.2 = la PC vista desde el emulador) |
| Celular por cable USB | `http://127.0.0.1:8000/` | `iniciar_app.bat` ejecuta `adb reverse tcp:8000 tcp:8000` |

Por eso **no hay que tocar la IP del WiFi** ni el firewall de Windows.

## Que hacer si algo falla

| Problema | Solucion |
|---|---|
| "no se encontro el Android SDK" | Instalar Android Studio y abrirlo una vez |
| "el celular todavia no autorizo a esta PC" | Desbloquear el celular y aceptar el cartel "Permitir depuracion USB" |
| "no se pudo instalar la app" (Xiaomi) | Activar "Depuracion USB (Ajustes de seguridad)" e "Instalar via USB" |
| "el backend no responde en 127.0.0.1:8000" | Falta abrir `iniciar_servidor.bat` del backend |
| La app dice "error de conexion" | El backend esta apagado, o se desconecto el cable USB (volver a ejecutar `iniciar_app.bat`) |
| El celular no aparece (queda en "Solo carga") | Bajar la barra de notificaciones y elegir "Transferir archivos" |
| No hay ningun AVD creado | Crear un telefono virtual en Android Studio (Device Manager) o usar un celular por USB |
| La app muestra bien los datos pero el cartel dice "Mostrando datos de ejemplo" | El emulador arranco sin red: `iniciar_app.bat` lo detecta, reinicia Android solo y avisa. Si el aviso dice "sigue sin red", cerrar el emulador con la X y volver a ejecutar |

## Datos de ejemplo ya cargados

- 5 servicios (Corte de pelo, Consulta general, Manicura, Masaje, Clase de ingles).
- 2 turnos de ejemplo (Juan Perez, Maria Lopez).

Si necesitas recargar los datos de ejemplo (desde la carpeta del backend):
```
venv\Scripts\python.exe manage.py seed_data
```

## Panel de administracion (opcional)

- http://localhost:8000/admin/  usuario: `admin`  contrasena: `admin12345`

## Red de seguridad (si algo falla el dia del examen)

- Si la PC no puede compilar, pedir el APK ya compilado y dejarlo en la carpeta
  `apk/` de este proyecto: `iniciar_app.bat` lo instala sin compilar.
- Si el servidor no arranca, verificar que la carpeta `venv` exista en el backend.
  Si no existe, ejecutar `iniciar_servidor.bat` de nuevo (lo crea solo) o
  `recrear_venv.bat`.
