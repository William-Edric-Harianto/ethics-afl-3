# SakuGizi Seed Data & Edge-Case Evaluation Notes

Reference guide for all 13 CSV datasets in `ALP/ethics-afl-3/Data` and the matching seed in `Backend/prisma/seed.ts`.
All timestamps and active meal logs/plans are anchored around **`2026-12-15`**.

---

## 1. CSV Files & PostgreSQL Import Order

If importing CSVs manually into PostgreSQL (`\copy` / `COPY ... CSV HEADER`), follow parent-before-child order so foreign keys succeed:

| Order | Table | CSV File | Rows |
| ---: | --- | --- | ---: |
| 1 | `unit` | `unit.csv` | 2 |
| 2 | `meal_slot` | `meal_slot.csv` | 4 |
| 3 | `ingredient` | `ingredient.csv` | 1,053 |
| 4 | `recipe` | `recipe.csv` | 1,053 |
| 5 | `custom_meal` | `custom_meal.csv` | 12 |
| 6 | `recipe_ingredient` | `recipe_ingredient.csv` | 4,287 |
| 7 | `user` | `user.csv` | 10 |
| 8 | `body_calibration` | `body_calibration.csv` | 12 |
| 9 | `fridge_item` | `fridge_item.csv` | 54 |
| 10 | `fridge` | `fridge.csv` | 54 |
| 11 | `meal_plan` | `meal_plan.csv` | 14 |
| 12 | `planned_meal` | `planned_meal.csv` | 66 |
| 13 | `meal_history` | `meal_history.csv` | 128 |

To seed via Prisma (idempotent via `skipDuplicates: true`):

```sh
cd Backend
pnpm prisma:seed
```

---

## 2. Seeded Test Accounts

Plaintext (unhashed) passwords for reference are also stored in `unhashed/user.csv` (use the hashed `user.csv` at the root of `Data/` for PostgreSQL imports).

| Username | Password | Budget (Rp/day) | User ID | Primary Purpose |
| --- | --- | ---: | --- | --- |
| `nadia_putri` | `SakuGizi123!` | `50,000.00` | `190eedb0-aee1-4792-870f-d8477900e949` | Golden path, multi-calibration history, all 3 planner horizons, UTC midnight boundaries, gap days |
| `budi_santoso` | `BudiHemat2026!` | `15,000.00` | `028762f8-ce07-4b9a-9687-7bc55d0a495e` | Tight budget vs high calorie goal, over-budget & over-calorie day, `0.15` scaling floor, insufficient fridge stock |
| `siti_rahayu` | `SitiSehat88` | `35,000.00` | `5a72d070-de27-4f8f-916f-8270f2a315d1` | `800`/`1200` kcal floor clamps, non-50 calibration offset (`-213`), multi-row FIFO fridge stock, 0-kcal drinks |
| `dimas_fit99` | `DimasBulk2026!` | `250,000.00` | `6ddd6a6d-33bc-4e7f-80ea-49d87e9bca3b` | Athlete high-volume numbers, English `"gain muscle"`, `>Rp1jt` fridge valuation, max 7-day plan, multi-entry slots |
| `eka` | `EkaBaru01` | `0.00` | `6333eb10-8d15-460f-a362-351daf4125ca` | Cold-start empty user, min 3-char username, `null` calibration, `1800` kcal fallback, empty states everywhere |
| `rini_wulandari` | `RiniNoBudget99` | `0.00` | `1307175c-e2b7-4ca7-baf7-12d376ae4774` | Active user with `Rp0` budget, English `"lose weight"`, exact depletion to `0`, fractional quantities, 0-ingredient draft recipe |
| `hendra_legacy` | `LegacyPass2026` | `45,000.00` | `abcaf846-63b2-41bb-b9b5-7b5b5d228658` | Legacy raw bcrypt hash upgrade on login, deleted-source `meal_history` (`NULL`/`NULL`), custom-meal isolation & orphan |
| `ayu_kusuma_long_username_test_2026` | `SakuGizi_LongPassword_Over72Bytes_Test_Case_2026_Nutrisi_Sehat_Hemat_Banget_123456789!` | `99,999,999.99` | `1ef6fb6c-d2dd-4c86-a347-1a99effce806` | 34-char username, 86-byte password (`>72` bytes), max `DECIMAL(10,2)` budget, custom `targetGoal`, dual-unit fridge, completed past & future plans |
| `pak_darmawan_100` | `BatasEkstrem99!` | `0.01` | `8a834f2a-8085-40a5-a549-e068d8f653fe` | Min/max validation boundaries (`18`–`100` yr, `100`–`240` cm, `1.0`–`2.5` activity, `0.1` & `100000` qty, `Rp0.01` budget, `10113` goal > `10000`) |
| `fajar_prakoso` | `FajarRutin2026!` | `65,000.00` | `0fd13269-6ab5-468f-824e-625c46cd55d3` | Non-preset activity (`1.45`), duplicate horizon plan ordering, single-missing-ingredient detection, 14-day consecutive streak |

