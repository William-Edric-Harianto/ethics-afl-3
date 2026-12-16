package com.edric.sakugizi.ui.screen.kulkas

import com.edric.sakugizi.ui.SakuFormatters
import com.edric.sakugizi.ui.widget.general.*

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.edric.sakugizi.data.models.helpers.SakuNutritionUtils
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuCardSurface
import com.edric.sakugizi.ui.theme.SakuDestructiveText
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.theme.SakuTealBg
import com.edric.sakugizi.ui.theme.SakuTealText
import com.edric.sakugizi.viewmodels.CalculatorViewModel
import com.edric.sakugizi.viewmodels.FridgeViewModel

/**
 * S19 — Isi Kulkas: Tambah ke Kulkas (Add Stock Form).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFridgeItemScreen(
    fridgeViewModel: FridgeViewModel,
    calculatorViewModel: CalculatorViewModel,
    token: String,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val catalogState by calculatorViewModel.uiState.collectAsStateWithLifecycle()
    val requestState by fridgeViewModel.requestState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        calculatorViewModel.loadCatalog()
        fridgeViewModel.clearError()
    }

    var categoryPill by remember { mutableStateOf("Bahan Makanan") }
    var nameInput by remember { mutableStateOf("") }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var qtyText by remember { mutableStateOf("250") }
    var unitShort by remember { mutableStateOf("g") }

    val catalogForCategory = remember(catalogState.ingredients, catalogState.recipes, categoryPill) {
        val wantPrepared = categoryPill == "Menu Jadi"
        catalogState.ingredients.filter {
            calculatorViewModel.isPreparedDish(it) == wantPrepared
        }
    }
    val filteredSuggestions = remember(catalogForCategory, nameInput) {
        val query = nameInput.trim()
        catalogForCategory.asSequence()
            .filter { query.isEmpty() || it.name.contains(query, ignoreCase = true) }
            .take(30)
            .toList()
    }
    val matchedItem = catalogForCategory.find { it.name.equals(nameInput.trim(), ignoreCase = true) }
    val selectedUnit = calculatorViewModel.resolveUnit(catalogState.units, unitShort)
    val qtyVal = qtyText.toDoubleOrNull() ?: 0.0
    val unitCompatible = matchedItem != null && SakuNutritionUtils.isUnitCompatible(matchedItem, selectedUnit)
    val isValid = matchedItem != null &&
        qtyVal > 0.0 &&
        qtyVal <= 100000.0 &&
        unitCompatible &&
        !requestState.loading

    val estimatedPrice = if (matchedItem != null && unitCompatible && qtyVal > 0.0) {
        SakuNutritionUtils.estimateIngredientPrice(matchedItem, unitShort, qtyVal)
    } else {
        null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 28.dp)
    ) {
        SakuBackLink(onClick = onBack)
        Spacer(Modifier.height(6.dp))
        SakuPageTitle(
            title = "Tambah ke Kulkas",
            description = "Catat yang ada, masak dengan lebih tenang."
        )
        Spacer(Modifier.height(12.dp))
        RequestStatus(model = fridgeViewModel)
        Spacer(Modifier.height(12.dp))

        SakuFilterChipRow(
            items = listOf("Bahan Makanan", "Menu Jadi"),
            selected = categoryPill,
            onSelect = { next ->
                categoryPill = next
                nameInput = ""
            }
        )

        Spacer(Modifier.height(18.dp))
        SakuCard(contentPadding = PaddingValues(20.dp)) {
            Text(
                text = "Nama Bahan / Makanan",
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = SakuPrimaryText
            )
            Spacer(Modifier.height(8.dp))

            ExposedDropdownMenuBox(
                expanded = dropdownExpanded && filteredSuggestions.isNotEmpty(),
                onExpandedChange = { dropdownExpanded = it }
            ) {
                SakuTextField(
                    value = nameInput,
                    onValueChange = { input ->
                        nameInput = input
                        dropdownExpanded = true
                        val found = catalogForCategory.find { it.name.equals(input.trim(), ignoreCase = true) }
                        if (found != null) {
                            unitShort = SakuNutritionUtils.defaultUnitShort(found)
                        }
                    },
                    placeholder = "cth: Telur ayam, Susu UHT",
                    modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, true)
                )
                ExposedDropdownMenu(
                    expanded = dropdownExpanded && filteredSuggestions.isNotEmpty(),
                    onDismissRequest = { dropdownExpanded = false },
                    containerColor = SakuCardSurface
                ) {
                    filteredSuggestions.forEach { item ->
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
                                nameInput = item.name
                                unitShort = itemUnit
                                dropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Berat/Volume Bersih",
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
                    value = qtyText,
                    onValueChange = { qtyText = it },
                    placeholder = "250",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                SakuFilterChipRow(
                    items = listOf("g", "ml"),
                    selected = unitShort,
                    onSelect = { unitShort = it }
                )
            }

            Spacer(Modifier.height(18.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SakuTealBg)
                    .padding(16.dp)
            ) {
                Text(
                    text = "Estimasi Harga",
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 12.sp,
                    color = SakuTealText
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = estimatedPrice?.let { SakuFormatters.formatRupiah(it) } ?: "—",
                    fontFamily = SakuHeadingFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 28.sp,
                    color = SakuTealText
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (matchedItem != null) {
                        val effectiveUnit = if (unitCompatible) unitShort else SakuNutritionUtils.defaultUnitShort(matchedItem)
                        val baseAmt = SakuNutritionUtils.baseAmountForUnit(matchedItem, effectiveUnit)
                        "${SakuFormatters.formatRupiah(matchedItem.price)} per ${SakuFormatters.formatDoubleClean(baseAmt)} $effectiveUnit"
                    } else {
                        "Pilih nama dari daftar untuk menghitung harga."
                    },
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 12.sp,
                    color = SakuTealText
                )
            }

            if (matchedItem != null && !unitCompatible) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Gunakan satuan ${SakuNutritionUtils.defaultUnitShort(matchedItem)} untuk bahan ini, ya.",
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 13.sp,
                    color = SakuDestructiveText
                )
            }

            Spacer(Modifier.height(18.dp))
            SakuPrimaryButton(
                text = "Simpan ke Kulkas",
                enabled = isValid,
                onClick = {
                    val item = matchedItem ?: return@SakuPrimaryButton
                    fridgeViewModel.addItem(token, item.id, selectedUnit, qtyVal) {
                        onSaved()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(18.dp))
        Text(
            text = "Estimasi harga dihitung dari rata-rata harga bahan di katalog SakuGizi.",
            fontFamily = SakuBodyFontFamily,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = SakuSecondaryText,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
