# Registro de pruebas y matriz de trazabilidad

**Proyecto:** Aceros We-Corp

**Revisión:** 09-12-2026

**Alcance:** autenticación, persistencia, vistas móviles, fotos en almacenamiento local e integración del dispositivo
**Estado:** pruebas de reglas y pruebas manuales en un teléfono ejecutadas el 08-12-2026 sobre el commit `3aa8d2e`. Quedan casos sin verificar (ver tablas). Reglas publicadas: Verificado en la consola de Firebase el 8-12-2026 (reglas por rol publicadas ese día a las 3:29 p.m., sin fecha de vencimiento). Sin captura en el repositorio.

## Ejecución reproducible

Las reglas se prueban contra el emulador local, con perfiles y datos ficticios. No se conecta al proyecto Firebase de producción.
Se necesita Node.js 20 o superior y Firebase CLI 15.x (`npm install -g firebase-tools`).

```powershell
npm ci
npm run test:rules
npm run test:storage
```

La aplicación ya no usa Firebase Storage: `test:storage` solo comprueba `storage.rules` y no se volvió a ejecutar el 08-12-2026.

Para validar los recursos Android se requiere el `google-services.json` del equipo, excluido del repositorio:

```powershell
.\gradlew.bat :app:assembleDebug
```

No basta con añadir `firestore.rules` al repositorio para cambiar la configuración de Firebase. Una persona con acceso al proyecto debe publicar las reglas antes de que venza el modo de prueba y guardar la evidencia de esa publicación. Verificado en la consola de Firebase el 8-12-2026 (reglas por rol publicadas ese día a las 3:29 p.m., sin fecha de vencimiento). Sin captura en el repositorio.

## Registro de ejecución

| Ejecución | Fecha | Entorno | Resultado | Evidencia |
| --- | --- | --- | --- | --- |
| RUN-FW-01 | 19-11-2026 | Firestore Emulator; Node 24.19.0; Firebase CLI 15.36.0; Firebase JS 13.4.0 | Aprobado: 10/10 casos | Salida de `npm run test:rules` en esta rama |
| RUN-ST-01 | 19-11-2026 | Firestore y Firebase Storage Emulators; Firebase CLI 15.36.0 | Aprobado: 4/4 casos | Salida de `npm run test:storage` en esta rama |
| RUN-ANDROID-01 | 19-11-2026 | Android SDK local; Java 25.0.3; `google-services.json` local | Build debug y pruebas unitarias aprobados | Salida de `:app:assembleDebug` y `:app:testDebugUnitTest` |
| RUN-UI-01 | 19-11-2026 | Emulador Pixel 6a; Android 17 | Aprobado: pantalla de login muestra las acciones principales | Salida de `:app:connectedDebugAndroidTest` |
| RUN-APP-01 | 08-12-2026 | Samsung SM-S908E; Android 16; `installDebug` del commit `3aa8d2e`; cuentas vendedor y administrador | Aprobados A1 a A7 y B1 a B4; casos APP con resultado individual | Carpeta [`evidencia/`](./evidencia/) |
| RUN-FIREBASE-01 | 08-12-2026 | Proyecto AcerosWecorp | Verificado en la consola de Firebase el 8-12-2026 (reglas por rol publicadas ese día a las 3:29 p.m., sin fecha de vencimiento). Sin captura en el repositorio. | Comprobación en consola informada por el usuario |
| RUN-FW-02 | 08-12-2026 | Firestore Emulator; Node 24.19.0; Firebase CLI 15.38.1; Java 25.0.4 | Aprobado: 10/10 casos | [`evidencia/test-reglas.txt`](./evidencia/test-reglas.txt) |
| RUN-ANDROID-02 | 08-12-2026 | Android SDK local; Java 25.0.4; commit `3aa8d2e` | Build debug aprobado; 7 pruebas unitarias aprobadas; lint con 0 errores y 243 advertencias; prueba instrumentada compilada, no ejecutada | Salida de `:app:assembleDebug`, `:app:testDebugUnitTest` y `:app:lintDebug` (sin archivo adjunto) |

En las capturas del repositorio, los decimales de las coordenadas están tapados porque el repositorio es público.