---

## 3. Reference & Catalog Edge Cases

### Meal Slots (`meal_slot.csv`)
- `Sarapan`: `2ebc71a8-6c24-4f93-9071-45058c893d52`
- `Makan Siang`: `f6119760-d090-424e-99b6-3c024f9d08f6`
- `Makan Malam`: `4dda4a7f-b48f-41dc-8486-c268e0c111db`
- `Camilan`: `931a200a-eb43-47b4-b933-f6476df557d8`

### Added Edge-Case Ingredients (`ingredient.csv`)
| Name | ID | Specs | What It Tests |
| --- | --- | --- | --- |
| `Air Putih Isi Ulang` | `b83f07db-bf66-40f6-ba08-2acfb3ff704b` | `Rp0`, `0 kcal`, `0/0/0` macros, `250 ml`, `image_path: null` | Division-by-zero safety in `calculateMacroEnergyShare`, `Math.max(1, ...)` guards in `computeMealPlanFactor`, `Rp0` price badge hiding in `NutritionResultView`, `null` image fallback |
| `Teh Tawar Hangat` | `39b44bc1-024f-49d2-8991-8a69ed732155` | `Rp2,000`, `0 kcal`, `0/0/0` macros, `250 ml`, `image_path: null` | Paid item with `0 kcal` and `0%` macro shares |
| `Yogurt Plain Kental` | `3215e4d9-db85-43a1-b91a-51d066dc322d` | `Rp7,500`, `65 kcal`, `grams = 100` **AND** `milliliters = 100` | Dual-unit ingredient compatible with both `gram` and `militer` in `isUnitCompatibleWithIngredient`, Calculator, and Fridge |

### Added Edge-Case Recipes (`recipe.csv`)
| Name | ID | Ingredients | What It Tests |
| --- | --- | --- | --- |
| `Smoothie Yogurt Pisang` | `c82ad500-0744-4b86-b30f-64a2f20628fd` | `Yogurt Plain Kental` 150 ml + `Pisang` 100 g + `Madu murni` 15 ml | Mixed `g + ml` quantity display and dual-unit matching |
| `Air Putih Isi Ulang` | `71d1c69e-5b8a-44ef-a258-86b9c3f35659` | `Air Putih Isi Ulang` 250 ml (`image_path: null`) | 0-kcal, Rp0 single-ingredient prepared dish (`isPreparedDish` detection in Fridge/Calculator) |
| `Menu Diet Kosong (Draft)` | `a250d3a7-7761-4b61-a077-bb42b9a7f361` | **0 ingredients** (`image_path: null`) | Excluded by `POST /meal-plans/generate`; `POST /calculator/recipe` with `targetQuantity` returns `400 Recipe has no base ingredient quantities to scale`; safe `0 kcal` rendering in catalog & Planner |

### Notable Custom Meals (`custom_meal.csv`)
- `59de3514-0eba-4d74-a3ce-9f76790afe77` (`Racikan Draft Belum Dicatat`): **Unlinked orphan** (not referenced by any `meal_history`). Hidden from every user's `GET /custom-meals` list, yet accessible by ID (`GET /custom-meals/:id`) because it has no other owner.
- `73eddb6a-bc42-4f12-bf8d-b35fee19e9e2` (`Roti Gandum Alpukat Telur`): Owned by `hendra_legacy` via `meal_history`. Any other user attempting `GET/PATCH/DELETE /custom-meals/:id` or logging it via `POST /meal-history` must receive `404`.

---

## 4. Per-User Evaluation Checklist

