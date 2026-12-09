# Informe de pruebas manuales y revisión de evidencia

**Fecha:** 08-12-2026
**Rama:** `hito-foto-ubicacion`
**Commit revisado:** `65e4b37`
**Dispositivo de esta ejecución:** Samsung SM-S741B

## Resultados confirmados

- Se confirmó el commit esperado, se compiló la aplicación y se abrió en el Samsung.
- Se guardó y consultó una cotización con foto y ubicación; la foto de `qasamsung` se ve correctamente, según la aclaración del usuario.
- Se revisaron las capturas A7 existentes. Los casos de permiso denegado, ubicación desactivada y cámara sin foto muestran el mensaje esperado y el guardado. Esas capturas corresponden a la ejecución documentada en el registro, realizada en un Samsung SM-S908E con el commit `3aa8d2e`; no se repitieron en el SM-S741B durante esta sesión.

## Pendientes y observaciones para Bryan

- **Prueba entre dispositivos:** no se pudo abrir la cotización `Cliente Prueba QA` desde la cuenta vendedora activa del Samsung SM-S741B; no aparece en su lista. Hace falta que la cotización sea visible para esa cuenta o disponer de una cuenta de prueba autorizada que pueda consultarla. Por ello, no se confirmó el mensaje “Foto no disponible en este dispositivo”.
- **Evidencia de persistencia:** [`A4-persistencia.png`](./evidencia/A4-persistencia.png) muestra el detalle de la cotización con su foto, no el menú de la aplicación. El cierre forzado y la reapertura previos se comprobaron por adb en esa ejecución; la imagen por sí sola no muestra ese paso.
- Durante la prueba de cámara, la imagen oscura observada se explicó porque el teléfono apuntaba hacia abajo. No se considera evidencia de una falla de almacenamiento; la foto de `qasamsung` se ve correctamente.

## Alcance de cambios

No se modificó código, la matriz ni el registro existente. No se cambiaron permisos o ajustes del teléfono y no se guardaron coordenadas exactas en este informe.
