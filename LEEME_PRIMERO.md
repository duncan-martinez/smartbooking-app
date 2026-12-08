# SmartBooking — Como abrirlo

## Antes de empezar (una sola vez)

Tenes que tener estas dos carpetas **una al lado de la otra**:

```
SmartBooking
  smartbooking-app        <- la aplicacion
  smartbooking-backend    <- el servidor
```

Y en la PC tiene que estar instalado **Android Studio** (se usa solo; no hace
falta abrirlo).

La primera vez necesita **internet**, porque descarga lo que necesita Python.

---

## Abrir la aplicacion

Doble clic en este archivo:

```
INICIAR_TODO.bat
```

**Eso es todo.** No hay que abrir nada mas.

### Que va a pasar

| Lo que dice la ventana | Cuanto tarda | Que esta haciendo |
|---|---|---|
| `Encendiendo el servidor...` | 10 seg a 2 min | prepara la base de datos la primera vez |
| `Servidor encendido.` | | el servidor ya responde |
| `Encendiendo el telefono...` | 1 a 3 min | enciende el celular virtual |
| `Usando la app que viene con el proyecto.` | 2 seg | toma la app ya compilada |
| `Instalando la app...` | 10 a 20 seg | la instala en el celular virtual |
| `Abriendo SmartBooking...` | 10 a 30 seg | abre la app |
| **LISTO** | | ya podes usar la app |

La primera vez tarda unos minutos. Las siguientes veces es mucho mas rapido.

---

## Importante

- **No cierres** la ventana que dice `SmartBooking - Servidor`.
  Si la cerras, la app se queda sin datos.
- **No cierres** la ventana del celular virtual.
- Las demas ventanas se pueden cerrar cuando diga que ya podes cerrarlas.

---

## Si algo sale mal

Cada vez que se abre, el programa deja un archivo llamado
`ultimo_arranque.txt` con todo lo que paso.

Si algo no funciona, **no toques nada**: mostra ese archivo o avisale al
profesor con el mensaje que aparecio en pantalla.

---

## Otros archivos (por si hacen falta)

| Archivo | Para que sirve |
|---|---|
| `INICIAR_TODO.bat` | Abre todo. Es el unico que hay que usar. |
| `iniciar_app.bat` | Abre solo la app (si el servidor ya esta encendido). |
| `compilar_apk.bat` | Vuelve a compilar la app. Solo si el profesor lo pide. |
| `apk/app-debug.apk` | La app ya compilada. No borrar. |
