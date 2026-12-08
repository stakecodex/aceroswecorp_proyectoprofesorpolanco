# Estado del proyecto y pendientes de entrega

**Revisión:** 08-12-2026  
**Rama:** `hito-foto-ubicacion` (sin push ni fusión a `main`)  
**Versión probada:** commit `3aa8d2e`  
**Entrega:** 09-12-2026

Este documento resume lo implementado y lo que aún requiere comprobación o evidencia. La matriz detallada está en [REGISTRO_PRUEBAS_Y_MATRIZ_TRAZABILIDAD.md](./REGISTRO_PRUEBAS_Y_MATRIZ_TRAZABILIDAD.md) y las capturas en [`evidencia/`](./evidencia/).

## Hecho

### Aplicación

- Pantallas con el estilo compartido; inventario y cotizaciones usan listas dinámicas leídas de Firestore.
- Productos: consulta para usuarios autorizados; crear, editar y eliminar desde el inventario de administrador.
- Cotizaciones: el vendedor crea y consulta las propias, con foto y ubicación opcionales; el administrador las consulta todas y busca por cliente o folio.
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
- Pruebas manuales en un Samsung SM-S908E con Android 16: **A1 a A7** (vendedor) y **B1 a B4** (administrador) aprobadas.
- Tipo de cambio en línea, acción "Más tarde" del diálogo y apertura del enlace HTTPS: aprobadas.
- APK de depuración: `app/build/outputs/apk/debug/app-debug.apk`.
- `app/google-services.json` y `local.properties` son configuraciones locales ignoradas por Git.

## Pendiente

### 1. Confirmar las reglas de Firestore en la consola

El equipo informa que las reglas están publicadas en el proyecto `aceroswecorp`, pero **no se verificó**. Revisar Firestore > Reglas y guardar una captura **antes del 10-12-2026**, fecha en que vence el modo de prueba indicado en el requerimiento original.

### 2. Casos no verificados

- Registro de cuenta y creación del perfil.
- Contraseña incorrecta y correo inválido.
- Cierre de sesión: vuelta al login e historial limpio.
- Guardar, crear y eliminar productos desde la aplicación.
- Actualizar las notas de una cotización existente.
- Que un vendedor no vea las cotizaciones de otro, con dos cuentas reales.
- Ubicación encendida pero sin lectura reciente.
- Tipo de cambio sin conexión.
- Acciones "Confirmar" y "Cancelar" del diálogo.
- Pantallas de Clientes y Usuarios.
- Giro de pantalla en el teléfono.
- Prueba instrumentada sobre la versión actual (la última ejecución es del 19-11-2026).
- Comparación visual con el canvas **“Layouts App Móvil Aceros We-Corp”**.

### 3. Detalles observados, sin corregir

- Los indicadores "Última actualización", "Vencen hoy", "Por vencer" y "Por cobrar" muestran "—".
- El stock se lee en singular ("Stock 90 unidad").
- La barra inferior de administrador cambia entre pantallas: cinco opciones en el menú, cuatro en los historiales, y "Reportes" pasa a llamarse "Ventas" en la pantalla de ventas.
- Los diálogos y listas desplegables se ven claros sobre la interfaz oscura.
- La aplicación usa el ícono por defecto de Android.

### 4. Datos de prueba por limpiar

Quedaron cuatro cotizaciones de prueba en Firestore (`COT-PSXRD8`, `COT-ZVBELB`, `COT-UZZRHX`, `COT-ZKWXSY`). La primera incluye una ubicación real.

### 5. Cerrar la entrega

- Revisar y fusionar la rama en `main`.
- Generar el paquete de entrega (APK y ZIP del código sin configuraciones locales).
- Preparar y registrar la demostración final.
