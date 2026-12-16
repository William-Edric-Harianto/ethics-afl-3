package com.edric.sakugizi.ui.screen.onboarding

import com.edric.sakugizi.ui.widget.general.IntroArt
import com.edric.sakugizi.ui.widget.general.SakuIcon
import com.edric.sakugizi.ui.widget.general.SakuPrimaryButton

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuBrandGreen
import com.edric.sakugizi.ui.theme.SakuCaloriePeachBg
import com.edric.sakugizi.ui.theme.SakuCanvasBg
import com.edric.sakugizi.ui.theme.SakuCardSurface
import com.edric.sakugizi.ui.theme.SakuDotActive
import com.edric.sakugizi.ui.theme.SakuDotInactive
import com.edric.sakugizi.ui.theme.SakuGiziTheme
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuMintTint
import com.edric.sakugizi.ui.theme.SakuOnboardingLavender
import com.edric.sakugizi.ui.theme.SakuPrimaryText
import com.edric.sakugizi.ui.theme.SakuSecondaryText
import kotlinx.coroutines.launch

private data class OnboardingSlide(
    val title: String,
    val desc: String,
    val badge: String,
    val tint: Color
)

private val onboardingSlides = listOf(
    OnboardingSlide(
        title = "Hitung Gizi Tanpa Ribet",
        desc = "Cek kalori, karbo, protein, dan lemak dari nama menu atau takaran bahan.",
        badge = "Kenali isi piringmu",
        tint = SakuMintTint
    ),
    OnboardingSlide(
        title = "Atur Kulkas & Anggaran",
        desc = "Pantau stok bahan makanan, estimasi harganya, dan sesuaikan dengan anggaran harianmu.",
        badge = "Lebih hemat, lebih tenang",
        tint = SakuCaloriePeachBg
    ),
    OnboardingSlide(
        title = "Rencana Makan Sesuai Target",
        desc = "Buat jadwal makan harian atau beberapa hari ke depan sesuai kebutuhan tubuhmu.",
        badge = "Langkah kecil, kebiasaan baik",
        tint = SakuOnboardingLavender
    )
)

/**
 * S02, S03, S04 — Onboarding 3-Slide Tour with HorizontalPager.
 */
@Composable
fun OnboardingScreen(
    onComplete: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { onboardingSlides.size })
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SakuCanvasBg)
    ) {
        // Decorative organic blobs matching Splash
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 96.dp, y = (-112).dp)
                .size(width = 288.dp, height = 320.dp)
                .rotate(-24f)
                .clip(RoundedCornerShape(45))
                .background(SakuMintTint)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-160).dp, y = 128.dp)
                .size(320.dp)
                .clip(RoundedCornerShape(43))
                .background(SakuCaloriePeachBg)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SakuIcon(name = "leaf", tint = SakuBrandGreen, modifier = Modifier.size(20.dp))
                    Text(
                        text = "SakuGizi",
                        fontFamily = SakuHeadingFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = SakuBrandGreen
                    )
                }
                Box(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onComplete)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Lewati",
                        fontFamily = SakuBodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = Color(0xFF5C6F61)
                    )
                }
            }

            // Center Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                val slide = onboardingSlides[page]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(236.dp)
                                .rotate(-12f)
                                .clip(RoundedCornerShape(46))
                                .background(slide.tint)
                        )
                        IntroArt(slide = page)
                    }
                    Spacer(Modifier.height(28.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SakuCardSurface)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = slide.badge,
                            fontFamily = SakuBodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = Color(0xFF537458)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = slide.title,
                        fontFamily = SakuHeadingFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 28.sp,
                        lineHeight = 35.sp,
                        letterSpacing = (-0.6).sp,
                        color = SakuPrimaryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = slide.desc,
                        fontFamily = SakuBodyFontFamily,
                        fontSize = 14.sp,
                        lineHeight = 24.sp,
                        color = SakuSecondaryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }

            // Footer
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 24.dp)
                ) {
                    repeat(onboardingSlides.size) { idx ->
                        val active = pagerState.currentPage == idx
                        val width by animateDpAsState(
                            targetValue = if (active) 28.dp else 8.dp,
                            label = "indicatorWidth"
                        )
                        Box(
                            modifier = Modifier
                                .width(width)
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(if (active) SakuDotActive else SakuDotInactive)
                        )
                    }
                }

                val isLast = pagerState.currentPage == onboardingSlides.lastIndex
                SakuPrimaryButton(
                    text = if (isLast) "Mulai Sekarang" else "Lanjut",
                    trailingIcon = "arrow",
                    onClick = {
                        if (isLast) {
                            onComplete()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Mulai tanpa akun. Pelan-pelan saja, ya.",
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 12.sp,
                    color = Color(0xFF637067),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "S02-S04 — Onboarding")
@Composable
private fun OnboardingScreenPreview() {
    SakuGiziTheme {
        OnboardingScreen(onComplete = {})
    }
}
