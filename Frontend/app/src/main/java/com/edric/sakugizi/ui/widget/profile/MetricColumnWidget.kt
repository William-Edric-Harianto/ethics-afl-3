package com.edric.sakugizi.ui.widget.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edric.sakugizi.ui.SakuFormatters
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuPrimaryText

@Composable
fun MetricColumn(label: String, value: Int, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontFamily = SakuBodyFontFamily,
            fontSize = 12.sp,
            color = Color(0xFF526D54)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (value > 0) SakuFormatters.formatNumber(value) else "—",
            fontFamily = SakuHeadingFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 19.sp,
            color = SakuPrimaryText
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = if (value > 0) "kkal / hari" else "Belum diisi",
            fontFamily = SakuBodyFontFamily,
            fontSize = 11.sp,
            color = Color(0xFF526D54)
        )
    }
}
