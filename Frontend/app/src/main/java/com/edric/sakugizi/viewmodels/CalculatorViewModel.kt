package com.edric.sakugizi.viewmodels

import com.edric.sakugizi.data.models.calculator.CalculatorResult
import com.edric.sakugizi.data.models.mealhistory.CustomMealInput
import com.edric.sakugizi.data.models.reference.Ingredient
import com.edric.sakugizi.data.models.reference.IngredientLine
import com.edric.sakugizi.data.models.mealhistory.MealHistoryInput
import com.edric.sakugizi.data.models.reference.MealSlot
import com.edric.sakugizi.data.models.reference.Recipe
import com.edric.sakugizi.data.models.helpers.SakuDateUtils
import com.edric.sakugizi.data.models.helpers.SakuNutritionUtils
import com.edric.sakugizi.data.models.reference.SakuUnits
import com.edric.sakugizi.data.repositories.CalculatorRepository
import com.edric.sakugizi.data.repositories.ReferenceRepository
import java.util.UUID
import kotlin.math.abs
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class BasketIngredientLine(
    val id: String = UUID.randomUUID().toString(),
    val ingredient: Ingredient,
    val unit: String,
    val quantity: Double
)

data class CalculatorUiState(
    val catalogLoaded: Boolean = false,
    val units: List<String> = SakuUnits.ALL,
    val mealSlots: List<MealSlot> = emptyList(),
    val ingredients: List<Ingredient> = emptyList(),
    val recipes: List<Recipe> = emptyList(),
    val mode: String = "Cari Nama Makanan",
    val filter: String = "Populer",
    val searchQuery: String = "",
    val selectedRecipeId: String? = null,
    val measure: String = "porsi",
    val quantityText: String = "1",
    val ingredientInput: String = "",
    val weightText: String = "150",
    val selectedUnitShort: String = "g",
    val basket: List<BasketIngredientLine> = emptyList(),
    val mixName: String = "",
    val validationError: String? = null,
    val result: CalculatorResult? = null,
    val resultRecipeId: String? = null,
    val resultArtKind: String = "meal",
    val resultAmountLabel: String = "",
    val activeMealSlot: String = "Sarapan",
    val activeLogDate: String = SakuDateUtils.todayDateKey()
)

