-- CreateSchema
CREATE SCHEMA IF NOT EXISTS "public";

-- CreateEnum
CREATE TYPE "Sex" AS ENUM ('MALE', 'FEMALE');

-- CreateTable
CREATE TABLE "user" (
    "user_id" UUID NOT NULL,
    "username" TEXT NOT NULL,
    "password" TEXT NOT NULL,
    "budget" DECIMAL(10,2) NOT NULL DEFAULT 50000,
    "created_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "user_pkey" PRIMARY KEY ("user_id")
);

-- CreateTable
CREATE TABLE "body_calibration" (
    "body_calibration_id" UUID NOT NULL,
    "age" INTEGER NOT NULL,
    "height" DOUBLE PRECISION NOT NULL,
    "weight" DOUBLE PRECISION NOT NULL,
    "sex" "Sex" NOT NULL,
    "activity_level" DOUBLE PRECISION NOT NULL,
    "tdee_estimate" DOUBLE PRECISION NOT NULL,
    "tdee_actual" DOUBLE PRECISION NOT NULL,
    "bmr_estimate" DOUBLE PRECISION NOT NULL,
    "target_goal" TEXT NOT NULL,
    "last_updated" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "user_id" UUID NOT NULL,
    "created_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "body_calibration_pkey" PRIMARY KEY ("body_calibration_id")
);

-- CreateTable
CREATE TABLE "unit" (
    "unit_id" UUID NOT NULL,
    "name" TEXT NOT NULL,
    "created_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "unit_pkey" PRIMARY KEY ("unit_id")
);

-- CreateTable
CREATE TABLE "ingredient" (
    "ingredient_id" UUID NOT NULL,
    "name" TEXT NOT NULL,
    "price" DECIMAL(10,2) NOT NULL,
    "protein" DOUBLE PRECISION NOT NULL,
    "calorie" DOUBLE PRECISION NOT NULL,
    "fat" DOUBLE PRECISION NOT NULL,
    "carbs" DOUBLE PRECISION NOT NULL,
    "grams" DOUBLE PRECISION NOT NULL DEFAULT 0,
    "milliliters" DOUBLE PRECISION NOT NULL DEFAULT 0,
    "image_path" TEXT,
    "created_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "ingredient_pkey" PRIMARY KEY ("ingredient_id")
);

-- CreateTable
CREATE TABLE "fridge_item" (
    "fridge_item_id" UUID NOT NULL,
    "quantity" DOUBLE PRECISION NOT NULL,
    "unit_id" UUID NOT NULL,
    "ingredient_id" UUID NOT NULL,
    "created_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "fridge_item_pkey" PRIMARY KEY ("fridge_item_id")
);

-- CreateTable
CREATE TABLE "fridge" (
    "fridge_id" UUID NOT NULL,
    "fridge_item_id" UUID NOT NULL,
    "user_id" UUID NOT NULL,
    "created_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "fridge_pkey" PRIMARY KEY ("fridge_id")
);

-- CreateTable
CREATE TABLE "recipe" (
    "recipe_id" UUID NOT NULL,
    "name" TEXT NOT NULL,
    "image_path" TEXT,
    "created_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "recipe_pkey" PRIMARY KEY ("recipe_id")
);

-- CreateTable
CREATE TABLE "custom_meal" (
    "custom_meal_id" UUID NOT NULL,
    "name" TEXT NOT NULL,
    "created_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "custom_meal_pkey" PRIMARY KEY ("custom_meal_id")
);

-- CreateTable
CREATE TABLE "recipe_ingredient" (
    "recipe_ingredient_id" UUID NOT NULL,
    "quantity" DOUBLE PRECISION NOT NULL,
    "unit_id" UUID NOT NULL,
    "ingredient_id" UUID NOT NULL,
    "recipe_id" UUID,
    "custom_meal_id" UUID,
    "created_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "recipe_ingredient_pkey" PRIMARY KEY ("recipe_ingredient_id")
);

