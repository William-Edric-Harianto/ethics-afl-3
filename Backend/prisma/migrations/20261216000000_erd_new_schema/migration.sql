-- CreateEnum
CREATE TYPE "Unit" AS ENUM ('gram', 'militer');

-- AlterTable: user (budget -> BIGINT, add birthday & sex)
ALTER TABLE "user" ALTER COLUMN "budget" DROP DEFAULT;
ALTER TABLE "user" ALTER COLUMN "budget" TYPE BIGINT USING ROUND("budget")::BIGINT;
ALTER TABLE "user" ALTER COLUMN "budget" SET DEFAULT 50000;
ALTER TABLE "user" ADD COLUMN "birthday" DATE;
ALTER TABLE "user" ADD COLUMN "sex" "Sex";

UPDATE "user" u
SET
    "sex" = COALESCE(
        (
            SELECT bc."sex"
            FROM "body_calibration" bc
            WHERE bc."user_id" = u."user_id"
            ORDER BY bc."last_updated" DESC, bc."created_at" DESC
            LIMIT 1
        ),
        'MALE'::"Sex"
    ),
    "birthday" = COALESCE(
        (
            SELECT MAKE_DATE(EXTRACT(YEAR FROM bc."last_updated")::INT - bc."age", 1, 1)
            FROM "body_calibration" bc
            WHERE bc."user_id" = u."user_id"
            ORDER BY bc."last_updated" DESC, bc."created_at" DESC
            LIMIT 1
        ),
        DATE '2000-01-01'
    );

ALTER TABLE "user" ALTER COLUMN "birthday" SET NOT NULL;
ALTER TABLE "user" ALTER COLUMN "sex" SET NOT NULL;

-- AlterTable: body_calibration (drop age & sex)
ALTER TABLE "body_calibration" DROP COLUMN "age";
ALTER TABLE "body_calibration" DROP COLUMN "sex";

-- AlterTable: ingredient (price -> BIGINT)
ALTER TABLE "ingredient" ALTER COLUMN "price" TYPE BIGINT USING ROUND("price")::BIGINT;

-- AlterTable: fridge_item (unit enum + direct user_id FK from fridge pivot)
ALTER TABLE "fridge_item" ADD COLUMN "unit" "Unit";
ALTER TABLE "fridge_item" ADD COLUMN "user_id" UUID;

UPDATE "fridge_item" fi
SET "unit" = CASE LOWER(u."name")
    WHEN 'militer' THEN 'militer'::"Unit"
    ELSE 'gram'::"Unit"
END
FROM "unit" u
WHERE fi."unit_id" = u."unit_id";

UPDATE "fridge_item" fi
SET "user_id" = f."user_id"
FROM "fridge" f
WHERE f."fridge_item_id" = fi."fridge_item_id";

DELETE FROM "fridge_item" WHERE "user_id" IS NULL;

ALTER TABLE "fridge_item" DROP CONSTRAINT "fridge_item_unit_id_fkey";
DROP INDEX "fridge_item_unit_id_idx";
ALTER TABLE "fridge_item" DROP COLUMN "unit_id";
ALTER TABLE "fridge_item" ALTER COLUMN "unit" SET NOT NULL;
ALTER TABLE "fridge_item" ALTER COLUMN "user_id" SET NOT NULL;

CREATE INDEX "fridge_item_user_id_idx" ON "fridge_item"("user_id");
ALTER TABLE "fridge_item" ADD CONSTRAINT "fridge_item_user_id_fkey" FOREIGN KEY ("user_id") REFERENCES "user"("user_id") ON DELETE CASCADE ON UPDATE CASCADE;

-- DropTable: fridge
ALTER TABLE "fridge" DROP CONSTRAINT "fridge_fridge_item_id_fkey";
ALTER TABLE "fridge" DROP CONSTRAINT "fridge_user_id_fkey";
DROP TABLE "fridge";

-- AlterTable: recipe_ingredient (unit_id -> unit enum)
ALTER TABLE "recipe_ingredient" ADD COLUMN "unit" "Unit";

UPDATE "recipe_ingredient" ri
SET "unit" = CASE LOWER(u."name")
    WHEN 'militer' THEN 'militer'::"Unit"
    ELSE 'gram'::"Unit"
END
FROM "unit" u
WHERE ri."unit_id" = u."unit_id";

ALTER TABLE "recipe_ingredient" DROP CONSTRAINT "recipe_ingredient_unit_id_fkey";
DROP INDEX "recipe_ingredient_unit_id_idx";
ALTER TABLE "recipe_ingredient" DROP COLUMN "unit_id";
ALTER TABLE "recipe_ingredient" ALTER COLUMN "unit" SET NOT NULL;

-- DropTable: unit
DROP TABLE "unit";