Al completar una ejecución, registrar fecha, versión/entorno, resultado por caso y adjuntar la evidencia en la entrega. No marcar como aprobados los casos de aplicación con datos de ejemplo estáticos.

## Matriz de trazabilidad

| Requisito | Criterio verificable | Casos | Estado actual |
| --- | --- | --- | --- |
| AUTH-01 | Registro crea cuenta y perfil propio con rol `vendedor`; el rol no se elige desde la app. | APP-01, FW-02 | Regla aprobada en emulador (08-12-2026); registro desde la app no verificado |
| AUTH-02 | Login lleva al menú correspondiente al rol guardado; sesión persiste y se puede cerrar. | APP-02 a APP-04 | Menú por rol aprobado; sesión persiste tras forzar cierre; error de login y vuelta al login no verificados |
| UI-01 | Pantallas distintas de login/registro usan el encabezado, logo, franja, campos y tarjetas del estilo de autenticación. | UI-01 | Capturas guardadas; comparación con el canvas no verificada |
| DB-01 | Un vendedor solo lee su perfil; no puede crear otro rol ni modificar/eliminar su perfil. Administrador puede consultar y actualizar perfiles. | FW-01 a FW-04 | Aprobado en emulador (08-12-2026). Verificado en la consola de Firebase el 8-12-2026 (reglas por rol publicadas ese día a las 3:29 p.m., sin fecha de vencimiento). Sin captura en el repositorio. |
| DB-02 | Vendedor y administrador leen productos; solo administrador crea, actualiza o elimina productos. | FW-05 | Aprobado en emulador; lectura vista en la app; escritura desde la app no verificada |
| DB-03 | Vendedor consulta y crea cotizaciones propias; no puede consultar las de otros ni cambiar el `vendedorUid`. Administrador accede a todas y puede eliminarlas. | FW-06 a FW-09 | Aprobado en emulador; creación y consulta vistas en la app; aislamiento entre dos vendedores y eliminación no verificados en la app |
| DB-04 | Sin autenticación no se leen perfiles, productos ni cotizaciones protegidos. | FW-10 | Aprobado en emulador (08-12-2026). Verificado en la consola de Firebase el 8-12-2026 (reglas por rol publicadas ese día a las 3:29 p.m., sin fecha de vencimiento). Sin captura en el repositorio. |
| H3-DATA | CRUD de productos/cotizaciones, modelos y consultas dinámicas de Firestore. | APP-05 | Consultas, filtros y creación de cotizaciones aprobados; guardar, editar y eliminar no verificados |
| H4-CAM | Captura de cámara y conservación persistente en el almacenamiento privado de la app, con la ruta en `fotoRuta` (no se guardan imágenes en Firestore). | APP-06 | Aprobado: la foto sigue visible tras forzar el cierre de la app |
| H4-GEO | Permisos y estados de geolocalización (aceptado, denegado y ubicación desactivada). | APP-07 | Aprobado en los tres estados |
| H4-REST | Consulta REST del tipo de cambio sin bloquear el hilo principal. | APP-08 | Aprobado en línea; sin conexión no verificado |
| H4-INTENT | Apertura de URI HTTPS con `ACTION_VIEW`. | APP-09 | Aprobado |
| H5-DEPLOY | Publicación de reglas de Firestore en AcerosWecorp antes de vencer el modo de prueba. | FIREBASE-01 | Verificado en la consola de Firebase el 8-12-2026 (reglas por rol publicadas ese día a las 3:29 p.m., sin fecha de vencimiento). Sin captura en el repositorio. |
| H5-STORAGE | Reglas de Firebase Storage por UID y rol, para fotos de usuario y acceso administrador. | FIREBASE-02 | No aplica: la app guarda las fotos en el dispositivo y no usa Firebase Storage |

## Casos manuales de aplicación

