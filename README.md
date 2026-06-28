# Uno Bank — App bancaria Android

App móvil fintech en **Kotlin** y **Jetpack Compose**: autenticación, dashboard, movimientos paginados, centro de seguridad y **backend simulado** para desarrollo sin servidor real.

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

- [Fernando Rodríguez Prianti](https://github.com/FernandoRP-nan)
- [Marco Antonio](https://github.com/Marco-Antonio-AH)

## Licencia

Uso educativo y como base de referencia. Consultar a los autores antes de uso comercial.
