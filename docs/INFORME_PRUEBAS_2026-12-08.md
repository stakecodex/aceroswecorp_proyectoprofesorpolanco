# Informe de pruebas, revisión de evidencia y estado de pendientes

**Fecha:** 08-12-2026
**Rama nueva:** `revision-splash-y-pendientes-bryan`
**Versión probada en el Samsung:** `65e4b37`
**Commit del splash:** `8814582`
**Dispositivo de la prueba manual:** Samsung SM-S741B

> El commit probado en el teléfono (`65e4b37`) es anterior al splash (`8814582`), que aún no se ha probado visualmente en un dispositivo. Confirmar con Bryan qué revisión debe usarse para la validación final.

## Trabajo realizado y resultados

- En la ejecución del Samsung se confirmó la versión `65e4b37`, se compiló la app y se verificó que abre.
- Se guardó y consultó una cotización con foto y ubicación; la foto de `qasamsung` se ve correctamente, según la aclaración del usuario.
- En la lista se observaron una cotización de 1 unidad por `$22.134` y `qasamsung` de 2 unidades por `$44.268`. Esto es consistente con el total según cantidad, pero no confirma el recálculo en vivo al cambiar la cantidad durante la creación en `65e4b37`.
- Se revisaron las capturas A7 existentes. Los casos de permiso denegado, ubicación desactivada y cámara sin foto muestran el mensaje esperado y el guardado. Esas capturas corresponden a la ejecución documentada en el registro, realizada en un Samsung SM-S908E con el commit `3aa8d2e`; no se repitieron en el SM-S741B durante esta sesión.
- Se implementó la animación compartida del splash: trazo láser de la “W”, chispas que siguen el trazo, relleno, aparición del texto y transición al flujo real de la app. Está en el commit `8814582`; todavía no se ha instalado ni validado visualmente en el Samsung.
- `.\gradlew.bat :app:assembleDebug` terminó correctamente después de los cambios del splash. Esto valida el build debug, no la instalación del APK final.
- El registro consigna `RUN-FW-02` aprobado, con 10/10 pruebas de reglas. Esta evidencia corresponde al emulador de Firestore; no sustituye pruebas manuales de autorización en la app.

## Pendientes para Bryan y para el cierre

- **Entre dispositivos:** la cotización `Cliente Prueba QA` no aparece en la lista de la cuenta vendedora activa del SM-S741B. Falta hacerla accesible a una cuenta de prueba autorizada y comprobar que el teléfono muestra **“Foto no disponible en este dispositivo”**.
- **Total dinámico (próxima comprobación de Aníbal):** en `65e4b37`, abrir Nueva cotización, elegir un producto, comparar el total con cantidad 1 y luego 2, y guardar evidencia de que el total cambia antes de guardar. Los totales ya observados en la lista son solo evidencia indirecta.
- **Captura de login:** tomar y guardar en `docs/evidencia/` una captura limpia de la pantalla de login, sin credenciales visibles. La captura observada en esta sesión no se guardó como archivo de evidencia.
- **Cotización de Bryan con foto:** pedirle el folio/nombre exacto de una cotización que sí tenga foto y confirmar que sea visible para la cuenta vendedora. `Cliente Ficticio QA` está sin foto y no sirve para este caso.
- **Evidencia A4:** [`A4-persistencia.png`](./evidencia/A4-persistencia.png) muestra el menú, no el detalle de la cotización con su foto después de reabrir la app. Hay que repetir ese caso y guardar una captura que demuestre el criterio; no considerar la captura actual como evidencia suficiente.
- **Repetición de A7:** permiso denegado, ubicación apagada y cámara cancelada tienen evidencia consistente en el registro, pero esas capturas son de otro Samsung y del commit `3aa8d2e`. Repetirlas en el teléfono/version acordados si se requiere validar esa entrega concreta.
- **Casos manuales aún no verificados según el registro:** registro de cuenta nueva, login incorrecto, cierre de sesión, edición/eliminación real de cotizaciones y permisos/aislamiento de productos y cotizaciones desde la app. El tipo de cambio sin conexión también sigue sin verificar. Consultar la matriz para no duplicar los casos ya aprobados.
- **Splash:** revisar visualmente en un teléfono la animación del commit `8814582` y confirmar su llegada al login/flujo real.
- **Versión de entrega:** el Samsung se probó con `65e4b37`; la nueva rama incluye el commit de splash `8814582`. Confirmar con Bryan si esta rama es la que debe validarse. Después generar el APK final desde la rama acordada, instalarlo en el Samsung y comprobar que abre.
- Durante la prueba de cámara, la imagen oscura observada se explicó porque el teléfono apuntaba hacia abajo. No se considera evidencia de una falla de almacenamiento; la foto de `qasamsung` se ve correctamente.

## Alcance y estado de archivos

Se actualizó este informe en la rama nueva. El registro, la matriz y la carpeta de evidencias no se editaron. Los cambios de icono del launcher y los archivos `.idea` quedaron fuera de los commits de esta rama. No se cambiaron permisos o ajustes del teléfono y no se guardaron coordenadas exactas en este informe.
