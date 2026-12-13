import 'dotenv/config';
import { PrismaClient } from '@prisma/client';

const prisma = new PrismaClient();

const units = ['gram', 'militer'] as const;

const mealSlots = ['Sarapan', 'Makan Siang', 'Makan Malam', 'Camilan'] as const;

interface SeedIngredient {
  name: string;
  price: number;
  calorie: number;
  carbs: number;
  protein: number;
  fat: number;
  grams: number;
  milliliters: number;
  imagePath: string;
}

// Base nutrition and IDR prices per base serving (Appendix A of SakuGizi UI Documentation + national commodity averages from Data/*.xlsx)
const ingredients: SeedIngredient[] = [
  // Raw ingredients from SakuGizi UI Appendix A
  { name: 'Beras putih', price: 1645, calorie: 360, carbs: 79, protein: 7, fat: 1, grams: 100, milliliters: 0, imagePath: '/images/ingredient/rice.png' },
  { name: 'Dada ayam', price: 5500, calorie: 165, carbs: 0, protein: 31, fat: 4, grams: 100, milliliters: 0, imagePath: '/images/ingredient/chicken.png' },
  { name: 'Telur ayam', price: 3270, calorie: 143, carbs: 1, protein: 13, fat: 10, grams: 100, milliliters: 0, imagePath: '/images/ingredient/egg.png' },
  { name: 'Bayam', price: 1500, calorie: 23, carbs: 4, protein: 3, fat: 0.4, grams: 100, milliliters: 0, imagePath: '/images/ingredient/veg.png' },
  { name: 'Susu UHT', price: 2200, calorie: 61, carbs: 5, protein: 3, fat: 3, grams: 0, milliliters: 100, imagePath: '/images/ingredient/rice.png' },
  { name: 'Keju cheddar', price: 10000, calorie: 403, carbs: 1, protein: 25, fat: 33, grams: 100, milliliters: 0, imagePath: '/images/ingredient/egg.png' },
  { name: 'Pisang', price: 2000, calorie: 89, carbs: 23, protein: 1.1, fat: 0.3, grams: 100, milliliters: 0, imagePath: '/images/ingredient/banana.png' },

  // Prepared dishes from SakuGizi UI Appendix A (menuData / stockCatalog Makanan Jadi)
  { name: 'Ayam Bakar Madu', price: 18000, calorie: 285, carbs: 15, protein: 27, fat: 13, grams: 150, milliliters: 0, imagePath: '/images/ingredient/chicken.png' },
  { name: 'Nasi Goreng Sayur', price: 15000, calorie: 380, carbs: 54, protein: 14, fat: 12, grams: 250, milliliters: 0, imagePath: '/images/ingredient/meal.png' },
  { name: 'Soto Ayam', price: 13500, calorie: 240, carbs: 17, protein: 25, fat: 8, grams: 300, milliliters: 0, imagePath: '/images/ingredient/meal.png' },
  { name: 'Telur Dadar', price: 5200, calorie: 150, carbs: 2, protein: 13, fat: 10, grams: 80, milliliters: 0, imagePath: '/images/ingredient/egg.png' },
  { name: 'Tumis Bayam', price: 4500, calorie: 65, carbs: 7, protein: 3, fat: 3, grams: 100, milliliters: 0, imagePath: '/images/ingredient/veg.png' },
  { name: 'Susu Rendah Lemak', price: 4400, calorie: 100, carbs: 10, protein: 8, fat: 3, grams: 0, milliliters: 200, imagePath: '/images/ingredient/rice.png' },

  // Additional commodities from ALP/ethics-afl-2/Data/*.xlsx (per 100 g or 100 ml)
  { name: 'Daging ayam', price: 4800, calorie: 239, carbs: 0, protein: 27, fat: 14, grams: 100, milliliters: 0, imagePath: '/images/ingredient/chicken.png' },
  { name: 'Daging sapi', price: 17880, calorie: 250, carbs: 0, protein: 26, fat: 15, grams: 100, milliliters: 0, imagePath: '/images/ingredient/chicken.png' },
  { name: 'Bawang merah', price: 5720, calorie: 72, carbs: 16.8, protein: 2.5, fat: 0.1, grams: 100, milliliters: 0, imagePath: '/images/ingredient/veg.png' },
  { name: 'Bawang putih', price: 5150, calorie: 149, carbs: 33.1, protein: 6.4, fat: 0.5, grams: 100, milliliters: 0, imagePath: '/images/ingredient/veg.png' },
  { name: 'Cabai merah', price: 10550, calorie: 40, carbs: 8.8, protein: 1.9, fat: 0.4, grams: 100, milliliters: 0, imagePath: '/images/ingredient/veg.png' },
  { name: 'Cabai rawit', price: 11725, calorie: 103, carbs: 19.9, protein: 4.7, fat: 2.4, grams: 100, milliliters: 0, imagePath: '/images/ingredient/veg.png' },
  { name: 'Gula pasir', price: 1985, calorie: 387, carbs: 100, protein: 0, fat: 0, grams: 100, milliliters: 0, imagePath: '/images/ingredient/rice.png' },
  { name: 'Minyak goreng', price: 2400, calorie: 884, carbs: 0, protein: 0, fat: 100, grams: 0, milliliters: 100, imagePath: '/images/ingredient/meal.png' },
];

