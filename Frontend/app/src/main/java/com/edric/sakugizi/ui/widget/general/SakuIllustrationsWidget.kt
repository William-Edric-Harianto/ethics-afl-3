package com.edric.sakugizi.ui.widget.general

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edric.sakugizi.ui.theme.SakuBellDot
import com.edric.sakugizi.ui.theme.SakuHeadingFontFamily

fun sakuIconVector(name: String): ImageVector = when (name) {
    "Beranda" -> Icons.Outlined.Home
    "Hitung" -> Icons.Outlined.Calculate
    "Rencana" -> Icons.Outlined.CalendarMonth
    "Kulkas" -> Icons.Outlined.Kitchen
    "Profil" -> Icons.Outlined.Person
    "plus" -> Icons.Rounded.Add
    "arrow" -> Icons.AutoMirrored.Rounded.KeyboardArrowRight
    "back" -> Icons.AutoMirrored.Rounded.KeyboardArrowLeft
    "bell" -> Icons.Outlined.Notifications
    "wallet" -> Icons.Outlined.AccountBalanceWallet
    "fire" -> Icons.Outlined.LocalFireDepartment
    "leaf" -> Icons.Outlined.Eco
    "clock" -> Icons.Outlined.Schedule
    "check" -> Icons.Rounded.Check
    "search" -> Icons.Rounded.Search
    "heart" -> Icons.Outlined.FavoriteBorder
    "edit" -> Icons.Outlined.Edit
    "trash" -> Icons.Outlined.DeleteOutline
    "trendDown" -> Icons.AutoMirrored.Rounded.TrendingDown
    "trendUp" -> Icons.AutoMirrored.Rounded.TrendingUp
    "balance" -> Icons.Rounded.SwapHoriz
    "bolt" -> Icons.Outlined.Bolt
    else -> Icons.Outlined.Eco
}

@Composable
fun SakuIcon(
    name: String,
    modifier: Modifier = Modifier.size(20.dp),
    tint: Color = LocalContentColor.current,
    contentDescription: String? = null
) {
    if (name == "bell") {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(21.dp)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-1).dp, y = 1.dp)
                    .size(8.dp)
                    .background(SakuBellDot, CircleShape)
            )
        }
    } else {
        Icon(
            imageVector = sakuIconVector(name),
            contentDescription = contentDescription,
            tint = tint,
            modifier = modifier
        )
    }
}

/**
 * Splash Screen hero logo (PocketLogo) â€” smiling mint wallet with green sprout and rice bowl.
 */
