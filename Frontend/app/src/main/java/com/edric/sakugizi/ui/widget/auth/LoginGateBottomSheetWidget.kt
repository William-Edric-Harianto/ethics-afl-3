package com.edric.sakugizi.ui.widget.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edric.sakugizi.ui.AuthMode
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuCardSurface
import com.edric.sakugizi.ui.theme.SakuDragHandle
import com.edric.sakugizi.ui.theme.SakuFatBg
import com.edric.sakugizi.ui.theme.SakuFatText
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuScrim
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import com.edric.sakugizi.ui.widget.general.SakuIcon
import com.edric.sakugizi.ui.widget.general.SakuMascot
import com.edric.sakugizi.ui.widget.general.SakuPrimaryButton
import com.edric.sakugizi.ui.widget.general.SakuSecondaryButton

/**
 * S10 — Login Gate Bottom Sheet (Guest Auth Wall).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginGateBottomSheet(
    onDismiss: () -> Unit,
    onSelectAuth: (AuthMode) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = SakuCardSurface,
        scrimColor = SakuScrim,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 14.dp, bottom = 10.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(SakuDragHandle)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.Center) {
                SakuMascot(small = false)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 8.dp, y = (-12).dp)
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SakuFatBg)
                        .border(2.dp, Color.White, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    SakuIcon(name = "Rencana", tint = SakuFatText, modifier = Modifier.size(20.dp))
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Yuk, Masuk Dulu!",
                fontFamily = SakuHeadingFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 26.sp,
                color = SakuPrimaryText,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Untuk menyimpan catatan makan, isi kulkas, anggaran, dan rencana makanmu, kamu perlu akun SakuGizi dulu.",
                fontFamily = SakuBodyFontFamily,
                fontSize = 14.sp,
                lineHeight = 23.sp,
                color = SakuSecondaryText,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(20.dp))
            SakuPrimaryButton(
                text = "Masuk ke Akun",
                onClick = { onSelectAuth(AuthMode.Masuk) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            SakuSecondaryButton(
                text = "Daftar Akun Baru",
                onClick = { onSelectAuth(AuthMode.Daftar) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Nanti saja, lanjut pakai Kalkulator",
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 14.sp,
                    color = SakuSecondaryText
                )
            }
        }
    }
}
