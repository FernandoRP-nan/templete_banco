# Uno Bank

App Android de estudio para repasar una arquitectura bancaria sencilla pero completa.

## Qué incluye

- `MVVM + Clean Architecture`
- `Jetpack Compose`
- `Hilt`
- `Retrofit + OkHttp`
- `Room + Paging 3`
- `DataStore + Android Keystore`
- `JWT demo + refresh token`
- `networkSecurityConfig`
- `R8` habilitado en `release`
- `FLAG_SECURE` para bloquear screenshots
- fake backend local mediante un `OkHttp Interceptor`

## Credenciales demo

- Correo: `demo@unobank.com`
- Contraseña: `Bank123!`

## Estructura

- `core/`: diseño, DI, seguridad, navegación, telemetría, DB
- `feature/auth/`: login y bootstrap de sesión
- `feature/dashboard/`: resumen de cuenta
- `feature/movements/`: listado paginado, detalle y caché offline
- `feature/security/`: resumen didáctico de controles de seguridad

## Notas

- `certificate pinning` está preparado en `NetworkModule`, pero requiere un host y pin reales.
- La firma `release` usa `keystore.properties` si existe; si no, la muestra compila con firma de debug.