### 1. `nadia_putri` — Full-Feature Baseline & Time Boundaries
- **Body Calibration**: Has 3 rows (`2026-10-15`, `2026-11-15`, `2026-12-10`). Verify `GET /users/me` and `GET /body-calibrations/latest` return the newest row (`57.5 kg`, `bmrEstimate: 1299`, `tdeeEstimate: 2013`, `tdeeActual: 2063`, `+50` calibration, `Pertahankan Berat Badan`).
- **Fridge**: 10 items including raw ingredients (`gram` & `militer`), dual-unit `Yogurt Plain Kental`, and prepared dishes (`Ayam Bakar Madu`, `Susu Rendah Lemak`). Check `"Semua"` / `"Bahan Mentah"` / `"Makanan Jadi"` filter chips in `FridgeView`.
- **Planner**: Has plans across all 3 tabs (`1 Kali Makan`, `1 Hari`, `Beberapa Hari` 3 days).
  - In `1 Hari`: `Sarapan` is already `is_eaten = true` — verify `PATCH` (swap/scaling) and `POST .../eat` return `409`; `Makan Siang` has `"✓ Bahan di Kulkas"`; `Makan Malam` shows missing ingredients.
- **Meal History & Summary Boundaries** (query date `2026-12-15`):
  - **Daily**: Must include `2026-12-15T00:00:00.000Z` through `2026-12-15T23:59:59.000Z` (5 entries) and **exclude** `2026-12-14T23:59:59.999Z`.
  - **Weekly** (`2026-12-09`–`2026-12-15`): `2026-12-11` is an intentional 0-meal gap day (verify bar height = 0 and averages divide by 7).
  - **Monthly** (`2026-11-16`–`2026-12-15`): Must include `2026-11-16T00:00:00.000Z` (3 meals) and **exclude** `2026-11-15T23:59:59.999Z`, `2026-11-14`, `2026-11-12`.

### 2. `budi_santoso` — Tight Budget & Overflow Behavior
- **Over-Budget / Over-Calorie**: Daily budget is `Rp15,000`, target is `3,326 kcal` (`tdeeActual: 3026`, `+300` surplus). Today (`2026-12-15`) has `~4,446 kcal` and `~Rp67,270` spent.
  - Check `HomeTrackerView`: calorie ring clamps at 100%, shows `"Tersisa 0 kkal"`, budget tile shows negative remaining (`-Rp52.xxx`).
  - Check `BudgetSettingsView`: progress bar clamps at 100%, badge switches to `"Lewat anggaran"`.
- **Planner Scaling & Insufficient Stock**: `Ikan Salmon Tim Jahe Bawang` uses `portion_scaling = 0.15` (minimum clamp). Eating it with `deductFridge: true` must fail with `400 Insufficient fridge stock` and NOT mark `is_eaten = true` or mutate the fridge.

### 3. `siti_rahayu` — Floor Clamps & Multi-Row FIFO Deduction
- **Floor Clamps**: Female, 68 yr, 148 cm, 42 kg, activity `1.2`, offset `-300`, `Turun Berat Badan` -> `BMR = 844`, `tdeeEstimate = 1013`, `tdeeActual` clamps to **`800`** (not `713`), `suggestedGoalKcal` clamps to **`1200`** (not `300`).
  - Notice `tdeeActual - tdeeEstimate = -213` (not a multiple of 50) — evaluate slider/stepper rounding in `ActivityTdeeView`.
- **Multi-Row FIFO Fridge Stock**: `Beras putih` exists in **2 separate `fridge` entries** (`60 g` created Dec 10 + `100 g` created Dec 14 = `160 g` total), plus `Telur ayam 100 g` and `Bayam 80 g`.
  - `Nasi, bayam & telur lembut` (requires `90 g` Beras, `100 g` Telur, `80 g` Bayam) should report **0 missing ingredients**.
  - Calling `POST .../eat` with `deductFridge: true` must delete the older `60 g` Beras row, reduce the newer Beras row from `100 g` to `70 g`, and delete depleted Telur & Bayam rows cleanly.
- **0-kcal Entries**: Today includes `Teh Tawar Hangat Pagi` (`0 kcal`, `Rp2,000`) and `Air Putih Isi Ulang` (`0 kcal`, `Rp0`).

### 4. `dimas_fit99` — Large Numbers, English Goal & 7-Day Plan
- **English Goal Keyword**: `targetGoal = "gain muscle"` triggers `+300` kcal -> `suggestedGoalKcal = 4747`. Evaluate how `GoalTargetView` highlights options when `targetGoal` isn't one of the 3 exact Indonesian labels.
- **High-Volume UI Stress**: Fridge valuation exceeds `Rp1,000,000`; 7-day plan (`2026-12-15`–`2026-12-21`) has 21 meals with `portion_scaling` `1.8`–`2.2` (test horizontal date chip scroll); today's `Makan Siang` has 3 entries and `Camilan` has 2 entries.

