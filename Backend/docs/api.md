# SakuGizi API

REST API for the SakuGizi Android app built with Express, TypeScript, Prisma, PostgreSQL, Zod, and OpenAPI/Swagger UI.

## Setup

Install Node.js 22+, pnpm, and PostgreSQL. Create a PostgreSQL database (for example `sakugizi`), copy `.env.example` to `.env`, set `DATABASE_URL`, and set `JWT_SECRET` to a long random secret.

```sh
pnpm install
pnpm prisma:generate
pnpm prisma:migrate
pnpm prisma:seed
pnpm dev
```

The development server listens on `PORT` (default `3000`). OpenAPI JSON is served at `GET /openapi.json` and Swagger UI at `GET /docs`.

Run the test suite with:

```sh
pnpm test
```

## Database Schema (ERD Match)

The Prisma schema in `prisma/schema.prisma` implements the 11 tables and enums (`Sex`, `Unit`) from `ERD ALP VP-ERD.new.png` with UUID primary keys and standard `created_at` / `updated_at` timestamps. Measurement units (`gram`, `militer`) are backed by an exported const in `src/constants/enums.ts` and the PostgreSQL `Unit` enum rather than a separate `unit` table:

- `user` (`user_id`, `username`, `password`, `budget` BigInt, `birthday` Date, `sex` Sex)
- `body_calibration` (`body_calibration_id`, `height`, `weight`, `activity_level`, `tdee_estimate`, `tdee_actual`, `bmr_estimate`, `target_goal`, `last_updated`, `user_id`)
- `ingredient` (`ingredient_id`, `name`, `price` BigInt, `protein`, `calorie`, `fat`, `carbs`, `grams`, `milliliters`, `image_path`)
- `fridge_item` (`fridge_item_id`, `quantity`, `unit` Unit, `ingredient_id`, `user_id`)
- `recipe` (`recipe_id`, `name`, `image_path`)
- `custom_meal` (`custom_meal_id`, `name`)
- `recipe_ingredient` (`recipe_ingredient_id`, `quantity`, `unit` Unit, `ingredient_id`, `recipe_id`, `custom_meal_id`)
- `meal_slot` (`meal_slot_id`, `name` — seeded with `Sarapan`, `Makan Siang`, `Makan Malam`, `Camilan`)
- `meal_plan` (`meal_plan_id`, `user_id`)
- `planned_meal` (`planned_meal_id`, `portion_scaling`, `date`, `is_eaten`, `meal_plan_id`, `recipe_id`, `meal_slot_id`)
- `meal_history` (`meal_history_id`, `custom_meal_id`, `recipe_id`, `eaten_at`, `meal_slot_id`, `user_id`)

## Authentication

| Method | Path | Access | Result |
| --- | --- | --- | --- |
| POST | `/auth/register` | Public | `201` and `{ "accessToken": "..." }` (requires `username`, `password`, `birthday`, `sex`; optional integer `budget`) |
| POST | `/auth/login` | Public | `200` and `{ "accessToken": "..." }` |

Usernames must match `^[a-zA-Z0-9_]{3,50}$` (trimmed and lowercased). Registration passwords must be at least 6 characters (matching the SakuGizi UI). Passwords are pre-hashed with SHA-256 before bcrypt so all bytes are verified. Tokens use HS256 JWTs valid for 1 hour and are sent via `Authorization: Bearer <accessToken>`.

## Endpoints Overview

### Public & Guest Mode (Tab Hitung)
| Method | Path | Description |
| --- | --- | --- |
| GET | `/units` | List measurement unit enum values (`["gram", "militer"]`) from exported const |
| GET | `/meal-slots` | List meal slots (`Sarapan`, `Makan Siang`, `Makan Malam`, `Camilan`) |
| GET | `/ingredients` | List/search ingredients (`?search=`) |
| GET | `/ingredients/:id` | Get one ingredient |
| GET | `/recipes` | List/search recipes with computed nutrition (`?search=`) |
| GET | `/recipes/:id` | Get one recipe with computed nutrition |
| POST | `/calculator/recipe` | Scale a catalog recipe by `portionScaling` or `targetQuantity` |
| POST | `/calculator/custom` | Calculate total nutrition & macro share for a custom ingredient basket (*Racik Bahan*) |

### Authenticated User Endpoints
| Method | Path | Description |
| --- | --- | --- |
| GET / PATCH | `/users/me` | View or update profile (`username`, `password`, `budget`, `birthday`, `sex`) |
| GET / POST / DELETE | `/body-calibrations` | List, create (auto-computes Mifflin–St Jeor BMR & TDEE using user `birthday` & `sex`), or clear all calibrations |
| GET | `/body-calibrations/latest` | Get latest body calibration |
| GET / PATCH / DELETE | `/body-calibrations/:id` | Get, update, or delete one body calibration |
| POST / PATCH / DELETE | `/ingredients`, `/ingredients/:id` | Manage catalog ingredients |
| POST / PATCH / DELETE | `/recipes`, `/recipes/:id` | Manage catalog recipes |
| GET / POST / DELETE | `/fridge` | List fridge items + total valuation, add/merge stock (`unit: "gram" \| "militer"`), or clear fridge (*Kosongkan Kulkas*) |
| GET / PATCH / DELETE | `/fridge/:id` | Get, update, or delete a single fridge item |
| POST | `/fridge/:id/subtract` | Subtract quantity (*Kurangi Stok*; deletes item if quantity reaches 0) |
| GET / POST / PATCH / DELETE | `/custom-meals`, `/custom-meals/:id` | Manage user-inputted custom meals |
| GET / POST | `/meal-history` | List meal diary (`?date=`, `?startDate=`, `?endDate=`, `?mealSlotId=`) or log a `recipeId`, `customMealId`, or inline `customMeal` |
| GET | `/meal-history/summary` | Daily, 7-day weekly, or 30-day monthly nutrition summary & targets (`?date=&period=daily\|weekly\|monthly`) |
| GET / PATCH / DELETE | `/meal-history/:id` | Get, update, or delete a logged meal |
| GET / POST | `/meal-plans` | List user's meal plans (with fridge missing-ingredient status) or create manually |
| POST | `/meal-plans/generate` | Auto-generate scaled `SINGLE_MEAL`, `ONE_DAY`, or `MULTI_DAY` meal plan using calorie target, budget, and fridge priority |
| GET / DELETE | `/meal-plans/:id` | Get or delete a meal plan |
| PATCH | `/meal-plans/:id/meals/:plannedMealId` | Swap recipe (*Tukar Menu*) or update scaling/date/slot |
| POST | `/meal-plans/:id/meals/:plannedMealId/eat` | Mark planned meal eaten (*Catat Dimakan*), insert into `meal_history`, and optionally deduct fridge stock FIFO |
