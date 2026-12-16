package com.edric.sakugizi.ui.widget.fridge

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edric.sakugizi.ui.SakuFormatters
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuTealDarkText
import com.edric.sakugizi.ui.theme.SakuTealHeroBorder
import com.edric.sakugizi.ui.theme.SakuTealHeroEnd
import com.edric.sakugizi.ui.theme.SakuTealHeroStart
import com.edric.sakugizi.ui.theme.SakuTealSubText
import com.edric.sakugizi.ui.widget.general.SakuIcon

@Composable
fun FridgeValuationHeroWidget(
    totalEstimatedValue: Double,
    totalItems: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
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
            text = SakuFormatters.formatRupiah(totalEstimatedValue),
            fontFamily = SakuHeadingFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 32.sp,
            letterSpacing = (-0.5).sp,
            color = SakuTealDarkText
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "$totalItems bahan tersimpan · Dihitung otomatis dari harga bahan",
            fontFamily = SakuBodyFontFamily,
            fontSize = 12.sp,
            color = SakuTealSubText
        )
    }
}
