package com.edric.sakugizi.ui.screen.splash

import com.edric.sakugizi.ui.widget.general.PocketLogo

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edric.sakugizi.ui.theme.SakuBodyFontFamily
import com.edric.sakugizi.ui.theme.SakuBrandGreen
import com.edric.sakugizi.ui.theme.SakuCaloriePeachBg
import com.edric.sakugizi.ui.theme.SakuCanvasBg
import com.edric.sakugizi.ui.theme.SakuGiziTheme
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily
import com.edric.sakugizi.ui.theme.SakuMintTint
import com.edric.sakugizi.ui.theme.SakuSplashDot
import kotlinx.coroutines.delay

/**
 * S01 — Splash Screen.
 */
@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(1600L)
        onFinished()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splashDots")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SakuCanvasBg)
    ) {
        // Decorative top-right mint organic blob
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 96.dp, y = (-112).dp)
                .size(width = 288.dp, height = 320.dp)
                .rotate(-24f)
                .clip(RoundedCornerShape(45))
                .background(SakuMintTint)
        )
        // Decorative bottom-left peach organic blob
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
                .padding(horizontal = 28.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(16.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PocketLogo(modifier = Modifier.size(144.dp))
                Spacer(Modifier.height(24.dp))
                Text(
                    text = "SakuGizi",
                    fontFamily = SakuHeadingFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 38.sp,
                    letterSpacing = (-1).sp,
                    color = SakuBrandGreen
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Gizi terjaga, kantong tetap lega",
                    fontFamily = SakuBodyFontFamily,
                    fontSize = 14.sp,
                    color = Color(0xFF68736C),
                    textAlign = TextAlign.Center
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 20.dp)
            ) {
                listOf(0, 180, 360).forEachIndexed { idx, delayMs ->
                    val offsetY by infiniteTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = -5f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 600, delayMillis = delayMs, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "dot$idx"
                    )
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(0, offsetY.dp.roundToPx()) }
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(SakuSplashDot)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "S01 — Splash")
@Composable
private fun SplashScreenPreview() {
    SakuGiziTheme {
        SplashScreen(onFinished = {})
    }
}
