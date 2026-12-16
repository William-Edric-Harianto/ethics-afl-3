package com.edric.sakugizi.ui.widget.general

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edric.sakugizi.ui.MainTab
import com.edric.sakugizi.ui.theme.SakuActiveNavText
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuBrandGreen
import com.edric.sakugizi.ui.theme.SakuCanvasBg
import com.edric.sakugizi.ui.theme.SakuCardBorder
import com.edric.sakugizi.ui.theme.SakuCardSurface
import com.edric.sakugizi.ui.theme.SakuGiziTheme
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuInactiveNavText
import com.edric.sakugizi.ui.theme.SakuMintTint
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuWordmarkDot

@Composable
fun SakuTopAppBar(
    onBellClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(SakuCanvasBg)
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SakuMintTint),
                contentAlignment = Alignment.Center
            ) {
                SakuIcon(name = "leaf", tint = SakuBrandGreen, modifier = Modifier.size(20.dp))
            }
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = SakuBrandGreen)) { append("SakuGizi") }
                    withStyle(SpanStyle(color = SakuWordmarkDot)) { append(".") }
                },
                fontFamily = SakuHeadingFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 23.sp,
                letterSpacing = (-1).sp
            )
        }
        Surface(
            onClick = onBellClick,
            shape = CircleShape,
            color = SakuCardSurface,
            border = BorderStroke(1.dp, SakuCardBorder),
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                SakuIcon(name = "bell", tint = SakuPrimaryText, contentDescription = "Lihat pengingat")
            }
        }
    }
}

@Composable
fun SakuBottomNavBar(
    selectedTab: MainTab?,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        color = SakuCardSurface,
        border = BorderStroke(1.dp, SakuCardBorder),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab
                val tint = if (isSelected) SakuActiveNavText else SakuInactiveNavText
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectTab(tab) }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 48.dp, height = 28.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) SakuMintTint else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        SakuIcon(name = tab.label, tint = tint, modifier = Modifier.size(20.dp))
                    }
                    Text(
                        text = tab.label,
                        fontFamily = SakuBodyFontFamily,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 11.sp,
                        color = tint
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF9F5, name = "Top Bar & Bottom Nav Bar")
@Composable
private fun SakuBarsPreview() {
    SakuGiziTheme {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SakuTopAppBar(onBellClick = {})
            SakuBottomNavBar(selectedTab = MainTab.Beranda, onSelectTab = {})
        }
    }
}