@Composable
fun PocketLogo(modifier: Modifier = Modifier.size(144.dp)) {
    Canvas(modifier = modifier) {
        val sx = size.width / 160f
        val sy = size.height / 160f

        // Soft rounded mint container
        drawRoundRect(
            color = Color(0xFFE8F6EE),
            topLeft = Offset(8f * sx, 8f * sy),
            size = Size(144f * sx, 144f * sy),
            cornerRadius = CornerRadius(45f * sx, 45f * sy)
        )

        // Sprout stem & leaves
        drawLine(
            color = Color(0xFF4C996C),
            start = Offset(79f * sx, 54f * sy),
            end = Offset(79f * sx, 30f * sy),
            strokeWidth = 3.5f * sx,
            cap = StrokeCap.Round
        )
        val leftLeaf = Path().apply {
            moveTo(79f * sx, 37f * sy)
            cubicTo(53f * sx, 40f * sy, 46f * sx, 19f * sy, 50f * sx, 16f * sy)
            cubicTo(71f * sx, 15f * sy, 79f * sx, 28f * sy, 79f * sx, 37f * sy)
            close()
        }
        drawPath(leftLeaf, color = Color(0xFF76B987))
        drawPath(leftLeaf, color = Color(0xFF4C996C), style = Stroke(width = 2.8f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round))

        val rightLeaf = Path().apply {
            moveTo(80f * sx, 31f * sy)
            cubicTo(82f * sx, 14f * sy, 98f * sx, 10f * sy, 110f * sx, 15f * sy)
            cubicTo(110f * sx, 31f * sy, 94f * sx, 36f * sy, 80f * sx, 31f * sy)
            close()
        }
        drawPath(rightLeaf, color = Color(0xFF76B987))
        drawPath(rightLeaf, color = Color(0xFF4C996C), style = Stroke(width = 2.8f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round))

        // Wallet top flap
        val flap = Path().apply {
            moveTo(39f * sx, 58f * sy)
            lineTo(110f * sx, 43f * sy)
            lineTo(110f * sx, 65f * sy)
            lineTo(39f * sx, 65f * sy)
            close()
        }
        drawPath(flap, color = Color(0xFFA7D5AC))
        drawPath(flap, color = Color(0xFF358A5E), style = Stroke(width = 3f * sx, join = StrokeJoin.Round))

        // Wallet body
        drawRoundRect(
            color = Color(0xFF81BF91),
            topLeft = Offset(29f * sx, 56f * sy),
            size = Size(100f * sx, 76f * sy),
            cornerRadius = CornerRadius(22f * sx, 22f * sy)
        )
        drawRoundRect(
            color = Color(0xFF358A5E),
            topLeft = Offset(29f * sx, 56f * sy),
            size = Size(100f * sx, 76f * sy),
            cornerRadius = CornerRadius(22f * sx, 22f * sy),
            style = Stroke(width = 3f * sx)
        )

        // Wallet clasp
        drawRoundRect(
            color = Color(0xFFCCE6AD),
            topLeft = Offset(98f * sx, 80f * sy),
            size = Size(34f * sx, 27f * sy),
            cornerRadius = CornerRadius(13.5f * sx, 13.5f * sy)
        )
        drawRoundRect(
            color = Color(0xFF358A5E),
            topLeft = Offset(98f * sx, 80f * sy),
            size = Size(34f * sx, 27f * sy),
            cornerRadius = CornerRadius(13.5f * sx, 13.5f * sy),
            style = Stroke(width = 3f * sx)
        )
        drawCircle(color = Color(0xFF358A5E), radius = 3.5f * sx, center = Offset(115f * sx, 93.5f * sy))

        // Smiling eyes & mouth
        drawLine(Color(0xFF315940), Offset(48f * sx, 86f * sy), Offset(48f * sx, 91f * sy), strokeWidth = 3.5f * sx, cap = StrokeCap.Round)
        drawLine(Color(0xFF315940), Offset(87f * sx, 86f * sy), Offset(87f * sx, 91f * sy), strokeWidth = 3.5f * sx, cap = StrokeCap.Round)
        val smile = Path().apply {
            moveTo(61f * sx, 93f * sy)
            quadraticTo(67.5f * sx, 102f * sy, 74f * sx, 93f * sy)
        }
        drawPath(smile, Color(0xFF315940), style = Stroke(width = 3.2f * sx, cap = StrokeCap.Round))

        // Rosy cheeks
        drawOval(Color(0xFFF3BFAA), Offset(39f * sx, 95f * sy), Size(12f * sx, 6f * sy))
        drawOval(Color(0xFFF3BFAA), Offset(84f * sx, 95f * sy), Size(12f * sx, 6f * sy))

        // Mini rice bowl motif
        val riceMound = Path().apply {
            moveTo(55f * sx, 112f * sy)
            quadraticTo(55f * sx, 96f * sy, 69f * sx, 96f * sy)
            quadraticTo(84f * sx, 96f * sy, 84f * sx, 112f * sy)
            close()
        }
        drawPath(riceMound, Color(0xFFFFFDF0))
        val bowl = Path().apply {
            moveTo(51f * sx, 110f * sy)
            lineTo(88f * sx, 110f * sy)
            quadraticTo(86f * sx, 127f * sy, 70f * sx, 127f * sy)
            quadraticTo(53f * sx, 127f * sy, 51f * sx, 110f * sy)
            close()
        }
        drawPath(bowl, Color(0xFFFFF0D5))
        drawLine(Color(0xFFD4B980), Offset(53f * sx, 112f * sy), Offset(86f * sx, 112f * sy), strokeWidth = 2f * sx)
    }
}

/**
 * Saku smiling avocado mascot with sparkle.
 */
