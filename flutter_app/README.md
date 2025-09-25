# WS Event App Mobile

Aplicación Flutter que consume el backend de eventos incluido en este repositorio. Permite iniciar sesión, listar los eventos asociados al usuario autenticado y consultar los detalles de cada evento.

## Requisitos

- Flutter 3.13 o superior
- Dart 3.2 o superior
- Backend en ejecución (por defecto se asume `http://localhost:8080`)

## Configuración

1. Posiciónate en la carpeta del frontend:

   ```bash
   cd flutter_app
   ```

2. Instala las dependencias:

   ```bash
   flutter pub get
   ```

3. La app detecta automáticamente si se está ejecutando en un emulador Android y reemplaza `localhost` por `10.0.2.2`, por lo que no necesitas hacer configuraciones adicionales cuando corres el backend en tu máquina.

4. (Opcional) Si tu backend está en otra URL, puedes sobreescribirla al compilar ejecutando:

   ```bash
   flutter run --dart-define=API_BASE_URL=http://192.168.0.10:8080
   ```

   También puedes añadir el valor al archivo `.vscode/launch.json` o al workflow que utilices.

## Ejecución

Para ejecutar la app en un dispositivo o emulador:

```bash
flutter run
```

La app solicitará las credenciales configuradas en el backend (`/auth/login`). Tras autenticarse mostrará la lista paginada de eventos, permitiendo refrescar y acceder a un detalle por evento.

## Pruebas

Puedes ejecutar los tests básicos con:

```bash
flutter test
```

(Actualmente no se incluyen pruebas unitarias, pero la infraestructura está preparada para agregarlas en el futuro.)
