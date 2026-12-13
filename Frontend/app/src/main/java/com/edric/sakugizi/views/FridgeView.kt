package com.edric.sakugizi.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.edric.sakugizi.models.FridgeEntryDto
import com.edric.sakugizi.models.SakuNutritionUtils
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuCardSurface
import com.edric.sakugizi.ui.theme.SakuDestructiveOutlineBorder
import com.edric.sakugizi.ui.theme.SakuDestructiveOutlineText
import com.edric.sakugizi.ui.theme.SakuDestructiveSoftAltBg
import com.edric.sakugizi.ui.theme.SakuDestructiveText
import com.edric.sakugizi.ui.theme.SakuDivider
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuPrimaryGreen
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuPrimaryTextOnGreen
import com.edric.sakugizi.ui.theme.SakuSageWeightBg
import com.edric.sakugizi.ui.theme.SakuSageWeightText
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.theme.SakuTealBg
import com.edric.sakugizi.ui.theme.SakuTealDarkText
import com.edric.sakugizi.ui.theme.SakuTealHeroBorder
import com.edric.sakugizi.ui.theme.SakuTealHeroEnd
import com.edric.sakugizi.ui.theme.SakuTealHeroStart
import com.edric.sakugizi.ui.theme.SakuTealSubText
import com.edric.sakugizi.ui.theme.SakuTealText
import com.edric.sakugizi.viewmodels.CalculatorViewModel
import com.edric.sakugizi.viewmodels.FridgeViewModel
import kotlin.math.max
import kotlin.math.min

/**
 * S18 (Inventory List & Valuation), S20 (Subtract Stock Sheet), S21 (Clear Fridge Sheet) — Tab Kulkas.
 */