@Composable
fun SakuMascot(
    small: Boolean = false,
    modifier: Modifier = Modifier
) {
    val sizeMod = if (small) Modifier.size(48.dp) else Modifier.size(width = 112.dp, height = 128.dp)
    Canvas(modifier = modifier.then(sizeMod)) {
        val sx = size.width / 140f
        val sy = size.height / 150f

        // Ground shadow
        drawOval(Color(0xFFCFE7D3), Offset(35f * sx, 133f * sy), Size(80f * sx, 10f * sy))

        // Top sprout leaf
        val leaf = Path().apply {
            moveTo(68f * sx, 24f * sy)
            cubicTo(62f * sx, 5f * sy, 83f * sx, 3f * sy, 92f * sx, 8f * sy)
            cubicTo(89f * sx, 23f * sy, 76f * sx, 25f * sy, 68f * sx, 24f * sy)
            close()
        }
        drawPath(leaf, Color(0xFF4C9865))

        // Little arms and legs
        drawLine(Color(0xFF38845A), Offset(24f * sx, 96f * sy), Offset(12f * sx, 89f * sy), strokeWidth = 5f * sx, cap = StrokeCap.Round)
        drawLine(Color(0xFF38845A), Offset(115f * sx, 95f * sy), Offset(127f * sx, 85f * sy), strokeWidth = 5f * sx, cap = StrokeCap.Round)
        drawLine(Color(0xFF38845A), Offset(54f * sx, 131f * sy), Offset(51f * sx, 141f * sy), strokeWidth = 5f * sx, cap = StrokeCap.Round)
        drawLine(Color(0xFF38845A), Offset(91f * sx, 131f * sy), Offset(95f * sx, 141f * sy), strokeWidth = 5f * sx, cap = StrokeCap.Round)

        // Outer dark-green avocado body
        val outerBody = Path().apply {
            moveTo(68f * sx, 26f * sy)
            cubicTo(44f * sx, 21f * sy, 40f * sx, 54f * sy, 25f * sx, 78f * sy)
            cubicTo(3f * sx, 118f * sy, 37f * sx, 137f * sy, 72f * sx, 135f * sy)
            cubicTo(115f * sx, 133f * sy, 129f * sx, 113f * sy, 112f * sx, 78f * sy)
            cubicTo(99f * sx, 52f * sy, 94f * sx, 23f * sy, 68f * sx, 26f * sy)
            close()
        }
        drawPath(outerBody, Color(0xFF38845A))

        // Inner light-green flesh
        val innerBody = Path().apply {
            moveTo(67f * sx, 33f * sy)
            cubicTo(50f * sx, 30f * sy, 47f * sx, 59f * sy, 34f * sx, 83f * sy)
            cubicTo(17f * sx, 115f * sy, 43f * sx, 129f * sy, 73f * sx, 127f * sy)
            cubicTo(105f * sx, 126f * sy, 121f * sx, 110f * sy, 104f * sx, 81f * sy)
            cubicTo(92f * sx, 60f * sy, 89f * sx, 32f * sy, 67f * sx, 33f * sy)
            close()
        }
        drawPath(innerBody, Color(0xFFCCE5A2))

        // Avocado pit & highlight
        drawOval(Color(0xFFB77B4E), Offset(47f * sx, 77f * sy), Size(48f * sx, 46f * sy))
        drawOval(Color(0xFFCB9567), Offset(54f * sx, 82f * sy), Size(24f * sx, 22f * sy))

        // Eyes & smile
        drawLine(Color(0xFF355341), Offset(50f * sx, 68f * sy), Offset(50f * sx, 72f * sy), strokeWidth = 3.2f * sx, cap = StrokeCap.Round)
        drawLine(Color(0xFF355341), Offset(87f * sx, 68f * sy), Offset(87f * sx, 72f * sy), strokeWidth = 3.2f * sx, cap = StrokeCap.Round)
        val smile = Path().apply {
            moveTo(64f * sx, 74f * sy)
            quadraticTo(70f * sx, 82f * sy, 76f * sx, 74f * sy)
        }
        drawPath(smile, Color(0xFF355341), style = Stroke(width = 3f * sx, cap = StrokeCap.Round))

        // Rosy cheeks
        drawOval(Color(0xFFF1B6A3), Offset(37f * sx, 75f * sy), Size(14f * sx, 8f * sy))
        drawOval(Color(0xFFF1B6A3), Offset(87f * sx, 75f * sy), Size(14f * sx, 8f * sy))

        // Golden sparkle
        val star = Path().apply {
            moveTo(117f * sx, 38f * sy)
            lineTo(119f * sx, 43f * sy)
            lineTo(124f * sx, 45f * sy)
            lineTo(119f * sx, 47f * sy)
            lineTo(117f * sx, 52f * sy)
            lineTo(115f * sx, 47f * sy)
            lineTo(110f * sx, 45f * sy)
            lineTo(115f * sx, 43f * sy)
            close()
        }
        drawPath(star, Color(0xFFEEBC63))
    }
}