class CalculatorViewModel(
    private val referenceRepository: ReferenceRepository,
    private val calculatorRepository: CalculatorRepository
) : RequestViewModel() {
    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState = _uiState.asStateFlow()

    fun loadCatalog(force: Boolean = false) {
        if (_uiState.value.catalogLoaded && !force) return
        request(cancelPrevious = force) {
            val (units, mealSlots, ingredients, recipes) = coroutineScope {
                val u = async { referenceRepository.units() }
                val s = async { referenceRepository.mealSlots() }
                val i = async { referenceRepository.ingredients() }
                val r = async { referenceRepository.recipes() }
                CatalogBundle(u.await(), s.await(), i.await(), r.await())
            }
            currentCoroutineContext().ensureActive()
            _uiState.update {
                it.copy(
                    catalogLoaded = true,
                    units = units.ifEmpty { SakuUnits.ALL },
                    mealSlots = mealSlots,
                    ingredients = ingredients,
                    recipes = recipes
                )
            }
        }
    }

    fun setMode(mode: String) {
        _uiState.update { it.copy(mode = mode, validationError = null) }
    }

    fun setFilter(filter: String) {
        _uiState.update { it.copy(filter = filter) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectRecipe(recipe: Recipe) {
        _uiState.update {
            it.copy(
                selectedRecipeId = recipe.id,
                measure = "porsi",
                quantityText = "1"
            )
        }
    }

    fun setMeasure(measure: String, baseQuantity: Double) {
        val nextText = if (measure == "porsi") {
            "1"
        } else {
            if (baseQuantity == baseQuantity.toInt().toDouble()) {
                baseQuantity.toInt().toString()
            } else {
                baseQuantity.toString()
            }
        }
        _uiState.update { it.copy(measure = measure, quantityText = nextText) }
    }

    fun setQuantityText(value: String) {
        _uiState.update { it.copy(quantityText = value) }
    }

    fun setIngredientInput(value: String) {
        val match = _uiState.value.ingredients.find { it.name.equals(value.trim(), ignoreCase = true) }
        _uiState.update {
            it.copy(
                ingredientInput = value,
                selectedUnitShort = match?.let { m -> SakuNutritionUtils.defaultUnitShort(m) } ?: it.selectedUnitShort,
                validationError = null
            )
        }
    }

    fun selectIngredient(ingredient: Ingredient) {
        _uiState.update {
            it.copy(
                ingredientInput = ingredient.name,
                selectedUnitShort = SakuNutritionUtils.defaultUnitShort(ingredient),
                validationError = null
            )
        }
    }

    fun setWeightText(value: String) {
        _uiState.update { it.copy(weightText = value, validationError = null) }
    }

    fun setSelectedUnitShort(unitShort: String) {
        _uiState.update { it.copy(selectedUnitShort = unitShort, validationError = null) }
    }

    fun setMixName(value: String) {
        _uiState.update { it.copy(mixName = value) }
    }

    fun setActiveMealContext(slotName: String, dateKey: String) {
        _uiState.update { it.copy(activeMealSlot = slotName, activeLogDate = dateKey) }
    }

    fun addBasketItem() {
        val state = _uiState.value
        val matched = state.ingredients.find {
            it.name.equals(state.ingredientInput.trim(), ignoreCase = true)
        }
        val parsedQty = state.weightText.toDoubleOrNull() ?: 0.0
        val unitName = resolveUnit(state.units, state.selectedUnitShort)
        if (matched == null || parsedQty <= 0.0 || parsedQty > 10000.0 || !SakuNutritionUtils.isUnitCompatible(matched, unitName)) {
            _uiState.update {
                it.copy(validationError = "Pilih bahan dari daftar dan gunakan satuan yang sesuai, ya.")
            }
            return
        }
        val line = BasketIngredientLine(
            ingredient = matched,
            unit = unitName,
            quantity = parsedQty
        )
        _uiState.update {
            it.copy(
                basket = it.basket + line,
                ingredientInput = "",
                validationError = null
            )
        }
    }

    fun editBasketItem(line: BasketIngredientLine) {
        val qtyStr = if (line.quantity == line.quantity.toInt().toDouble()) {
            line.quantity.toInt().toString()
        } else {
            line.quantity.toString()
        }
        _uiState.update {
            it.copy(
                ingredientInput = line.ingredient.name,
                weightText = qtyStr,
                selectedUnitShort = SakuNutritionUtils.unitShortLabel(line.unit),
                basket = it.basket.filterNot { item -> item.id == line.id },
                validationError = null
            )
        }
    }

    fun removeBasketItem(lineId: String) {
        _uiState.update { it.copy(basket = it.basket.filterNot { item -> item.id == lineId }) }
    }

    fun calculateSelectedRecipe(recipe: Recipe, onSuccess: () -> Unit) {
        val state = _uiState.value
        val isPortion = state.measure == "porsi"
        val maxQty = if (isPortion) 100.0 else 10000.0
        val qtyVal = state.quantityText.toDoubleOrNull() ?: 0.0
        if (qtyVal <= 0.0 || qtyVal > maxQty) {
            showError(if (isPortion) "Jumlah porsi harus antara 0,1 hingga 100." else "Masukkan takaran yang valid.")
            return
        }
        val unitLabel = recipe.ingredients.firstOrNull()?.unit
            ?.let { SakuNutritionUtils.unitShortLabel(it) } ?: "g"
        val baseTotal = recipe.ingredients.sumOf { it.quantity }.takeIf { it > 0.0 } ?: 100.0
        val amountLabel = if (isPortion) {
            val totalQty = baseTotal * qtyVal
            "${formatClean(qtyVal)} porsi · ${formatClean(totalQty)} $unitLabel"
        } else {
            "${formatClean(qtyVal)} $unitLabel"
        }

        request {
            val calculated = calculatorRepository.calculateRecipe(
                recipeId = recipe.id,
                portionScaling = if (isPortion) qtyVal else null,
                targetQuantity = if (!isPortion) qtyVal else null
            )
            currentCoroutineContext().ensureActive()
            _uiState.update {
                it.copy(
                    result = calculated,
                    resultRecipeId = recipe.id,
                    resultArtKind = SakuNutritionUtils.imagePathToArtKind(recipe.imagePath),
                    resultAmountLabel = amountLabel
                )
            }
            onSuccess()
        }
    }

    fun calculateCustomBasket(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.basket.isEmpty()) {
            _uiState.update { it.copy(validationError = "Tambahkan minimal satu bahan terlebih dahulu.") }
            return
        }
        val requestLines = state.basket.map {
            IngredientLine(
                ingredientId = it.ingredient.id,
                unit = it.unit,
                quantity = it.quantity
            )
        }
        val grams = state.basket
            .filter { SakuNutritionUtils.unitShortLabel(it.unit) == "g" }
            .sumOf { it.quantity }
        val ml = state.basket
            .filter { SakuNutritionUtils.unitShortLabel(it.unit) == "ml" }
            .sumOf { it.quantity }
        val amountLabel = listOfNotNull(
            if (grams > 0.0) "${formatClean(grams)} g" else null,
            if (ml > 0.0) "${formatClean(ml)} ml" else null
        ).joinToString(" + ")

        request {
            val calculated = calculatorRepository.calculateCustom(
                name = state.mixName.trim().ifEmpty { null },
                items = requestLines
            )
            currentCoroutineContext().ensureActive()
            _uiState.update {
                it.copy(
                    result = calculated,
                    resultRecipeId = null,
                    resultArtKind = "meal",
                    resultAmountLabel = amountLabel.ifEmpty { "${calculated.items.size} bahan" }
                )
            }
            onSuccess()
        }
    }

    fun buildMealHistoryRequest(slotName: String): MealHistoryInput? {
        val state = _uiState.value
        val calc = state.result ?: return null
        val slot = state.mealSlots.find { it.name.equals(slotName, ignoreCase = true) }
            ?: state.mealSlots.firstOrNull()
            ?: return null
        val eatenAt = SakuDateUtils.buildIsoEatenAt(state.activeLogDate)
        val recipeId = state.resultRecipeId
        val isExactRecipe = recipeId != null && abs(calc.portionScaling - 1.0) < 0.001

        return if (isExactRecipe) {
            MealHistoryInput(
                mealSlotId = slot.id,
                eatenAt = eatenAt,
                recipeId = recipeId
            )
        } else {
            val lines = calc.items
                .filter { it.quantity > 0.0 }
                .map {
                    IngredientLine(
                        ingredientId = it.ingredientId,
                        unit = it.unit,
                        quantity = it.quantity
                    )
                }
            if (lines.isEmpty()) {
                recipeId?.let { id ->
                    MealHistoryInput(
                        mealSlotId = slot.id,
                        eatenAt = eatenAt,
                        recipeId = id
                    )
                }
            } else {
                val customName = if (recipeId != null && state.resultAmountLabel.isNotBlank()) {
                    "${calc.name} (${state.resultAmountLabel})".take(150)
                } else {
                    calc.name.take(150)
                }
                MealHistoryInput(
                    mealSlotId = slot.id,
                    eatenAt = eatenAt,
                    customMeal = CustomMealInput(
                        name = customName,
                        ingredients = lines
                    )
                )
            }
        }
    }

    fun resolveUnit(units: List<String>, shortLabel: String): String {
        val target = SakuUnits.fromShortLabel(shortLabel)
        return units.find { it.equals(target, ignoreCase = true) } ?: target
    }

    fun findMealSlotId(slotName: String): String? {
        val slots = _uiState.value.mealSlots
        return slots.find { it.name.equals(slotName, ignoreCase = true) }?.id
            ?: slots.firstOrNull()?.id
    }

    fun isPreparedDish(ingredient: Ingredient): Boolean {
        val recipes = _uiState.value.recipes
        return recipes.any { it.ingredients.size == 1 && it.name.equals(ingredient.name, ignoreCase = true) }
    }

    private fun formatClean(value: Double): String {
        val rounded = kotlin.math.round(value * 10.0) / 10.0
        return if (rounded == rounded.toInt().toDouble()) {
            rounded.toInt().toString()
        } else {
            rounded.toString()
        }
    }

    private data class CatalogBundle(
        val units: List<String>,
        val mealSlots: List<MealSlot>,
        val ingredients: List<Ingredient>,
        val recipes: List<Recipe>
    )
}
