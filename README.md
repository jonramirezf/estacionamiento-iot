# ParkControl | Estacionamiento inteligente IoT

Aplicación Android desarrollada en Kotlin y Jetpack Compose para administrar plazas de estacionamiento, consultar su ocupación y controlar una barrera de acceso mediante una arquitectura IoT simulada.

Proyecto académico — INACAP · IoT (TI3V42) · Evaluación 2 · Caso 5.

## Funcionalidades

- Inicio de sesión de administrador con verificación SHA-256.
- Panel de capacidad, disponibilidad y ocupación por nivel.
- Mapa interactivo con plazas libres, ocupadas y sin datos.
- CRUD de plazas: registro, consulta, edición y eliminación con validaciones.
- Persistencia local de plazas y bitácora mediante SharedPreferences.
- Control de barrera con confirmaciones ACK.
- Solicitud de permisos Bluetooth en tiempo de ejecución.
- Protocolo de mensajes con checksum XOR y validación de respuestas.
- Timeout, reconexión automática y modo degradado.
- Diagnóstico técnico para simular fallos y mensajes inválidos.
- Pronóstico meteorológico real mediante Open-Meteo, con aviso para plazas descubiertas.

## Demostración

El sistema funciona en **Modo Demo**: los sensores, el microcontrolador, la barrera y el transporte IoT son simulados en Kotlin. La interfaz, el almacenamiento, las validaciones, los permisos Android y la consulta meteorológica son reales.

<!-- Agregar aquí el enlace al video cuando esté publicado. -->

## Tecnologías

| Tecnología | Uso |
| --- | --- |
| Kotlin | Lógica de aplicación |
| Jetpack Compose / Material 3 | Interfaz de usuario |
| Android Studio / Gradle | Desarrollo y compilación |
| Kotlin Coroutines | Operaciones asíncronas y tiempos de espera |
| SharedPreferences | Persistencia local |
| Open-Meteo / HTTPS / JSON | Información meteorológica |
| SHA-256 | Verificación de contraseña de demostración |
| XOR | Detección de errores en mensajes IoT |
| Git / GitHub | Control de versiones |

## Arquitectura

```mermaid
flowchart TD
    UI[Pantallas Compose] --> C[ControladorSistema]
    C <--> E[EstadoSistema]
    C <--> P[Protocolo XOR]
    P <--> S[SimuladorConexion]
    UI --> A[Almacen]
    A --> SP[SharedPreferences]
    C --> B[Bitacora]
    B --> SP
    UI --> M[Servicio meteorológico]
    M --> O[Open-Meteo HTTPS]
```

## Pantallas

| Pantalla | Función |
| --- | --- |
| Login | Acceso de administrador |
| Inicio | Resumen de plazas y pronóstico meteorológico |
| Mapa | Visualización y consulta de ocupación |
| Acceso | Conexión y control de barrera |
| Más | Administración, diagnóstico, bitácora y cierre de sesión |
| Gestión de plazas | CRUD con validación de campos |
| Diagnóstico técnico | Pruebas de comunicación e integridad |
| Bitácora | Historial de eventos con fecha y hora |

## Protocolo IoT

Formato: `$TIPO,campos*CC`, donde `CC` representa el checksum XOR del cuerpo del mensaje en dos dígitos hexadecimales.

| Orden (cuerpo) | Respuesta (cuerpo) |
| --- | --- |
| `CMD,BARRERA,UP` | `ACK,BARRERA,UP` |
| `CMD,BARRERA,DOWN` | `ACK,BARRERA,DOWN` |
| `GET,OCC` | `DAT,OCC,0` o `DAT,OCC,1` |

El controlador valida la integridad, el contenido y la correspondencia de la respuesta con la orden. La lectura de ocupación simulada se asigna localmente a la plaza seleccionada.

## Seguridad y disponibilidad

- Verificación de contraseña mediante hash SHA-256.
- Validación de campos, checksum y valores de ocupación (0 o 1).
- Permisos Bluetooth solicitados al usuario y registro de aceptación o rechazo.
- Timeout de aproximadamente 3 segundos y hasta 3 reintentos de conexión.
- Cierre seguro de la barrera simulada ante pérdida de comunicación.
- Modo degradado: las órdenes IoT se deshabilitan, pero la navegación y las funciones locales permanecen disponibles.
- Registro persistente de eventos y errores.

SHA-256 simple y XOR se emplean con fines académicos: no sustituyen un algoritmo especializado de almacenamiento de contraseñas ni autenticación criptográfica de mensajes. La barrera y la comunicación física no se prueban en esta aplicación.

## Integración meteorológica

Open-Meteo proporciona la probabilidad máxima diaria de precipitación para Santiago de Chile. La aplicación interpreta el JSON, valida el porcentaje, permite actualizar el pronóstico y muestra una advertencia desde el 50 % para plazas descubiertas. Si falla internet, indica que la información no está disponible sin detener el resto del sistema.

## Ejecutar localmente

Requisitos: Android Studio, SDK Android y un emulador o dispositivo compatible. El entorno de prueba utilizado fue Pixel 4, API 36.

```bash
git clone https://github.com/jonramirezf/estacionamiento-iot.git
cd estacionamiento-iot
./gradlew assembleDebug
```

Abrir el proyecto en Android Studio y ejecutar la configuración `app`.

APK de depuración: `app/build/outputs/apk/debug/app-debug.apk`.

Credenciales exclusivamente de demostración: `admin` / `1234`.

## Pruebas y estado

Se han verificado la conexión simulada, apertura/cierre de barrera, permisos Bluetooth aceptados y rechazados, timeout con recuperación en el tercer intento, rechazo de mensajes corruptos y ocupación inválida, modo degradado manual, bitácora persistente y consulta meteorológica con manejo de ausencia de internet.

Pendientes de verificación final: persistencia completa del CRUD tras reinicio, normalización de códigos equivalentes (A01/A-01), rechazo de contraseña incorrecta, recuperación meteorológica tras restablecer internet y demostración integral. El agotamiento de los tres reintentos está implementado y revisado en código, pero no probado específicamente en ejecución.

## Alcance

Prototipo académico Android. No requiere backend ni dispositivos IoT físicos para ejecutar el modo simulado. No se presenta como sistema listo para producción.