/**
 * FoodArt illustration â€” 6 kinds: meal, rice, chicken, veg, egg, banana.
 */
@Composable
fun FoodArt(
    kind: String = "meal",
    large: Boolean = false,
    sizeDp: Dp? = null,
    modifier: Modifier = Modifier
) {
    val targetSize = sizeDp ?: if (large) 112.dp else 56.dp
    Canvas(modifier = modifier.size(targetSize)) {
        val sx = size.width / 100f
        val sy = size.height / 100f

        // Shadow
        drawOval(Color(0xFFD9E3CC), Offset(14f * sx, 71f * sy), Size(72f * sx, 12f * sy))

        if (kind == "banana") {
            val banana = Path().apply {
                moveTo(26f * sx, 22f * sy)
                cubicTo(18f * sx, 69f * sy, 49f * sx, 88f * sy, 77f * sx, 49f * sy)
                cubicTo(47f * sx, 67f * sy, 34f * sx, 48f * sy, 32f * sx, 25f * sy)
                close()
            }
            drawPath(banana, Color(0xFFF6D46B))
            drawLine(Color(0xFF8B7245), Offset(26f * sx, 23f * sy), Offset(33f * sx, 26f * sy), strokeWidth = 5f * sx, cap = StrokeCap.Round)
        } else {
            // Plate
            drawOval(Color(0xFFE0E9D7), Offset(6f * sx, 25f * sy), Size(88f * sx, 58f * sy))
            drawOval(Color(0xFFFFFDF6), Offset(10f * sx, 23f * sy), Size(80f * sx, 54f * sy))

            if (kind == "meal" || kind == "rice") {
                val rice = Path().apply {
                    moveTo(17f * sx, 55f * sy)
                    cubicTo(15f * sx, 21f * sy, 62f * sx, 15f * sy, 63f * sx, 50f * sy)
                    lineTo(59f * sx, 62f * sy)
                    lineTo(28f * sx, 64f * sy)
                    close()
                }
                drawPath(rice, Color(0xFFF5EBD8))
                drawLine(Color(0xFFDCD0B8), Offset(28f * sx, 43f * sy), Offset(31f * sx, 39f * sy), strokeWidth = 2f * sx, cap = StrokeCap.Round)
                drawLine(Color(0xFFDCD0B8), Offset(40f * sx, 39f * sy), Offset(43f * sx, 36f * sy), strokeWidth = 2f * sx, cap = StrokeCap.Round)
                drawLine(Color(0xFFDCD0B8), Offset(40f * sx, 52f * sy), Offset(44f * sx, 50f * sy), strokeWidth = 2f * sx, cap = StrokeCap.Round)
            }

            if (kind == "meal" || kind == "chicken") {
                val chicken = Path().apply {
                    moveTo(52f * sx, 49f * sy)
                    cubicTo(46f * sx, 37f * sy, 62f * sx, 20f * sy, 77f * sx, 31f * sy)
                    cubicTo(92f * sx, 42f * sy, 89f * sx, 60f * sy, 73f * sx, 63f * sy)
                    close()
                }
                drawPath(chicken, Color(0xFFCD8B4C))
                drawLine(Color(0xFFE4AA64), Offset(61f * sx, 37f * sy), Offset(70f * sx, 54f * sy), strokeWidth = 3f * sx, cap = StrokeCap.Round)
                drawLine(Color(0xFFE4AA64), Offset(67f * sx, 34f * sy), Offset(76f * sx, 51f * sy), strokeWidth = 3f * sx, cap = StrokeCap.Round)
            }

            if (kind == "meal" || kind == "veg") {
                val leafBase = Path().apply {
                    moveTo(37f * sx, 64f * sy)
                    lineTo(54f * sx, 50f * sy)
                    lineTo(70f * sx, 63f * sy)
                    lineTo(56f * sx, 73f * sy)
                    close()
                }
                drawPath(leafBase, Color(0xFF6BA86C))
                drawCircle(Color(0xFF80B676), 10f * sx, Offset(39f * sx, 61f * sy))
                drawCircle(Color(0xFF65A16B), 9f * sx, Offset(53f * sx, 66f * sy))
                drawCircle(Color(0xFF9AC37C), 7f * sx, Offset(67f * sx, 69f * sy))
                val carrot = Path().apply {
                    moveTo(66f * sx, 54f * sy)
                    lineTo(76f * sx, 47f * sy)
                    lineTo(80f * sx, 56f * sy)
                    lineTo(70f * sx, 62f * sy)
                    close()
                }
                drawPath(carrot, Color(0xFFED9C65))
            }

            if (kind == "egg") {
                val eggWhite = Path().apply {
                    moveTo(26f * sx, 35f * sy)
                    cubicTo(39f * sx, 19f * sy, 69f * sx, 26f * sy, 75f * sx, 45f * sy)
                    cubicTo(81f * sx, 64f * sy, 68f * sx, 71f * sy, 48f * sx, 69f * sy)
                    cubicTo(28f * sx, 67f * sy, 11f * sx, 51f * sy, 26f * sx, 35f * sy)
                    close()
                }
                drawPath(eggWhite, Color(0xFFFFF6DC))
                drawPath(eggWhite, Color(0xFFE8DABC), style = Stroke(width = 1.8f * sx))
                drawCircle(Color(0xFFF3BD53), 15f * sx, Offset(50f * sx, 48f * sy))
            }
        }
    }
}