| ID | Preparación y pasos | Resultado esperado | Estado / evidencia |
| --- | --- | --- | --- |
| APP-01 | Registrar una cuenta nueva con datos válidos. Revisar Authentication y `perfiles/{uid}`. | Usuario autenticado; perfil con el mismo UID, rol `vendedor` y `activo: true`; abre Menú Ventas. | No verificado |
| APP-02 | Iniciar sesión con una cuenta vendedora y otra administradora. | Cada cuenta abre el menú que corresponde al campo `rol` de su perfil. | Aprobado 08-12-2026; `A2-guardada.png`, `B1-0-menu-admin.png` (el inicio de sesión lo hizo una persona del equipo) |
| APP-03 | Iniciar sesión con contraseña incorrecta y probar correo inválido. | Se muestra el error esperado y no se abre ningún menú. | No verificado |
| APP-04 | Cerrar sesión y volver a abrir la app con una sesión válida. | Cierre vuelve al login y limpia el historial; sesión activa abre el menú al iniciar. | No verificado el cierre de sesión; la sesión activa se mantuvo tras forzar el cierre (08-12-2026, `A4-persistencia.png`) |
| UI-01 | Abrir cada pantalla de la app y comparar con el canvas de diseño del equipo. | No hay pantallas fuera de la guía visual; navegación y controles siguen operativos. | No verificado; capturas parciales en `evidencia/` |
| APP-05 | Probar consulta y escritura de productos/cotizaciones desde la app. | Listados y cambios persisten; vendedor solo ve sus cotizaciones. | Parcial 08-12-2026: creación y consulta aprobadas (`A3-lista.png`, `B3-folio.png`); escritura de productos y aislamiento entre vendedores no verificados |
| APP-06 | Tomar una foto desde la app y comprobar que se conserva. | La foto queda visible y persiste al reabrir; si se cancela la cámara, se informa y se puede guardar igual. | Aprobado 08-12-2026; `A2-foto.png`, `A4-persistencia.png`, `A7-3a-camara-sin-foto.png` |
| APP-07 | Probar ubicación con permiso aceptado, denegado y servicio sin ubicación. | Cada estado se maneja sin bloqueo ni cierre inesperado. | Aprobado 08-12-2026 (aceptado, denegado, servicio apagado); `A2-ubicacion.png`, `A7-1b-permiso-denegado.png`, `A7-2a-ubicacion-apagada.png` |
| APP-08 | Consultar `rates.CLP` en línea y sin conexión. | Se muestra el valor recibido; la interfaz no se bloquea y el fallo se informa. | Parcial 08-12-2026: en línea aprobado (`X1-tipo-de-cambio.png`); sin conexión no verificado |
| APP-09 | Abrir el enlace HTTPS configurado. | Android ofrece o abre una aplicación compatible mediante `ACTION_VIEW`. | Aprobado 08-12-2026; `X4-enlace-navegador.png` |
| A1 | Vendedor: Nueva cotización, elegir producto y cantidad. | El nombre del producto se lee y el total cambia. | Aprobado 08-12-2026; `A1-selector.png`, `A1-lista.png`, `A1-antes.png` |
| A2 | Cliente, cantidad 2, foto y ubicación; guardar. | La cotización se guarda con foto y coordenadas. | Aprobado 08-12-2026; `A2-foto.png`, `A2-ubicacion.png`, `A2-guardada.png` |
| A3 | Mis cotizaciones, filtro Pendiente, abrir el detalle. | Muestra notas, foto y coordenadas. | Aprobado 08-12-2026; `A3-lista.png`, `A3-detalle.png` |
| A4 | Forzar el cierre de la app, abrirla y revisar el detalle. | La foto sigue visible. | Aprobado 08-12-2026; `A4-persistencia.png` |
| A5 | Nueva cotización, Inicio, Atrás. | La app se cierra. | Aprobado 08-12-2026; `A5-1-nueva-cotizacion.png`, `A5-2-inicio.png`, `A5-3-salida.txt` |
| A6 | Inventario del vendedor, abrir el selector de categoría. | Las categorías se leen y filtran. | Aprobado 08-12-2026; `A6-categorias.png`, `A6-planchas.png` |
| A7 | Guardar sin permiso de ubicación, con ubicación apagada y cerrando la cámara sin foto. | Se informa cada caso y la cotización se guarda. | Aprobado 08-12-2026; `A7-1c-guardada-sin-permiso.png`, `A7-2b-guardada-ubicacion-apagada.png`, `A7-3b-guardada-sin-foto.png`, `A7-4-lista-final.png` |
| A8 | **Prueba entre dispositivos:** en el dispositivo A, guardar una cotización QA con foto usando una cuenta vendedora autorizada; en el dispositivo B, iniciar sesión con la misma cuenta y abrir ese mismo folio. | Si la foto local del dispositivo A no existe en B, mostrar “Foto no disponible en este dispositivo”; si hay coordenadas guardadas, deben seguir visibles. | **Preparación hecha 09-12-2026; resultado entre dispositivos pendiente.** Se creó `COT-YCIKPX` (`qaed0812`) en el SM-S741B; la foto se ve en ese teléfono, aunque la imagen capturada quedó oscura. Bryan debe abrir el folio con la misma cuenta vendedora (una cuenta vendedora nueva no tendrá acceso), confirmar el mensaje y enviar una captura para guardarla en `docs/evidencia/`. Las coordenadas que aparecen en el detalle no se volvieron a solicitar en esta ejecución y no se consideran verificadas. No marcar aprobado hasta observar el mensaje en el segundo dispositivo. |
| B1 | Administrador: alternar Cotizaciones e Inventario. | No sale de las pantallas de administrador. | Aprobado 08-12-2026; `B1-1-cotizaciones.png`, `B1-4-inventario.png`, `B1-pila.txt` |
| B2 | Editar un producto, escribir `12.500` en el precio y abrir Eliminar sin confirmar. | El precio no acepta puntos; aparece Eliminar; el producto no cambia. | Aprobado 08-12-2026; `B2-2-precio-sin-punto.png`, `B2-4-confirmacion-sin-confirmar.png`, `B2-5-producto-intacto.png` |
| B3 | Buscar una cotización por folio `COT-`. | La lista muestra solo esa cotización. | Aprobado 08-12-2026; `B3-folio.png` |
| B4 | Reportes: TOMAR Y GUARDAR FOTO y OBTENER UBICACIÓN. | Se muestran la foto guardada y las coordenadas. | Aprobado 08-12-2026; `B4-1-foto.png`, `B4-2-ubicacion.png`. La foto de B4 la tomó el usuario en el teléfono. |

