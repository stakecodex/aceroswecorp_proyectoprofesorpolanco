# Aceros We-Corp

Aplicación Android de cotizaciones e inventario para una barraca de acero, desarrollada para el Taller de Nuevas Tecnologías. Está escrita en Kotlin con vistas XML y usa Firebase Authentication y Cloud Firestore.

## Requisitos

- Android Studio compatible con Android Gradle Plugin 9.4.1.
- SDK de Android 37 (`compileSdk` y `targetSdk`).
- JDK 25 para Gradle, según `gradle/gradle-daemon-jvm.properties`. Gradle 9.6.0 se descarga con el wrapper.
- Un teléfono o emulador con **Android 8.0 (API 26) o superior**.
- El archivo `app/google-services.json`.

## Archivo de Firebase

`app/google-services.json` **no está en el repositorio**: se entrega por separado. Cópielo en la carpeta `app/` antes de compilar. Sin ese archivo la compilación falla.

## Abrir y compilar

1. En Android Studio, **Open** y elegir la carpeta del proyecto.
2. Copiar `google-services.json` en `app/` y esperar la sincronización de Gradle.
3. Ejecutar con **Run**, o compilar desde una terminal:

```powershell
.\gradlew.bat assembleDebug
```

En Linux o macOS: `sh gradlew assembleDebug`. El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.

## Instalar el APK

El APK de entrega (`AcerosWeCorp.apk`) está firmado con la clave de depuración.

- **Desde el teléfono:** copiar el archivo, abrirlo y permitir la instalación desde esa fuente.
- **Con USB:** activar la depuración USB y ejecutar `adb install -r AcerosWeCorp.apk`.

Si ya hay instalada una versión firmada con otra clave, hay que desinstalarla antes. Al desinstalar se pierden las fotos guardadas en el teléfono.

## Roles

| Rol | Cómo se obtiene | Qué puede hacer |
| --- | --- | --- |
| Vendedor | Con **Crear cuenta** en la pantalla de login | Crear cotizaciones con foto y ubicación opcionales, ver las propias, editar sus notas y consultar el inventario |
| Administrador | Lo asigna la empresa: campo `rol` con valor `administrador` en `perfiles/{uid}` de Firestore | Ver todas las cotizaciones, cambiar su estado y eliminarlas, crear, editar y eliminar productos, y usar la pantalla de ventas |

Las reglas de acceso por rol están en [`firestore.rules`](./firestore.rules). Las pantallas de Clientes y Usuarios solo avisan que estarán disponibles próximamente.

## Datos del dispositivo

- La ubicación es opcional: sin permiso o con la ubicación apagada, la cotización se guarda igual.
- Las fotos se guardan en el almacenamiento privado de la aplicación y **solo se ven en el teléfono que las tomó**.

## Pruebas

```powershell
.\gradlew.bat testDebugUnitTest
```

Para las reglas de Firestore se necesita Node.js 20 o superior y Firebase CLI 15:

```powershell
npm ci
npm run test:rules
```

## Documentación

- [Registro de pruebas y matriz de trazabilidad](./docs/REGISTRO_PRUEBAS_Y_MATRIZ_TRAZABILIDAD.md)
- [Estado del proyecto y pendientes](./docs/ESTADO_Y_PENDIENTES.md)
