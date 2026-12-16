# SakuGizi Android Frontend

Jetpack Compose Android app for SakuGizi using MVVM, repositories, Retrofit, Navigation Compose, and the Express + Prisma backend in `../Backend`.

## Project structure

- `ui/` contains the app shell (`SakuGiziApp`), shared UI formatters/types (`SakuFormatters`), and three subfolders:
  - `ui/screen/` contains all 16 Compose screens (`SplashScreen`, `OnboardingScreen`, `AuthScreen`, `HomeTrackerScreen`, `CalculatorScreen`, `NutritionResultScreen`, `PlannerScreen`, `PlannerSetupScreen`, `FridgeScreen`, `AddFridgeItemScreen`, `ProfileHubScreen`, `BudgetSettingsScreen`, `BodyBmrScreen`, `ActivityTdeeScreen`, `GoalTargetScreen`, `EditAccountScreen`).
  - `ui/widget/` organizes reusable UI widgets into `general/` (`BottomNavigationBar`, buttons, inputs, cards/headers, bottom sheets, illustrations, `RequestStatus`) and feature folders (`auth/`, `calculator/`, `fridge/`, `hometracker/`, `planner/`, `profile/`).
  - `ui/theme/` defines the SakuGizi Material 3 color palette, typography, and theme.
- `navigation/` defines the `@Serializable` type-safe routes and route helpers (`Routes.kt`) and the centralized Navigation Compose graph with nested `AuthGraph` and per-feature `NavGraphBuilder` extensions (`AppNavHost.kt`).
- `viewmodels/` contains one ViewModel per feature (`AuthViewModel`, `CalculatorViewModel`, `HomeTrackerViewModel`, `FridgeViewModel`, `PlannerViewModel`, `ProfileViewModel`), initialized in `SakuGiziApp` directly under `AppViewModel`. Logout and HTTP 401 session expiry explicitly clear authenticated feature state and cancel pending requests. `AppViewModel` owns the access token, session version, onboarding flag, and optional display name persisted in app-private `SharedPreferences` (`auth_session`).
- Each feature exposes an immutable UI-state object through a read-only `uiState` flow. `RequestViewModel` shares request execution, stale-response guarding, HTTP 401 expiry handling, and a separate `requestState` flow (`RequestUiState`).
- `models/` contains the app domain models (`AuthModels`, `UserModels`, `ReferenceModels`, `CalculatorModels`, `FridgeModels`, `MealHistoryModels`, `MealPlanModels`) and nutrition/date helpers (`SakuHelpers`) used across ViewModels and Screens.
- `dtos/` contains the Retrofit/Gson API request and response DTOs matching the SakuGizi ERD and Backend OpenAPI contract.
- `services/` defines Retrofit endpoints (`ApiClient`, `AuthService`, `ReferenceService`, `CalculatorService`, `ProfileService`, `FridgeService`, `MealService`, `PlannerService`) operating on `dtos/`.
- `repositories/` wraps Retrofit services, supplies `Bearer <token>` headers, and maps between `dtos/` and `models/` via `Mappers.kt`.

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