/**
 * Onboarding & Empty State illustrations (IntroArt):
 * 0 = Food scale (250 g) & smiling rice bowl
 * 1 = Open mini-fridge with eggs, carrot, veggies & Rp coin
 * 2 = Lavender meal calendar with checkmarks & healthy plate
 */
@Composable
fun IntroArt(
    slide: Int,
    modifier: Modifier = Modifier.size(width = 270.dp, height = 234.dp)
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val sx = size.width / 300f
            val sy = size.height / 260f

            // Ground shadow
            drawOval(Color(0xFFDFE6D6), Offset(51f * sx, 226f * sy), Size(198f * sx, 16f * sy))

            when (slide) {
                0 -> {
                    // Digital food scale
                    drawRoundRect(
                        color = Color(0xFFB8D9C1),
                        topLeft = Offset(55f * sx, 139f * sy),
                        size = Size(190f * sx, 84f * sy),
                        cornerRadius = CornerRadius(23f * sx, 23f * sy)
                    )
                    drawRoundRect(
                        color = Color(0xFF83B494),
                        topLeft = Offset(55f * sx, 139f * sy),
                        size = Size(190f * sx, 84f * sy),
                        cornerRadius = CornerRadius(23f * sx, 23f * sy),
                        style = Stroke(width = 3f * sx)
                    )
                    drawRoundRect(
                        color = Color(0xFFF5FAF0),
                        topLeft = Offset(115f * sx, 166f * sy),
                        size = Size(70f * sx, 35f * sy),
                        cornerRadius = CornerRadius(10f * sx, 10f * sy)
                    )
                    // Rice mound
                    val rice = Path().apply {
                        moveTo(83f * sx, 94f * sy)
                        cubicTo(81f * sx, 57f * sy, 120f * sx, 50f * sy, 138f * sx, 65f * sy)
                        cubicTo(153f * sx, 32f * sy, 201f * sx, 45f * sy, 206f * sx, 94f * sy)
                        close()
                    }
                    drawPath(rice, Color(0xFFFFFDF5))
                    // Rice grains
                    drawLine(Color(0xFFDED7BF), Offset(99f * sx, 78f * sy), Offset(106f * sx, 74f * sy), strokeWidth = 3f * sx, cap = StrokeCap.Round)
                    drawLine(Color(0xFFDED7BF), Offset(129f * sx, 86f * sy), Offset(135f * sx, 83f * sy), strokeWidth = 3f * sx, cap = StrokeCap.Round)
                    drawLine(Color(0xFFDED7BF), Offset(167f * sx, 75f * sy), Offset(174f * sx, 71f * sy), strokeWidth = 3f * sx, cap = StrokeCap.Round)

                    // Broccoli sprig
                    val broccoli = Path().apply {
                        moveTo(199f * sx, 80f * sy)
                        cubicTo(192f * sx, 55f * sy, 211f * sx, 40f * sy, 224f * sx, 49f * sy)
                        cubicTo(235f * sx, 29f * sy, 257f * sx, 46f * sy, 245f * sx, 61f * sy)
                        cubicTo(255f * sx, 71f * sy, 241f * sx, 83f * sy, 222f * sx, 77f * sy)
                        lineTo(215f * sx, 102f * sy)
                        close()
                    }
                    drawPath(broccoli, Color(0xFF84B77F))
                    drawPath(broccoli, Color(0xFF609967), style = Stroke(width = 3f * sx, join = StrokeJoin.Round))

                    // Bowl body
                    val bowl = Path().apply {
                        moveTo(65f * sx, 95f * sy)
                        lineTo(235f * sx, 95f * sy)
                        quadraticTo(230f * sx, 165f * sy, 150f * sx, 165f * sy)
                        quadraticTo(70f * sx, 165f * sy, 65f * sx, 95f * sy)
                        close()
                    }
                    drawPath(bowl, Color(0xFFFFF5E3))
                    drawPath(bowl, Color(0xFFDACDAC), style = Stroke(width = 3f * sx, join = StrokeJoin.Round))

                    // Bowl smiling face
                    drawLine(Color(0xFF6B6650), Offset(122f * sx, 119f * sy), Offset(122f * sx, 123f * sy), strokeWidth = 3f * sx, cap = StrokeCap.Round)
                    drawLine(Color(0xFF6B6650), Offset(177f * sx, 119f * sy), Offset(177f * sx, 123f * sy), strokeWidth = 3f * sx, cap = StrokeCap.Round)
                    val smile = Path().apply {
                        moveTo(140f * sx, 125f * sy)
                        quadraticTo(150f * sx, 135f * sy, 160f * sx, 125f * sy)
                    }
                    drawPath(smile, Color(0xFF6B6650), style = Stroke(width = 3f * sx, cap = StrokeCap.Round))
                    drawOval(Color(0xFFF1C3B2), Offset(108f * sx, 128f * sy), Size(16f * sx, 8f * sy))
                    drawOval(Color(0xFFF1C3B2), Offset(175f * sx, 128f * sy), Size(16f * sx, 8f * sy))
                }

                1 -> {
                    // Fridge body
                    drawRoundRect(
                        color = Color(0xFFB5D4C8),
                        topLeft = Offset(79f * sx, 35f * sy),
                        size = Size(128f * sx, 195f * sy),
                        cornerRadius = CornerRadius(20f * sx, 20f * sy)
                    )
                    drawRoundRect(
                        color = Color(0xFF74A991),
                        topLeft = Offset(79f * sx, 35f * sy),
                        size = Size(128f * sx, 195f * sy),
                        cornerRadius = CornerRadius(20f * sx, 20f * sy),
                        style = Stroke(width = 3f * sx)
                    )
                    drawRoundRect(
                        color = Color(0xFFF7FBEF),
                        topLeft = Offset(91f * sx, 48f * sy),
                        size = Size(103f * sx, 167f * sy),
                        cornerRadius = CornerRadius(10f * sx, 10f * sy)
                    )
                    // Shelves
                    drawLine(Color(0xFFBBD3B7), Offset(94f * sx, 109f * sy), Offset(191f * sx, 109f * sy), strokeWidth = 5f * sx)
                    drawLine(Color(0xFFBBD3B7), Offset(94f * sx, 169f * sy), Offset(191f * sx, 169f * sy), strokeWidth = 5f * sx)
                    // Open door
                    val door = Path().apply {
                        moveTo(98f * sx, 48f * sy)
                        lineTo(49f * sx, 65f * sy)
                        lineTo(49f * sx, 217f * sy)
                        lineTo(98f * sx, 214f * sy)
                        close()
                    }
                    drawPath(door, Color(0xFFD8E6D6))
                    drawPath(door, Color(0xFF90B79C), style = Stroke(width = 3f * sx, join = StrokeJoin.Round))
                    drawLine(Color(0xFF75A188), Offset(65f * sx, 116f * sy), Offset(65f * sx, 142f * sy), strokeWidth = 5f * sx, cap = StrokeCap.Round)

                    // Eggs
                    drawOval(Color(0xFFF5E5C2), Offset(107f * sx, 71f * sy), Size(24f * sx, 34f * sy))
                    drawOval(Color(0xFFF7EDDA), Offset(135f * sx, 71f * sy), Size(24f * sx, 34f * sy))

                    // Carrot
                    val carrot = Path().apply {
                        moveTo(168f * sx, 144f * sy)
                        lineTo(154f * sx, 123f * sy)
                        lineTo(181f * sx, 119f * sy)
                        close()
                    }
                    drawPath(carrot, Color(0xFFEFA374))
                    drawLine(Color(0xFF70A673), Offset(164f * sx, 124f * sy), Offset(173f * sx, 103f * sy), strokeWidth = 6f * sx, cap = StrokeCap.Round)
                    drawLine(Color(0xFF70A673), Offset(164f * sx, 119f * sy), Offset(177f * sx, 106f * sy), strokeWidth = 6f * sx, cap = StrokeCap.Round)

                    // Veggie drawer
                    drawRoundRect(
                        color = Color(0xFFB2CC8D),
                        topLeft = Offset(108f * sx, 182f * sy),
                        size = Size(63f * sx, 22f * sy),
                        cornerRadius = CornerRadius(8f * sx, 8f * sy)
                    )

                    // Little smile inside top shelf
                    drawLine(Color(0xFF59866B), Offset(117f * sx, 54f * sy), Offset(117f * sx, 58f * sy), strokeWidth = 2.5f * sx, cap = StrokeCap.Round)
                    drawLine(Color(0xFF59866B), Offset(140f * sx, 54f * sy), Offset(140f * sx, 58f * sy), strokeWidth = 2.5f * sx, cap = StrokeCap.Round)
                    val smile = Path().apply {
                        moveTo(123f * sx, 60f * sy)
                        quadraticTo(128f * sx, 65f * sy, 133f * sx, 60f * sy)
                    }
                    drawPath(smile, Color(0xFF59866B), style = Stroke(width = 2.5f * sx, cap = StrokeCap.Round))

                    // Golden Rp coin
                    drawCircle(Color(0xFFF5D791), 34f * sx, Offset(222f * sx, 193f * sy))
                    drawCircle(Color(0xFFE0B563), 34f * sx, Offset(222f * sx, 193f * sy), style = Stroke(width = 3f * sx))
                }

                else -> {
                    // Calendar body
                    drawRoundRect(
                        color = Color(0xFFFFFDF8),
                        topLeft = Offset(42f * sx, 50f * sy),
                        size = Size(217f * sx, 167f * sy),
                        cornerRadius = CornerRadius(21f * sx, 21f * sy)
                    )
                    drawRoundRect(
                        color = Color(0xFFD3C6DF),
                        topLeft = Offset(42f * sx, 50f * sy),
                        size = Size(217f * sx, 167f * sy),
                        cornerRadius = CornerRadius(21f * sx, 21f * sy),
                        style = Stroke(width = 3f * sx)
                    )
                    // Lavender header
                    val header = Path().apply {
                        moveTo(43f * sx, 75f * sy)
                        quadraticTo(43f * sx, 50f * sy, 66f * sx, 50f * sy)
                        lineTo(236f * sx, 50f * sy)
                        quadraticTo(259f * sx, 50f * sy, 259f * sx, 75f * sy)
                        lineTo(259f * sx, 96f * sy)
                        lineTo(43f * sx, 96f * sy)
                        close()
                    }
                    drawPath(header, Color(0xFFD7CAE8))

                    // Calendar rings
                    drawLine(Color(0xFFA58BBD), Offset(91f * sx, 38f * sy), Offset(91f * sx, 67f * sy), strokeWidth = 9f * sx, cap = StrokeCap.Round)
                    drawLine(Color(0xFFA58BBD), Offset(209f * sx, 38f * sy), Offset(209f * sx, 67f * sy), strokeWidth = 9f * sx, cap = StrokeCap.Round)

                    // Grid cells
                    for (row in 0..2) {
                        for (col in 0..4) {
                            drawRoundRect(
                                color = if ((row + col) % 3 == 0) Color(0xFFD5E9C9) else Color(0xFFF0ECF4),
                                topLeft = Offset((61 + col * 36) * sx, (111 + row * 30) * sy),
                                size = Size(25f * sx, 21f * sy),
                                cornerRadius = CornerRadius(6f * sx, 6f * sy)
                            )
                        }
                    }

                    // Checkmarks
                    val check1 = Path().apply {
                        moveTo(99f * sx, 150f * sy)
                        lineTo(104f * sx, 155f * sy)
                        lineTo(114f * sx, 143f * sy)
                    }
                    drawPath(check1, Color(0xFF6C9E72), style = Stroke(width = 3f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    val check2 = Path().apply {
                        moveTo(172f * sx, 180f * sy)
                        lineTo(177f * sx, 185f * sy)
                        lineTo(187f * sx, 173f * sy)
                    }
                    drawPath(check2, Color(0xFF6C9E72), style = Stroke(width = 3f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round))

                    // Healthy plate at bottom-right
                    drawOval(Color(0xFFE3EAD6), Offset(194f * sx, 191f * sy), Size(80f * sx, 40f * sy))
                    drawOval(Color(0xFFFFF8E9), Offset(200f * sx, 191f * sy), Size(68f * sx, 32f * sy))
                    drawCircle(Color(0xFFF1CE76), 13f * sx, Offset(222f * sx, 206f * sy))
                    drawCircle(Color(0xFF8CB483), 9f * sx, Offset(247f * sx, 202f * sy))
                    drawCircle(Color(0xFF7FA778), 7f * sx, Offset(253f * sx, 215f * sy))
                }
            }

            // Decorative sparkle & dots
            val sparkle = Path().apply {
                moveTo(40f * sx, 52f * sy)
                lineTo(43f * sx, 60f * sy)
                lineTo(51f * sx, 63f * sy)
                lineTo(43f * sx, 66f * sy)
                lineTo(40f * sx, 74f * sy)
                lineTo(37f * sx, 66f * sy)
                lineTo(29f * sx, 63f * sy)
                lineTo(37f * sx, 60f * sy)
                close()
            }
            drawPath(sparkle, Color(0xFFEAC675))
            drawCircle(Color(0xFFF0C2AC), 5f * sx, Offset(265f * sx, 111f * sy))
            drawCircle(Color(0xFFA5C9A1), 4f * sx, Offset(50f * sx, 188f * sy))
        }

        // Crisp text overlays inside scale ("250 g") or Rp coin ("Rp")
        if (slide == 0) {
            Text(
                text = "250 g",
                fontFamily = SakuHeadingFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = Color(0xFF4F7C5A),
                modifier = Modifier.offset(y = 48.dp)
            )
        } else if (slide == 1) {
            Text(
                text = "Rp",
                fontFamily = SakuHeadingFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 21.sp,
                color = Color(0xFF8F6A29),
                modifier = Modifier.offset(x = 65.dp, y = 57.dp)
            )
        }
    }
}
