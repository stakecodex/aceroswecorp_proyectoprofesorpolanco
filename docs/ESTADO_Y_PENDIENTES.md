# Estado del proyecto y pendientes de entrega

**Revisión:** 09-12-2026  
**Rama:** `main` (incluye `hito-foto-ubicacion`, fusionada y subida a GitHub)  
**Versiones probadas:** commit `3aa8d2e` (08-12-2026) y `19f6e7c` (09-12-2026)  
**Entrega:** 09-12-2026

Este documento resume lo implementado y lo que aún requiere comprobación o evidencia. La matriz detallada está en [REGISTRO_PRUEBAS_Y_MATRIZ_TRAZABILIDAD.md](./REGISTRO_PRUEBAS_Y_MATRIZ_TRAZABILIDAD.md) y las capturas en [`evidencia/`](./evidencia/).

## Hecho

### Aplicación

- Pantallas con el estilo compartido; inventario y cotizaciones usan listas dinámicas leídas de Firestore.
- Productos: consulta para usuarios autorizados; crear, editar y eliminar desde el inventario de administrador.
- Cotizaciones: el vendedor crea y consulta las propias, con foto y ubicación opcionales; el administrador las consulta todas y busca por cliente o folio.
- Pantalla de bienvenida animada antes del login.
- Se retiraron ocho pantallas de administrador que no tenían funcionalidad.
- Ubicación con manejo de permiso denegado, servicio desactivado y ausencia de ubicación reciente.
- Consulta de `rates.CLP` en un hilo de trabajo, diálogo con tres acciones y apertura HTTPS con `ACTION_VIEW`.

### Conservación de las fotos

Las fotos se guardan en el almacenamiento privado de la aplicación (`files/fotos/`) y en Firestore solo queda la ruta relativa en el campo `fotoRuta`. No se guardan imágenes codificadas en documentos.

**Justificación:** Firebase Storage requiere un plan de pago y el proyecto usa el plan gratuito. El enunciado permite otra estrategia persistente justificada.

**Limitaciones:** la foto solo se ve en el teléfono que la tomó y se pierde si se desinstala la aplicación o se borran sus datos. El administrador no la ve desde otro dispositivo.

`storage.rules` y sus pruebas siguen en el repositorio, pero la aplicación no usa Firebase Storage.

### Validación del 08-12-2026

- `npm run test:rules`: **10/10** aprobadas ([salida](./evidencia/test-reglas.txt)).
- `:app:assembleDebug` correcto; 7 pruebas unitarias aprobadas; `:app:lintDebug` con 0 errores y 243 advertencias.
- Pruebas manuales en un Samsung SM-S908E con Android 16: **A1 a A7** (vendedor) y **B1 a B4** (administrador) aprobadas. La foto de B4 la tomó el usuario en el teléfono.
- Tipo de cambio en línea, acción "Más tarde" del diálogo y apertura del enlace HTTPS: aprobadas.
- Foto en otro dispositivo (A4b): `COT-YCIKPX` abierta en el SM-S908E muestra "Foto no disponible en este dispositivo".
- Pruebas funcionales **P1 a P9** del 09-12-2026 aprobadas: registro, login, recuperación, cierre de sesión, CRUD de productos y cotizaciones, Intents y tipo de cambio sin conexión.
- APK de depuración: `app/build/outputs/apk/debug/app-debug.apk`.
- `app/google-services.json` y `local.properties` son configuraciones locales ignoradas por Git.

## Pendiente

### 1. Reglas de Firestore: sin pendientes

Verificado en la consola de Firebase el 8-12-2026 (reglas por rol publicadas ese día a las 3:29 p.m., sin fecha de vencimiento). Sin captura en el repositorio.

### 2. Casos no verificados

- Revisión en la consola de Firebase de la cuenta y el perfil creados en P1.
- Entrega del correo de recuperación de contraseña.
- Ubicación encendida pero sin lectura reciente.
- Giro de pantalla en el teléfono.
- Prueba instrumentada sobre la versión actual (la última ejecución es del 19-11-2026).
- Comparación visual con el canvas **“Layouts App Móvil Aceros We-Corp”**.

### 3. Detalles observados, sin corregir

- Los indicadores "Última actualización", "Vencen hoy", "Por vencer" y "Por cobrar" muestran "—".
- El stock se lee en singular ("Stock 90 unidad").
- La barra inferior de administrador cambia entre pantallas: cinco opciones en el menú, cuatro en los historiales, y "Reportes" pasa a llamarse "Ventas" en la pantalla de ventas.
- Los diálogos y listas desplegables se ven claros sobre la interfaz oscura.
- La aplicación usa el ícono por defecto de Android.
- El cierre de sesión pide confirmación, pero no muestra un Toast al salir.
- Las pantallas de Clientes y Usuarios solo avisan que estarán disponibles próximamente.

### 4. Datos de prueba por limpiar

Quedaron cuatro cotizaciones de prueba en Firestore (`COT-PSXRD8`, `COT-ZVBELB`, `COT-UZZRHX`, `COT-ZKWXSY`). La primera incluye una ubicación real.

Quedó además la cuenta de prueba `qa0912@example.com` y su documento en `perfiles`, por borrar desde la consola de Firebase.

### 5. Cerrar la entrega

- Preparar y registrar la demostración final.