-- CreateTable
CREATE TABLE "meal_slot" (
    "meal_slot_id" UUID NOT NULL,
    "name" TEXT NOT NULL,
    "created_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "meal_slot_pkey" PRIMARY KEY ("meal_slot_id")
);

-- CreateTable
CREATE TABLE "meal_plan" (
    "meal_plan_id" UUID NOT NULL,
    "user_id" UUID NOT NULL,
    "created_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "meal_plan_pkey" PRIMARY KEY ("meal_plan_id")
);

-- CreateTable
CREATE TABLE "planned_meal" (
    "planned_meal_id" UUID NOT NULL,
    "portion_scaling" DOUBLE PRECISION NOT NULL DEFAULT 1,
    "date" DATE NOT NULL,
    "is_eaten" BOOLEAN NOT NULL DEFAULT false,
    "meal_plan_id" UUID NOT NULL,
    "recipe_id" UUID NOT NULL,
    "meal_slot_id" UUID NOT NULL,
    "created_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "planned_meal_pkey" PRIMARY KEY ("planned_meal_id")
);

-- CreateTable
CREATE TABLE "meal_history" (
    "meal_history_id" UUID NOT NULL,
    "custom_meal_id" UUID,
    "recipe_id" UUID,
    "eaten_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "meal_slot_id" UUID NOT NULL,
    "user_id" UUID NOT NULL,
    "created_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "meal_history_pkey" PRIMARY KEY ("meal_history_id")
);

-- CreateIndex
CREATE UNIQUE INDEX "user_username_key" ON "user"("username");

-- CreateIndex
CREATE INDEX "body_calibration_user_id_idx" ON "body_calibration"("user_id");

-- CreateIndex
CREATE UNIQUE INDEX "unit_name_key" ON "unit"("name");

-- CreateIndex
CREATE UNIQUE INDEX "ingredient_name_key" ON "ingredient"("name");

-- CreateIndex
CREATE INDEX "fridge_item_unit_id_idx" ON "fridge_item"("unit_id");

-- CreateIndex
CREATE INDEX "fridge_item_ingredient_id_idx" ON "fridge_item"("ingredient_id");

-- CreateIndex
CREATE INDEX "fridge_user_id_idx" ON "fridge"("user_id");

-- CreateIndex
CREATE INDEX "fridge_fridge_item_id_idx" ON "fridge"("fridge_item_id");

-- CreateIndex
CREATE INDEX "recipe_ingredient_unit_id_idx" ON "recipe_ingredient"("unit_id");

-- CreateIndex
CREATE INDEX "recipe_ingredient_ingredient_id_idx" ON "recipe_ingredient"("ingredient_id");

-- CreateIndex
CREATE INDEX "recipe_ingredient_recipe_id_idx" ON "recipe_ingredient"("recipe_id");

-- CreateIndex
CREATE INDEX "recipe_ingredient_custom_meal_id_idx" ON "recipe_ingredient"("custom_meal_id");

-- CreateIndex
CREATE UNIQUE INDEX "meal_slot_name_key" ON "meal_slot"("name");

-- CreateIndex
CREATE INDEX "meal_plan_user_id_idx" ON "meal_plan"("user_id");

-- CreateIndex
CREATE INDEX "planned_meal_meal_plan_id_idx" ON "planned_meal"("meal_plan_id");

-- CreateIndex
CREATE INDEX "planned_meal_recipe_id_idx" ON "planned_meal"("recipe_id");

-- CreateIndex
CREATE INDEX "planned_meal_meal_slot_id_idx" ON "planned_meal"("meal_slot_id");

-- CreateIndex
CREATE INDEX "meal_history_user_id_idx" ON "meal_history"("user_id");

-- CreateIndex
CREATE INDEX "meal_history_eaten_at_idx" ON "meal_history"("eaten_at");

-- CreateIndex
CREATE INDEX "meal_history_meal_slot_id_idx" ON "meal_history"("meal_slot_id");

-- CreateIndex
CREATE INDEX "meal_history_recipe_id_idx" ON "meal_history"("recipe_id");

