# SakuGizi Android Frontend

Jetpack Compose Android app for SakuGizi using MVVM, repositories, Retrofit, Navigation Compose, and the Express + Prisma backend in `../Backend`.

## Project structure

- `views/` contains the Compose screens, shared UI components, illustrations, formatting helpers, and Navigation Compose graph (`SakuGiziApp`).
- `navigation/` defines the serializable, type-safe screen destinations (`Destinations.kt`).
- `viewmodels/` contains one ViewModel per feature (`AuthViewModel`, `CalculatorViewModel`, `HomeTrackerViewModel`, `FridgeViewModel`, `PlannerViewModel`, `ProfileViewModel`), initialized in `SakuGiziApp` directly under `AppViewModel`. Logout and HTTP 401 session expiry explicitly clear authenticated feature state and cancel pending requests. `AppViewModel` owns the access token, session version, onboarding flag, and optional display name persisted in app-private `SharedPreferences` (`auth_session`).
- Each feature exposes an immutable UI-state object through a read-only `uiState` flow. `RequestViewModel` shares request execution, stale-response guarding, HTTP 401 expiry handling, and a separate `requestState` flow (`RequestUiState`).
- `models/` contains the API request and response DTOs matching the SakuGizi ERD and Backend OpenAPI contract.
- `services/` defines Retrofit endpoints (`ApiClient`, `AuthService`, `ReferenceService`, `CalculatorService`, `ProfileService`, `FridgeService`, `MealService`, `PlannerService`).
- `repositories/` wraps Retrofit services and supplies `Bearer <token>` headers to the ViewModels.
- `ui/theme/` defines the SakuGizi Material 3 color palette, typography, and theme.

## Run

1. Set up and run the backend as described in `../Backend/docs/api.md` (PostgreSQL, Prisma migrations, seed, and `pnpm dev`).
2. Open `Frontend/` in Android Studio and run the debug app on an Android emulator. The default API address is `http://10.0.2.2:3000/`, which reaches the host development server from the Android emulator.
3. Guest mode opens **Kalkulator Gizi** directly (using public `/units`, `/meal-slots`, `/ingredients`, `/recipes`, and `/calculator/*` endpoints). Logging meals or opening **Beranda**, **Rencana**, **Kulkas**, or **Profil** prompts login/registration.

For a physical device on the same LAN, pass `apiBaseUrl` with a trailing slash:

```sh
./gradlew :app:assembleDebug -PapiBaseUrl=http://192.168.1.10:3000/
```

Run local unit tests (API contract tests + ViewModel tests):

```sh
./gradlew :app:testDebugUnitTest
```
