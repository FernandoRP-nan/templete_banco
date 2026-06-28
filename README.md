# Uno Bank — Plantilla Android bancaria

Plantilla de app bancaria móvil en **Kotlin** y **Jetpack Compose**, pensada como base reutilizable para proyectos fintech. Incluye autenticación, dashboard, movimientos paginados, centro de seguridad y un **backend simulado** integrado para desarrollo sin servidor real.

> Proyecto colaborativo. Repositorio original: [Marco-Antonio-AH/templete_banco](https://github.com/Marco-Antonio-AH/templete_banco). Copia de referencia mantenida por [FernandoRP-nan](https://github.com/FernandoRP-nan).

## Características

- **Auth** — login, refresh token, sesión persistente (DataStore) y bootstrap al iniciar.
- **Dashboard** — resumen de cuenta (saldo, ingresos/egresos del mes).
- **Movimientos** — listado paginado con **Paging 3 + RemoteMediator** y detalle por operación.
- **Seguridad** — biometría, bloqueo de app, overlay de gate y pantalla de centro de seguridad.
- **Backend demo** — interceptor OkHttp con motor fake (`FakeBankEngine`); no requiere API externa.
- **Observabilidad** — correlación de requests, tracker de rendimiento y reporter de crashes.

## Stack

| Área | Tecnología |
|------|------------|
| UI | Jetpack Compose, Material 3, Navigation Compose |
| Arquitectura | Clean Architecture por feature, MVVM, Use Cases |
| DI | Hilt + KSP |
| Red | Retrofit, OkHttp, Gson |
| Local | Room, DataStore Preferences |
| Seguridad | BiometricPrompt, cifrado de sesión |
| Tests | JUnit, Mockito, Turbine, coroutines-test |

## Ramas

| Rama | Descripción |
|------|-------------|
| `banca` | Rama principal de desarrollo (default) |
| `main` | Línea base alternativa |

## Arquitectura

```
app/
└── feature/
    ├── auth/        → login, startup, sesión
    ├── dashboard/   → resumen de cuenta
    ├── movements/   → listado paginado + detalle
    └── security/    → biometría y controles
└── core/
    ├── network/     → Retrofit, fake backend
    ├── security/    → tokens, interceptors, biometría
    ├── database/    → Room
    ├── navigation/  → NavHost
    └── designsystem/→ tema Uno Bank
```

Cada feature sigue capas **presentation → domain → data** con repositorios e inyección Hilt.

## Requisitos

- Android Studio Ladybug o superior
- JDK 17
- Android SDK 35 (compileSdk)
- minSdk 24

## Ejecución

```bash
git clone https://github.com/FernandoRP-nan/templete_banco.git
cd templete_banco
git checkout banca
./gradlew assembleDebug
```

Instala el APK debug en emulador o dispositivo. El variant **debug** usa `USE_FAKE_BACKEND=true` apuntando a `fake-bank.local` (resuelto en memoria por el interceptor).

### Credenciales demo

| Campo | Valor |
|-------|--------|
| Correo | `demo@unobank.com` |
| Contraseña | `Bank123!` |

La pantalla de login muestra estas credenciales en builds debug.

## Variants

| Variant | Uso |
|---------|-----|
| `debug` | Desarrollo con backend simulado |
| `staging` | Pruebas intermedias |
| `release` | Minify + shrink; requiere `keystore.properties` opcional |

Ejemplo de `keystore.properties` (no commitear):

```properties
storeFile=../release.keystore
storePassword=***
keyAlias=***
keyPassword=***
```

## Tests

```bash
./gradlew testDebugUnitTest
```

Incluye pruebas de `LoginViewModel` con `MainDispatcherRule` y Turbine.

## Colaboradores

- **Marco Antonio** — [Marco-Antonio-AH](https://github.com/Marco-Antonio-AH)
- **Fernando Rodríguez Prianti** — documentación y copia de referencia

## Licencia

Uso educativo y como plantilla de referencia. Consultar a los autores antes de uso comercial.
