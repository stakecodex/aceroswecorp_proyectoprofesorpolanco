# Informe de pruebas, revisión de evidencia y estado de pendientes

**Fecha del informe original:** 08-12-2026
**Última actualización:** 09-12-2026
**Rama nueva:** `revision-splash-y-pendientes-bryan`
**Versión observada en esta revisión:** hash del APK no verificado
**Commit del splash:** `8814582`
**Dispositivo de la prueba manual:** Samsung SM-S741B

> El informe previo identifica `65e4b37` como la versión probada anteriormente. En esta revisión no se pudo confirmar el hash del APK que está corriendo. La app se observó desde la rama `revision-splash-y-pendientes-bryan`; el código de la app seguía en `91d8c2d` y los commits posteriores solo actualizaron documentación. No atribuir las observaciones actuales a `65e4b37` hasta verificar la instalación. El splash del commit `8814582` aún no se ha probado visualmente en un dispositivo.

## Trabajo realizado y resultados

- En la prueba anterior se documentó `65e4b37` como la versión instalada. Esta revisión no pudo volver a verificar el hash del APK.
- En la app abierta se cambió la cantidad de 1 a 2 durante la creación y el total cambió de `$22.134` a `$44.268` antes de guardar. No se guardó una cotización nueva; esta observación confirma el recálculo en vivo en la app observada, pero no se puede atribuir a `65e4b37` sin verificar el APK.
- Se abrió `qasamsung` en Mis cotizaciones y se observaron su foto y sus coordenadas. No se modificó ni se guardó esa cotización. La versión del APK en esta observación no quedó identificada.
- Se abrió `Cliente Ficticio QA` y se confirmó que su detalle no muestra foto ni coordenadas; no sirve para comprobar el caso de foto creada en otro dispositivo.
- Se revisaron las capturas A7 existentes. Los casos de permiso denegado, ubicación desactivada y cámara sin foto muestran el mensaje esperado y el guardado. Esas capturas corresponden a la ejecución documentada en el registro, realizada en un Samsung SM-S908E con el commit `3aa8d2e`; no se repitieron en el SM-S741B durante esta sesión.
- Se implementó la animación compartida del splash: trazo láser de la “W”, chispas que siguen el trazo, relleno, aparición del texto y transición al flujo real de la app. Está en el commit `8814582`; todavía no se ha instalado ni validado visualmente en el Samsung.
- `.\gradlew.bat :app:assembleDebug` terminó correctamente después de los cambios del splash. Esto valida el build debug, no la instalación del APK final.
- El registro consigna `RUN-FW-02` aprobado, con 10/10 pruebas de reglas. Esta evidencia corresponde al emulador de Firestore; no sustituye pruebas manuales de autorización en la app.

## Pendientes para Bryan y para el cierre

- **Entre dispositivos:** se creó `COT-YCIKPX` (`qaed0812`) en el SM-S741B con una foto, que se ve en el teléfono de origen aunque quedó oscura. Falta que Bryan abra ese folio en su dispositivo y confirme **“Foto no disponible en este dispositivo”**; pedirle una captura de ese resultado para guardarla en `docs/evidencia/` (todavía no existe). Debe usar la misma cuenta vendedora QA: una cuenta vendedora nueva no verá la cotización por el aislamiento de acceso. Las coordenadas mostradas no se solicitaron en esta ejecución y no se consideran verificadas. No marcar el caso aprobado hasta completar la revisión de Bryan.
- **Total dinámico en `65e4b37`:** el recálculo se observó en la app abierta, pero el APK no quedó identificado como `65e4b37` y no se guardó captura de esa prueba. Repetir en la versión acordada si se necesita evidencia atribuible a ese commit.
- **Captura de login:** tomar y guardar en `docs/evidencia/` una captura limpia de la pantalla de login, sin credenciales visibles. La captura observada en esta sesión no se guardó como archivo de evidencia.
- **Evidencia A4:** [`A4-persistencia.png`](./evidencia/A4-persistencia.png) muestra el menú, no el detalle de la cotización con su foto después de reabrir la app. Hay que repetir ese caso y guardar una captura que demuestre el criterio; no considerar la captura actual como evidencia suficiente.
- **Repetición de A7:** permiso denegado, ubicación apagada y cámara cancelada tienen evidencia consistente en el registro, pero esas capturas son de otro Samsung y del commit `3aa8d2e`. Repetirlas en el teléfono/version acordados si se requiere validar esa entrega concreta.
- **Casos manuales aún no verificados según el registro:** registro de cuenta nueva, login incorrecto, cierre de sesión, edición/eliminación real de cotizaciones y permisos/aislamiento de productos y cotizaciones desde la app. El tipo de cambio sin conexión también sigue sin verificar. Consultar la matriz para no duplicar los casos ya aprobados.
- **Splash:** revisar visualmente en un teléfono la animación del commit `8814582` y confirmar su llegada al login/flujo real.
- **Versión de entrega:** la rama nueva contiene `31af17b` (actualización documental; el código de la app no cambió en ese commit). El hash del APK abierto no se verificó. Confirmar con Bryan la revisión que debe validarse. Después generar el APK final desde la rama acordada, instalarlo en el Samsung y comprobar que abre.
- Durante la prueba de cámara, la imagen oscura observada se explicó porque el teléfono apuntaba hacia abajo. No se considera evidencia de una falla de almacenamiento; la foto de `qasamsung` se ve correctamente.

## Alcance y estado de archivos

Se actualizaron este informe y el registro; la carpeta de evidencias no se modificó y no se guardaron capturas nuevas. Se creó `COT-YCIKPX` con una foto local en el SM-S741B y la cotización quedó registrada en Firebase. Las coordenadas mostradas no se solicitaron en esta ejecución y no se consideran verificadas. No se modificó el código de la app. Los cambios de icono del launcher y los archivos `.idea` quedaron fuera de los commits de esta rama.
