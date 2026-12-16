package com.edric.sakugizi.ui.screen.hitung

import com.edric.sakugizi.ui.SakuFormatters
import com.edric.sakugizi.ui.widget.general.*

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.edric.sakugizi.data.models.reference.Recipe
import com.edric.sakugizi.data.models.helpers.SakuNutritionUtils
import com.edric.sakugizi.ui.theme.SakuActivePillText
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuCaloriePeachBg
import com.edric.sakugizi.ui.theme.SakuCaloriePeachText
import com.edric.sakugizi.ui.theme.SakuCardBorder
import com.edric.sakugizi.ui.theme.SakuCardSurface
import com.edric.sakugizi.ui.theme.SakuDestructiveSoftBg
import com.edric.sakugizi.ui.theme.SakuDestructiveText
import com.edric.sakugizi.ui.theme.SakuFoodTileBg
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuMintTint
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuSageWeightBg
import com.edric.sakugizi.ui.theme.SakuSageWeightText
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.theme.SakuSelectedBorder
import com.edric.sakugizi.ui.theme.SakuSelectedSurface
import com.edric.sakugizi.viewmodels.CalculatorViewModel
import kotlin.math.max
import kotlin.math.min
import kotlinx.coroutines.launch

/**
 * S05 (Cari Nama Makanan), S06 (Atur Porsi), S07 & S08 (Racik Bahan).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    calculatorViewModel: CalculatorViewModel,
    loggedIn: Boolean,
    onResultReady: () -> Unit
) {
    val state by calculatorViewModel.uiState.collectAsStateWithLifecycle()
    val requestState by calculatorViewModel.requestState.collectAsStateWithLifecycle()
    var dropdownExpanded by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        calculatorViewModel.loadCatalog()
    }

    val filteredRecipes = remember(state.recipes, state.filter, state.searchQuery) {
        state.recipes.filter { recipe ->
            matchesRecipeCategory(recipe, state.filter) &&
                recipe.name.contains(state.searchQuery.trim(), ignoreCase = true)
        }
    }

    val selectedRecipe = remember(state.recipes, state.selectedRecipeId) {
        state.recipes.find { it.id == state.selectedRecipeId }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + Status Badge
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Kalkulator Gizi",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SakuPrimaryText
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SakuMintTint)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (loggedIn) "Akun Aktif" else "Mode Tamu",
                        fontFamily = SakuBodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = SakuActivePillText
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Kenali gizinya, nikmati makanannya.",
                style = MaterialTheme.typography.bodyLarge,
                color = SakuSecondaryText
            )
        }

        item {
            RequestStatus(model = calculatorViewModel)
        }

        // Mode Segmented Control
        item {
            Spacer(Modifier.height(2.dp))
            SakuSegmentedControl(
                options = listOf("Cari Nama Makanan", "Racik Bahan"),
                selected = state.mode,
                onSelect = { calculatorViewModel.setMode(it) }
            )
        }

        if (state.mode == "Cari Nama Makanan") {
            item {
                SakuSearchBar(
                    value = state.searchQuery,
                    onValueChange = { calculatorViewModel.setSearchQuery(it) },
                    placeholder = "Ketik nama menu (cth: Nasi Goreng, Soto)..."
                )
                Spacer(Modifier.height(12.dp))
                SakuFilterChipRow(
                    items = listOf("Populer", "Lauk Rumahan", "Sarapan", "Minuman"),
                    selected = state.filter,
                    onSelect = { calculatorViewModel.setFilter(it) }
                )
                Spacer(Modifier.height(14.dp))
                SakuSectionHeading(title = "Enak & sering dicari")
            }

            if (filteredRecipes.isEmpty() && !requestState.loading) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (state.recipes.isEmpty()) {
                                "Katalog menu belum termuat.\nPastikan server backend aktif lalu muat ulang."
                            } else {
                                "Menu belum ketemu.\nCoba kata lain atau racik dari bahan, yuk."
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = SakuSecondaryText,
                            textAlign = TextAlign.Center
                        )
                        if (state.recipes.isEmpty()) {
                            SakuSecondaryButton(
                                text = "Muat Ulang Katalog",
                                onClick = { calculatorViewModel.loadCatalog(force = true) }
                            )
                        }
                    }
                }
            } else {
                items(filteredRecipes, key = { it.id }) { recipe ->
                    val isSelected = selectedRecipe?.id == recipe.id
                    val baseQty = recipe.ingredients.sumOf { it.quantity }.takeIf { it > 0.0 } ?: 100.0
                    val unitLabel = recipe.ingredients.firstOrNull()?.unit
                        ?.let { SakuNutritionUtils.unitShortLabel(it) } ?: "g"
                    val artKind = SakuNutritionUtils.imagePathToArtKind(recipe.imagePath)

                    Surface(
                        onClick = {
                            calculatorViewModel.selectRecipe(recipe)
                            scope.launch {
                                listState.animateScrollToItem(filteredRecipes.size + 4)
                            }
                        },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) SakuSelectedSurface else SakuCardSurface,
                        border = BorderStroke(1.dp, if (isSelected) SakuSelectedBorder else SakuCardBorder),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(SakuFoodTileBg)
                                    .padding(2.dp)
                            ) {
                                FoodArt(kind = artKind)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = recipe.name,
                                    fontFamily = SakuHeadingFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = SakuPrimaryText
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "1 porsi · ${SakuFormatters.formatDoubleClean(baseQty)} $unitLabel",
                                    fontFamily = SakuBodyFontFamily,
                                    fontSize = 12.sp,
                                    color = SakuSecondaryText
                                )
                                Spacer(Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(SakuCaloriePeachBg)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${recipe.nutrition.calories} kkal",
                                        fontFamily = SakuBodyFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = SakuCaloriePeachText
                                    )
                                }
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                SakuIcon(name = "arrow", tint = SakuActivePillText, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Hitung",
                                    fontFamily = SakuBodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = SakuActivePillText
                                )
                            }
                        }
                    }
                }
            }

            // S06 — Portion Adjuster Card
            selectedRecipe?.let { selected ->
                item {
                    val baseQty = selected.ingredients.sumOf { it.quantity }.takeIf { it > 0.0 } ?: 100.0
                    val unitLabel = selected.ingredients.firstOrNull()?.unit
                        ?.let { SakuNutritionUtils.unitShortLabel(it) } ?: "g"
                    val qtyVal = state.quantityText.toDoubleOrNull() ?: 0.0
                    val minVal = if (state.measure == "porsi") 0.5 else 1.0
                    val maxVal = if (state.measure == "porsi") 100.0 else 10000.0
                    val step = if (state.measure == "porsi") 0.5 else 10.0
                    val isQtyValid = qtyVal > 0.0 && qtyVal <= maxVal && !requestState.loading

                    Spacer(Modifier.height(4.dp))
                    SakuCard(contentPadding = PaddingValues(20.dp)) {
                        SakuSectionHeading(title = "Atur porsi ${selected.name}")
                        Spacer(Modifier.height(12.dp))
                        SakuFilterChipRow(
                            items = listOf("porsi", unitLabel),
                            selected = state.measure,
                            onSelect = { nextUnit ->
                                calculatorViewModel.setMeasure(nextUnit, baseQty)
                            }
                        )
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SakuSecondaryButton(
                                text = "−",
                                enabled = qtyVal > minVal,
                                onClick = {
                                    val next = max(minVal, qtyVal - step)
                                    calculatorViewModel.setQuantityText(SakuFormatters.formatDoubleClean(next))
                                },
                                modifier = Modifier.widthIn(min = 48.dp)
                            )
                            SakuTextField(
                                value = state.quantityText,
                                onValueChange = { calculatorViewModel.setQuantityText(it) },
                                placeholder = "1",
                                textAlign = TextAlign.Center,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = state.measure,
                                fontFamily = SakuBodyFontFamily,
                                fontSize = 14.sp,
                                color = SakuSecondaryText
                            )
                            SakuSecondaryButton(
                                text = "+",
                                enabled = qtyVal < maxVal,
                                onClick = {
                                    val next = min(maxVal, qtyVal + step)
                                    calculatorViewModel.setQuantityText(SakuFormatters.formatDoubleClean(next))
                                },
                                modifier = Modifier.widthIn(min = 48.dp)
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        SakuPrimaryButton(
                            text = "Lihat Nilai Gizi",
                            enabled = isQtyValid,
                            onClick = {
                                calculatorViewModel.calculateSelectedRecipe(selected, onResultReady)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        } else {
            // S07 & S08 — Racik Bahan
            item {
                val filteredIngredients = remember(state.ingredients, state.ingredientInput) {
                    val query = state.ingredientInput.trim()
                    state.ingredients.asSequence()
                        .filter { query.isEmpty() || it.name.contains(query, ignoreCase = true) }
                        .take(30)
                        .toList()
                }

                SakuCard(contentPadding = PaddingValues(20.dp)) {
                    Text(
                        text = "Pilih bahan",
                        fontFamily = SakuBodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = SakuPrimaryText
                    )
                    Spacer(Modifier.height(8.dp))
                    ExposedDropdownMenuBox(
                        expanded = dropdownExpanded && filteredIngredients.isNotEmpty(),
                        onExpandedChange = { dropdownExpanded = it }
                    ) {
                        SakuTextField(
                            value = state.ingredientInput,
                            onValueChange = { input ->
                                calculatorViewModel.setIngredientInput(input)
                                dropdownExpanded = true
                            },
                            placeholder = "Beras putih, Dada ayam, Susu UHT",
                            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, true)
                        )
                        ExposedDropdownMenu(
                            expanded = dropdownExpanded && filteredIngredients.isNotEmpty(),
                            onDismissRequest = { dropdownExpanded = false },
                            containerColor = SakuCardSurface
                        ) {
                            filteredIngredients.forEach { item ->
                                val itemUnit = SakuNutritionUtils.defaultUnitShort(item)
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "${item.name} ($itemUnit)",
                                            fontFamily = SakuBodyFontFamily,
                                            fontSize = 14.sp,
                                            color = SakuPrimaryText
                                        )
                                    },
                                    onClick = {
                                        calculatorViewModel.selectIngredient(item)
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Takaran",
                        fontFamily = SakuBodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = SakuPrimaryText
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SakuTextField(
                            value = state.weightText,
                            onValueChange = { calculatorViewModel.setWeightText(it) },
                            placeholder = "150",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        SakuFilterChipRow(
                            items = listOf("g", "ml"),
                            selected = state.selectedUnitShort,
                            onSelect = { calculatorViewModel.setSelectedUnitShort(it) }
                        )
                    }

                    state.validationError?.let { err ->
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = err,
                            fontFamily = SakuBodyFontFamily,
                            fontSize = 13.sp,
                            color = SakuDestructiveText
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                    SakuSecondaryButton(
                        text = "+ Tambah ke Daftar Bahan",
                        onClick = { calculatorViewModel.addBasketItem() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                Spacer(Modifier.height(6.dp))
                SakuSectionHeading(title = "Daftar Bahan Kamu — ${state.basket.size} item")
                if (state.basket.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Nama Racikan (opsional)",
                        fontFamily = SakuBodyFontFamily,
                        fontSize = 13.sp,
                        color = SakuSecondaryText
                    )
                    Spacer(Modifier.height(6.dp))
                    SakuTextField(
                        value = state.mixName,
                        onValueChange = { calculatorViewModel.setMixName(it) },
                        placeholder = "cth: Omelet Keju"
                    )
                }
            }

            if (state.basket.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        FoodArt(kind = "veg", large = true)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Racikan lezat dimulai dari satu bahan.",
                            fontFamily = SakuBodyFontFamily,
                            fontSize = 14.sp,
                            color = SakuSecondaryText
                        )
                    }
                }
            } else {
                items(state.basket, key = { it.id }) { line ->
                    val artKind = SakuNutritionUtils.imagePathToArtKind(line.ingredient.imagePath)
                    val unitShort = SakuNutritionUtils.unitShortLabel(line.unit)
                    SakuCard(contentPadding = PaddingValues(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FoodArt(kind = artKind)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = line.ingredient.name,
                                    fontFamily = SakuHeadingFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = SakuPrimaryText
                                )
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(SakuSageWeightBg)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "${SakuFormatters.formatDoubleClean(line.quantity)} $unitShort",
                                        fontFamily = SakuBodyFontFamily,
                                        fontSize = 12.sp,
                                        color = SakuSageWeightText
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .clickable { calculatorViewModel.editBasketItem(line) },
                                contentAlignment = Alignment.Center
                            ) {
                                SakuIcon(name = "edit", tint = Color(0xFF526D58), modifier = Modifier.size(18.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(SakuDestructiveSoftBg)
                                    .clickable { calculatorViewModel.removeBasketItem(line.id) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "×",
                                    fontSize = 20.sp,
                                    color = SakuDestructiveText
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(6.dp))
                SakuPrimaryButton(
                    text = "Hitung Total Gizi",
                    enabled = state.basket.isNotEmpty() && !requestState.loading,
                    onClick = { calculatorViewModel.calculateCustomBasket(onResultReady) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            Text(
                text = "Nilai gizi dihitung per takaran bahan mentah, kecuali disebutkan lain.",
                fontFamily = SakuBodyFontFamily,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = SakuSecondaryText,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            )
        }
    }
}

private fun matchesRecipeCategory(recipe: Recipe, filter: String): Boolean {
    if (filter == "Populer") return true
    val lower = recipe.name.lowercase()
    val usesMl = recipe.ingredients.any { SakuNutritionUtils.unitShortLabel(it.unit) == "ml" }
    return when (filter) {
        "Minuman" -> usesMl || lower.contains("susu") || lower.contains("teh") || lower.contains("jus")
        "Sarapan" -> lower.contains("telur") || lower.contains("nasi goreng") || lower.contains("omelet") || lower.contains("pisang")
        "Lauk Rumahan" -> lower.contains("ayam") || lower.contains("soto") || lower.contains("bayam") || lower.contains("tumis") || lower.contains("nasi")
        else -> true
    }
}