@Composable
fun FridgeView(
    fridgeViewModel: FridgeViewModel,
    calculatorViewModel: CalculatorViewModel,
    token: String,
    sessionVersion: Int,
    onOpenAdd: () -> Unit
) {
    val state by fridgeViewModel.uiState.collectAsStateWithLifecycle()
    val requestState by fridgeViewModel.requestState.collectAsStateWithLifecycle()
    val catalogState by calculatorViewModel.uiState.collectAsStateWithLifecycle()

    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("Semua") }
    var subtractItem by remember { mutableStateOf<FridgeEntryDto?>(null) }
    var usedText by remember { mutableStateOf("50") }
    var showClearConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(token, sessionVersion) {
        fridgeViewModel.load(token, sessionVersion)
        calculatorViewModel.loadCatalog()
    }

    val shown = remember(state.items, catalogState.recipes, filter, query) {
        state.items.filter { entry ->
            val category = if (calculatorViewModel.isPreparedDish(entry.ingredient)) "Makanan Jadi" else "Bahan Mentah"
            (filter == "Semua" || category == filter) &&
                entry.ingredient.name.contains(query.trim(), ignoreCase = true)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Isi Kulkas",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SakuPrimaryText
                    )
                    Surface(
                        onClick = { if (state.items.isNotEmpty()) showClearConfirm = true },
                        enabled = state.items.isNotEmpty() && !requestState.loading,
                        shape = CircleShape,
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, SakuDestructiveOutlineBorder),
                        modifier = Modifier.heightIn(min = 44.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Kosongkan",
                                fontFamily = SakuBodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = if (state.items.isNotEmpty()) SakuDestructiveOutlineText else Color(0xFF68716D)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Stok terjaga, nggak ada yang terbuang.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = SakuSecondaryText
                )
            }

            item {
                RequestStatus(model = fridgeViewModel)
            }

            // Valuation Hero Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(SakuTealHeroStart, SakuTealHeroEnd)))
                        .border(1.dp, SakuTealHeroBorder, RoundedCornerShape(22.dp))
                        .padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SakuIcon(name = "wallet", tint = Color(0xFF386E59), modifier = Modifier.size(18.dp))
                        Text(
                            text = "Estimasi Total Nilai Kulkas",
                            fontFamily = SakuBodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = Color(0xFF386E59)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = SakuFormatters.formatRupiah(state.totalEstimatedValue),
                        fontFamily = SakuHeadingFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 32.sp,
                        letterSpacing = (-0.5).sp,
                        color = SakuTealDarkText
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${state.totalItems} bahan tersimpan · Dihitung otomatis dari harga bahan",
                        fontFamily = SakuBodyFontFamily,
                        fontSize = 12.sp,
                        color = SakuTealSubText
                    )
                }
            }

            state.notice?.takeIf { it.isNotBlank() }?.let { msg ->
                item { SakuNoticeBanner(message = msg) }
            }

            // Search & Filter Pills
            item {
                SakuSearchBar(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = "Cari bahan di kulkas..."
                )
                Spacer(Modifier.height(12.dp))
                SakuFilterChipRow(
                    items = listOf("Semua", "Bahan Mentah", "Makanan Jadi"),
                    selected = filter,
                    onSelect = { filter = it }
                )
            }

            if (shown.isEmpty() && !requestState.loading) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (state.items.isEmpty()) {
                            IntroArt(slide = 1)
                        } else {
                            FoodArt(kind = "veg", large = true)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (state.items.isEmpty()) {
                                "Kulkasmu masih kosong nih. Yuk, catat stok bahanmu!"
                            } else {
                                "Bahan belum ketemu. Coba pencarian atau filter lainnya, ya."
                            },
                            fontFamily = SakuBodyFontFamily,
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                            color = SakuSecondaryText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            } else {
                items(shown, key = { it.id }) { entry ->
                    val unitShort = SakuNutritionUtils.unitShortLabel(entry.unit.name)
                    val artKind = SakuNutritionUtils.imagePathToArtKind(entry.ingredient.imagePath)

                    SakuCard(contentPadding = PaddingValues(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFFF2F4E9))
                                    .padding(2.dp)
                            ) {
                                FoodArt(kind = artKind)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.ingredient.name,
                                    fontFamily = SakuHeadingFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = SakuPrimaryText
                                )
                                Spacer(Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(SakuSageWeightBg)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${SakuFormatters.formatDoubleClean(entry.quantity)} $unitShort",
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
                                    .background(SakuDestructiveSoftAltBg)
                                    .clickable(enabled = !requestState.loading) {
                                        fridgeViewModel.deleteItem(token, entry.id, entry.ingredient.name)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                SakuIcon(name = "trash", tint = SakuDestructiveText, modifier = Modifier.size(18.dp))
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider(color = SakuDivider)
                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "± ${SakuFormatters.formatRupiah(entry.estimatedPrice)}",
                                fontFamily = SakuHeadingFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = Color(0xFF34795F)
                            )
                            SakuSecondaryButton(
                                text = "− Kurangi",
                                containerColor = SakuCardSurface,
                                enabled = !requestState.loading,
                                onClick = {
                                    subtractItem = entry
                                    usedText = SakuFormatters.formatDoubleClean(min(50.0, entry.quantity))
                                }
                            )
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = onOpenAdd,
            shape = CircleShape,
            containerColor = SakuPrimaryGreen,
            contentColor = SakuPrimaryTextOnGreen,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 16.dp)
        ) {
            SakuIcon(name = "plus", tint = SakuPrimaryTextOnGreen, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(6.dp))
            Text(
                text = "Tambah Bahan",
                fontFamily = SakuHeadingFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp
            )
        }
    }

    if (showClearConfirm) {
        SakuConfirmBottomSheet(
            title = "Kosongkan kulkas?",
            message = "Yakin ingin mengosongkan semua isi kulkas? Semua stok akan dihapus dari akunmu.",
            confirmLabel = "Ya, kosongkan kulkas",
            cancelLabel = "Batal, simpan dulu",
            onConfirm = {
                showClearConfirm = false
                fridgeViewModel.clearAll(token)
            },
            onDismiss = { showClearConfirm = false }
        )
    }

    subtractItem?.let { entry ->
        val unitShort = SakuNutritionUtils.unitShortLabel(entry.unit.name)
        val usedVal = usedText.toDoubleOrNull() ?: 0.0
        val isValid = usedVal > 0.0 && usedVal <= entry.quantity && !requestState.loading
        val remainingQty = max(0.0, entry.quantity - usedVal)
        val remainingPrice = SakuNutritionUtils.estimateIngredientPrice(
            ingredient = entry.ingredient,
            unitName = entry.unit.name,
            quantity = remainingQty
        )

        SakuModalBottomSheet(
            title = "Kurangi Stok",
            onDismiss = { subtractItem = null }
        ) {
            Text(
                text = entry.ingredient.name,
                fontFamily = SakuHeadingFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = SakuPrimaryText
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Tersedia: ${SakuFormatters.formatDoubleClean(entry.quantity)} $unitShort",
                fontFamily = SakuBodyFontFamily,
                fontSize = 14.sp,
                color = SakuSecondaryText
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Jumlah dipakai ($unitShort)",
                fontFamily = SakuBodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = SakuPrimaryText
            )
            Spacer(Modifier.height(8.dp))
            SakuTextField(
                value = usedText,
                onValueChange = { usedText = it },
                placeholder = "50",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            Spacer(Modifier.height(12.dp))
            SakuFilterChipRow(
                items = listOf("−50 $unitShort", "−100 $unitShort", "Habis Semua"),
                selected = "",
                onSelect = { preset ->
                    usedText = when {
                        preset == "Habis Semua" -> SakuFormatters.formatDoubleClean(entry.quantity)
                        preset.contains("100") -> SakuFormatters.formatDoubleClean(min(entry.quantity, 100.0))
                        else -> SakuFormatters.formatDoubleClean(min(entry.quantity, 50.0))
                    }
                }
            )
            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SakuTealBg)
                    .padding(16.dp)
            ) {
                Text(
                    text = buildAnnotatedString {
                        append("Sisa stok: ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("${SakuFormatters.formatDoubleClean(remainingQty)} $unitShort")
                        }
                        append("\nEstimasi nilai: ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(SakuFormatters.formatRupiah(remainingPrice))
                        }
                    },
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = SakuTealText
                )
            }
            Spacer(Modifier.height(18.dp))
            SakuPrimaryButton(
                text = "Perbarui Stok",
                enabled = isValid,
                onClick = {
                    fridgeViewModel.subtractItem(token, entry.id, usedVal) {
                        subtractItem = null
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