### 5. `eka` — Cold-Start / Empty Account
- 3-character minimum username, `budget = 0`, no calibration, no fridge items, no meal plans, no meal history.
- Verify: `GET /body-calibrations/latest` returns `404`; `GET /meal-history/summary` falls back to `1800 kcal`; Home shows `"Belum diatur"` & `"Belum ada makan tercatat"`; Fridge `"Kosongkan"` button is disabled; Planner shows empty state; `GoalTargetView` shows `"TDEE belum diisi"` banner.

### 6. `rini_wulandari` — Zero Budget, Exact Depletion & 0-Ingredient Recipe
- **Zero Budget Active User**: `budget = 0` with `lose weight` (`-500` kcal). Check `BudgetSettingsView` for zero-division safety (`spentRatio = 0f`) and compare Planner budget target fallback (see Section 5).
- **Exact Depletion**: Fridge has exact `90 g` Beras, `100 g` Telur, `80 g` Bayam. Eating `Nasi, bayam & telur lembut` with `deductFridge: true` must remove all 3 items (remaining `<= 0`) without throwing insufficient-stock errors.
- **Fractional Quantities**: Fridge has `33.3 ml` Madu, `12.5 g` Keju, `0.5 g` Gula — test partial subtraction and `roundOne` precision.
- **0-Ingredient Draft Recipe**: `Menu Diet Kosong (Draft)` is in `rini_wulandari`'s `ONE_DAY` plan. Verify `POST /calculator/recipe` with `targetQuantity` returns `400`, while `portionScaling` returns `0 kcal`.

### 7. `hendra_legacy` — Legacy Bcrypt Upgrade & Deleted-Source History
- **Legacy Hash Upgrade**: `user.csv` stores a raw `$2b$10$...` hash (without `sha256:`). Logging in with `LegacyPass2026` must succeed (`200`) and upgrade `user.password` in PostgreSQL to `sha256:$2b$10$...`. (Logging in with a `>72`-byte password against a legacy hash must fail before upgrade.)
- **Deleted-Source `meal_history`**: Entry `13ad9f6e-dfdf-4619-afe1-d8d58003f286` (`2026-12-15 15:30`, `Camilan`) has `recipe_id = NULL` and `custom_meal_id = NULL` (simulating `onDelete: SetNull`).
  - Verify API returns `zeroNutrition` (`0 kcal`, `0/0/0` macros), UI displays fallback name `"Makanan"` and `"1 porsi"`, and `PATCH /meal-history/:id` rejects keeping both sources `null`.