interface SeedRecipe {
  name: string;
  imagePath: string;
  ingredients: Array<{ ingredientName: string; unitName: 'gram' | 'militer'; quantity: number }>;
}

const recipes: SeedRecipe[] = [
  // Meal Planner recipes from Appendix A.3
  {
    name: 'Nasi, bayam & telur lembut',
    imagePath: '/images/recipe/egg.png',
    ingredients: [
      { ingredientName: 'Beras putih', unitName: 'gram', quantity: 90 },
      { ingredientName: 'Telur ayam', unitName: 'gram', quantity: 100 },
      { ingredientName: 'Bayam', unitName: 'gram', quantity: 80 },
    ],
  },
  {
    name: 'Nasi ayam pelangi',
    imagePath: '/images/recipe/meal.png',
    ingredients: [
      { ingredientName: 'Beras putih', unitName: 'gram', quantity: 100 },
      { ingredientName: 'Dada ayam', unitName: 'gram', quantity: 120 },
      { ingredientName: 'Bayam', unitName: 'gram', quantity: 100 },
    ],
  },
  {
    name: 'Nasi tim ayam & keju',
    imagePath: '/images/recipe/chicken.png',
    ingredients: [
      { ingredientName: 'Beras putih', unitName: 'gram', quantity: 90 },
      { ingredientName: 'Dada ayam', unitName: 'gram', quantity: 100 },
      { ingredientName: 'Keju cheddar', unitName: 'gram', quantity: 20 },
    ],
  },
  {
    name: 'Nasi telur keju',
    imagePath: '/images/recipe/egg.png',
    ingredients: [
      { ingredientName: 'Beras putih', unitName: 'gram', quantity: 85 },
      { ingredientName: 'Telur ayam', unitName: 'gram', quantity: 100 },
      { ingredientName: 'Keju cheddar', unitName: 'gram', quantity: 15 },
    ],
  },

  // Prepared dish recipes from Appendix A.1 (menuData)
  {
    name: 'Ayam Bakar Madu',
    imagePath: '/images/recipe/chicken.png',
    ingredients: [{ ingredientName: 'Ayam Bakar Madu', unitName: 'gram', quantity: 150 }],
  },
  {
    name: 'Nasi Goreng Sayur',
    imagePath: '/images/recipe/meal.png',
    ingredients: [{ ingredientName: 'Nasi Goreng Sayur', unitName: 'gram', quantity: 250 }],
  },
  {
    name: 'Soto Ayam',
    imagePath: '/images/recipe/meal.png',
    ingredients: [{ ingredientName: 'Soto Ayam', unitName: 'gram', quantity: 300 }],
  },
  {
    name: 'Telur Dadar',
    imagePath: '/images/recipe/egg.png',
    ingredients: [{ ingredientName: 'Telur Dadar', unitName: 'gram', quantity: 80 }],
  },
  {
    name: 'Tumis Bayam',
    imagePath: '/images/recipe/veg.png',
    ingredients: [{ ingredientName: 'Tumis Bayam', unitName: 'gram', quantity: 100 }],
  },
  {
    name: 'Susu Rendah Lemak',
    imagePath: '/images/recipe/rice.png',
    ingredients: [{ ingredientName: 'Susu Rendah Lemak', unitName: 'militer', quantity: 200 }],
  },
];

async function main() {
  const unitMap = new Map<string, string>();
  for (const name of units) {
    const unit = await prisma.unit.upsert({
      where: { name },
      update: {},
      create: { name },
    });
    unitMap.set(name, unit.id);
  }

  for (const name of mealSlots) {
    await prisma.mealSlot.upsert({
      where: { name },
      update: {},
      create: { name },
    });
  }

  const ingredientMap = new Map<string, string>();
  for (const item of ingredients) {
    const record = await prisma.ingredient.upsert({
      where: { name: item.name },
      update: {
        price: item.price,
        calorie: item.calorie,
        carbs: item.carbs,
        protein: item.protein,
        fat: item.fat,
        grams: item.grams,
        milliliters: item.milliliters,
        imagePath: item.imagePath,
      },
      create: {
        name: item.name,
        price: item.price,
        calorie: item.calorie,
        carbs: item.carbs,
        protein: item.protein,
        fat: item.fat,
        grams: item.grams,
        milliliters: item.milliliters,
        imagePath: item.imagePath,
      },
    });
    ingredientMap.set(item.name, record.id);
  }

  for (const recipe of recipes) {
    const existing = await prisma.recipe.findFirst({ where: { name: recipe.name } });
    if (existing) {
      continue;
    }
    await prisma.recipe.create({
      data: {
        name: recipe.name,
        imagePath: recipe.imagePath,
        recipeIngredients: {
          create: recipe.ingredients.map(function toCreateInput(entry) {
            const ingredientId = ingredientMap.get(entry.ingredientName);
            const unitId = unitMap.get(entry.unitName);
            if (!ingredientId || !unitId) {
              throw new Error(`Missing seed reference for ${entry.ingredientName} (${entry.unitName})`);
            }
            return {
              ingredientId,
              unitId,
              quantity: entry.quantity,
            };
          }),
        },
      },
    });
  }

  console.log('Seed completed: units, meal slots, ingredients, and recipes are ready.');
}

main()
  .catch(function onSeedError(error) {
    console.error(error);
    process.exitCode = 1;
  })
  .finally(async function disconnectPrisma() {
    await prisma.$disconnect();
  });