## Casos automatizados de reglas

Los casos `FW-01` a `FW-10` se encuentran en `tests/firestore.rules.test.cjs`. Los casos `ST-01` a `ST-04` se encuentran en `tests/storage.rules.test.cjs`. Ambos grupos verifican accesos permitidos y denegados usando emuladores locales; no publican reglas en el proyecto real. El 08-12-2026 se ejecutaron solo los casos `FW` (10/10 aprobados).

| ID | Permitido | Denegado |
| --- | --- | --- |
| FW-01 | Vendedor lee su perfil | Lee perfil de otro vendedor |
| FW-02 | Vendedor crea su propio perfil con rol `vendedor` | Crea perfil propio con rol `administrador` |
| FW-03 | — | Vendedor cambia su rol o elimina su perfil |
| FW-04 | Administrador lee y actualiza perfiles | — |
| FW-05 | Vendedor/administrador leen productos; administrador crea, actualiza y elimina | Vendedor modifica productos |
| FW-06 | Vendedor lee su cotización | Lee cotización ajena o lista la colección sin filtro de propietario |
| FW-07 | Vendedor crea cotización con su UID | Crea cotización atribuyéndola a otro vendedor |
| FW-08 | Vendedor actualiza su cotización conservando `vendedorUid` | Cambia `vendedorUid` |
| FW-09 | Administrador consulta, crea, actualiza y elimina cotizaciones | — |
| FW-10 | — | Usuario anónimo lee perfiles, productos o cotizaciones |

| ID | Permitido | Denegado |
| --- | --- | --- |
| ST-01 | Usuario autenticado sube, lee y elimina sus propias fotos JPEG | — |
| ST-02 | — | Vendedor accede a la ruta de fotos de otro usuario |
| ST-03 | — | Usuario anónimo sube fotos; usuario autenticado sube contenido que no es imagen |
| ST-04 | Administrador activo consulta fotos de vendedores | — |