### 8. `ayu_kusuma_long_username_test_2026` — Long Auth, Max Budget & Dual-Unit Stock
- **Auth & Layout**: 34-char username (check `Halo, <username>!` header wrapping/truncation) + 86-byte password (tests `sha256:` pre-hashing past bcrypt's 72-byte limit).
- **Max Budget**: `budget = 99999999.99` (check Rupiah formatting and `BudgetSettingsView` monthly `x30` scaling).
- **Unrecognized `targetGoal`**: `"Jaga Stamina Harian"` contains neither `turun`/`lose` nor `naik`/`gain` -> defaults to `delta = 0` (`suggestedGoalKcal == tdeeActual`).
- **Dual-Unit Fridge Stock**: `Yogurt Plain Kental` is stored as both `150 g` and `200 ml` in the same fridge (separate `ingredientId:unitId` keys) alongside `Rp0` `Air Putih Isi Ulang 2000 ml`.
- **Past Completed vs Future Plans & History**:
  - `Beberapa Hari` tab: Dec 1–2 plan with all 6 meals `is_eaten = true` (every swap/eat button disabled).
  - `1 Hari` tab: Future Dec 25 plan (`Smoothie Yogurt Pisang` matches `200 ml` Yogurt in fridge -> `"✓ Bahan di Kulkas"`).
  - Meal history includes `2026-11-01` (`>30` days old) and `2026-12-16T00:00:00.000Z` (exact next-day midnight — must NOT appear on `2026-12-15`).

### 9. `pak_darmawan_100` — Extreme Schema Boundaries
- **Sub-Rupiah Budget**: `budget = 0.01` — backend sees `dailyBudget > 0` (uses `0.01` in `computeMealPlanFactor`), while Android `BudgetSettingsView` rounds `(0.01).roundToLong()` to `0L` (shows empty input field and disables Save!).
- **Min & Max Calibrations**: Row 1 (`2026-12-01`) hits exact minimums (`age 18, height 100, weight 25, activity 1.0, offset -300` -> `tdeeActual = 800`); Row 2 (`2026-12-14`, latest) hits upper extremes (`age 100, height 240, weight 280, activity 2.5, offset +300` -> `tdeeActual = 9813`, `suggestedGoalKcal = 10113`).
- **Fridge & Plan Extremes**: `Beras putih 100000 g` (exact Zod max), `Gula pasir 0.1 g` (tiny decimal), `SINGLE_MEAL` plan in `Camilan` slot with `portion_scaling = 10.0`.

### 10. `fajar_prakoso` — Multi-Plan Ordering, Non-Preset Activity & Streak
- **Non-Preset Activity**: `activityLevel = 1.45` (between `1.375` and `1.55`) — none of the 5 radio cards in `ActivityTdeeView` starts selected.
- **Duplicate Horizon Ordering**: Has two `ONE_DAY` plans (`2026-12-12` and `2026-12-15`). Verify newest (`2026-12-15`) appears first and is chosen by `activePlanForHorizon("1 Hari")`.
- **Single Missing Ingredient**: Has 4 of 5 ingredients for `Tumis Sawi Putih Jamur Enoki` plus `Minyak goreng 500 ml`, missing only `Minyak wijen Ringan 20 ml`. Verify `missingIngredients.length === 1`.
- **14-Day Streak**: Consecutive daily logs from `2026-12-02` to `2026-12-15` (50 entries) for evaluating weekly/monthly charts.

---

## 5. App Logic Discrepancies Already Surfaced by This Dataset

These are real edge-case behaviors worth reviewing/fixing in the app:

1. **Zero-budget fallback mismatch (Backend vs Android)**
   - Backend (`Backend/src/utils/nutrition.ts`, `computeMealPlanFactor`) falls back to **`Rp50,000`** when `dailyBudget <= 0`.
   - Frontend (`Frontend/.../views/PlannerView.kt`, `targetBudgetBound`) falls back to **`Rp40,000`** when `profileState.dailyBudget <= 0.0`.
   - *Reproduce with*: `rini_wulandari` or `eka`.
2. **`suggestedGoalKcal` can exceed the `10,000` kcal cap**
   - Valid Zod `body_calibration` inputs (`tdeeActual = 9813 <= 10000` + `Naik Berat Badan` `+300`) yield `suggestedGoalKcal = 10113`.
   - `GoalTargetView.kt` disables `"Simpan Target"` when `parsedGoal !in 800..10000`, and `POST /meal-plans/generate` rejects `dailyGoalKcal > 10000` (Android drops it via `takeIf { it in 800..10000 }`).
   - *Reproduce with*: `pak_darmawan_100`.
3. **Sub-Rupiah budget (`0.01`) inconsistency**
   - `budget = 0.01` is valid in `DECIMAL(10,2)` and treated as `> 0` by backend `computeMealPlanFactor` (clamping portions to `0.15`), but `BudgetSettingsView.kt` rounds `0.01` to `0L` and renders an empty field.
   - *Reproduce with*: `pak_darmawan_100`.
4. **Non-50 calibration offset & non-preset `activityLevel` / `targetGoal` UI handling**
   - `siti_rahayu` has effective offset `-213` due to the `800` TDEE floor (slider snaps in steps of `50`).
   - `fajar_prakoso` (`activityLevel = 1.45`), `dimas_fit99` (`"gain muscle"`), `rini_wulandari` (`"lose weight"`), and `ayu_kusuma_long_username_test_2026` (`"Jaga Stamina Harian"`) do not match exact preset cards in `ActivityTdeeView` / `GoalTargetView`.
5. **Orphaned `fridge_item` on `user` deletion (`database.test.ts`)**
   - Deleting a `User` cascades `Fridge` rows, leaving `FridgeItem` rows behind because the cascade is `Fridge -> FridgeItem` (not reverse). In `Backend/tests/database.test.ts` (`RUN_DB_TESTS=1 pnpm test`), cleanup fails on `prisma.ingredient.deleteMany` with PostgreSQL `23001 RESTRICT` from `fridge_item_ingredient_id_fkey`.
