package com.edric.sakugizi.ui.widget.general

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuBrandGreen
import com.edric.sakugizi.ui.theme.SakuDestructiveSoftBg
import com.edric.sakugizi.ui.theme.SakuDestructiveText
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.viewmodels.RequestViewModel

@Composable
fun RequestStatus(
    model: RequestViewModel,
    message: String? = null,
    modifier: Modifier = Modifier
) {
    val state by model.requestState.collectAsStateWithLifecycle()
    val errorText = state.error ?: message
    if (errorText == null && !state.loading) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (errorText != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SakuDestructiveSoftBg)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text(
                    text = errorText,
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = SakuDestructiveText
                )
            }
        }
        if (state.loading) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator(
                    color = SakuBrandGreen,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Memuat data...",
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 12.sp,
                    color = SakuSecondaryText
                )
            }
        }
    }
}