-- CreateIndex
CREATE INDEX "meal_history_custom_meal_id_idx" ON "meal_history"("custom_meal_id");

-- AddForeignKey
ALTER TABLE "body_calibration" ADD CONSTRAINT "body_calibration_user_id_fkey" FOREIGN KEY ("user_id") REFERENCES "user"("user_id") ON DELETE CASCADE ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "fridge_item" ADD CONSTRAINT "fridge_item_unit_id_fkey" FOREIGN KEY ("unit_id") REFERENCES "unit"("unit_id") ON DELETE RESTRICT ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "fridge_item" ADD CONSTRAINT "fridge_item_ingredient_id_fkey" FOREIGN KEY ("ingredient_id") REFERENCES "ingredient"("ingredient_id") ON DELETE RESTRICT ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "fridge" ADD CONSTRAINT "fridge_fridge_item_id_fkey" FOREIGN KEY ("fridge_item_id") REFERENCES "fridge_item"("fridge_item_id") ON DELETE CASCADE ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "fridge" ADD CONSTRAINT "fridge_user_id_fkey" FOREIGN KEY ("user_id") REFERENCES "user"("user_id") ON DELETE CASCADE ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "recipe_ingredient" ADD CONSTRAINT "recipe_ingredient_unit_id_fkey" FOREIGN KEY ("unit_id") REFERENCES "unit"("unit_id") ON DELETE RESTRICT ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "recipe_ingredient" ADD CONSTRAINT "recipe_ingredient_ingredient_id_fkey" FOREIGN KEY ("ingredient_id") REFERENCES "ingredient"("ingredient_id") ON DELETE RESTRICT ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "recipe_ingredient" ADD CONSTRAINT "recipe_ingredient_recipe_id_fkey" FOREIGN KEY ("recipe_id") REFERENCES "recipe"("recipe_id") ON DELETE CASCADE ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "recipe_ingredient" ADD CONSTRAINT "recipe_ingredient_custom_meal_id_fkey" FOREIGN KEY ("custom_meal_id") REFERENCES "custom_meal"("custom_meal_id") ON DELETE CASCADE ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "meal_plan" ADD CONSTRAINT "meal_plan_user_id_fkey" FOREIGN KEY ("user_id") REFERENCES "user"("user_id") ON DELETE CASCADE ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "planned_meal" ADD CONSTRAINT "planned_meal_meal_plan_id_fkey" FOREIGN KEY ("meal_plan_id") REFERENCES "meal_plan"("meal_plan_id") ON DELETE CASCADE ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "planned_meal" ADD CONSTRAINT "planned_meal_recipe_id_fkey" FOREIGN KEY ("recipe_id") REFERENCES "recipe"("recipe_id") ON DELETE RESTRICT ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "planned_meal" ADD CONSTRAINT "planned_meal_meal_slot_id_fkey" FOREIGN KEY ("meal_slot_id") REFERENCES "meal_slot"("meal_slot_id") ON DELETE RESTRICT ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "meal_history" ADD CONSTRAINT "meal_history_custom_meal_id_fkey" FOREIGN KEY ("custom_meal_id") REFERENCES "custom_meal"("custom_meal_id") ON DELETE SET NULL ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "meal_history" ADD CONSTRAINT "meal_history_recipe_id_fkey" FOREIGN KEY ("recipe_id") REFERENCES "recipe"("recipe_id") ON DELETE SET NULL ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "meal_history" ADD CONSTRAINT "meal_history_meal_slot_id_fkey" FOREIGN KEY ("meal_slot_id") REFERENCES "meal_slot"("meal_slot_id") ON DELETE RESTRICT ON UPDATE CASCADE;

-- AddForeignKey
ALTER TABLE "meal_history" ADD CONSTRAINT "meal_history_user_id_fkey" FOREIGN KEY ("user_id") REFERENCES "user"("user_id") ON DELETE CASCADE ON UPDATE CASCADE;

