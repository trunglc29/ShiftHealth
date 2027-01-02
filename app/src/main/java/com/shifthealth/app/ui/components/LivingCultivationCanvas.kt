package com.shifthealth.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.shifthealth.app.R
import com.shifthealth.app.ui.theme.LocalGardenColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@DrawableRes
private fun rtocStageDrawable(visualTier: Int, isInkWash: Boolean): Int {
    val safe = visualTier.coerceIn(0, 8)
    return if (isInkWash) {
        when (safe) {
            0 -> R.drawable.rtoc_ink_0
            1 -> R.drawable.rtoc_ink_1
            2 -> R.drawable.rtoc_ink_2
            3 -> R.drawable.rtoc_ink_3
            4 -> R.drawable.rtoc_ink_4
            5 -> R.drawable.rtoc_ink_5
            6 -> R.drawable.rtoc_ink_6
            7 -> R.drawable.rtoc_ink_7
            else -> R.drawable.rtoc_ink_8
        }
    } else {
        when (safe) {
            0 -> R.drawable.rtoc_sandbox_0
            1 -> R.drawable.rtoc_sandbox_1
            2 -> R.drawable.rtoc_sandbox_2
            3 -> R.drawable.rtoc_sandbox_3
            4 -> R.drawable.rtoc_sandbox_4
            5 -> R.drawable.rtoc_sandbox_5
            6 -> R.drawable.rtoc_sandbox_6
            7 -> R.drawable.rtoc_sandbox_7
            else -> R.drawable.rtoc_sandbox_8
        }
    }
}

/**
 * Dual-Style Seo Eun-hyun 9-Realm Visual Stage:
 * - [isInkWash] == true  -> "RTOC" (Hand-drawn sumi-e ink-wash watercolor on hanji paper)
 * - [isInkWash] == false -> "RTOC Cultivation" (Cozy flat-vector Sandbox diorama)
 *
 * Layer 5 ambient spirit motes & falling petals are isolated in an independent leaf composable
 * that stops 100% when Activity is not RESUMED or animationsEnabled == false.
 */
@Composable
fun LivingCultivationCanvas(
    visualTier: Int,
    isInkWash: Boolean = false,
    weeklyWorkoutsDone: Int = 0,
    weeklyWorkoutGoal: Int = 4,
    goodSleepStreak: Int = 0,
    isWorkoutDoneToday: Boolean = false,
    isLatestSleepGood: Boolean = false,
    isMindDisturbed: Boolean = false,
    animationsEnabled: Boolean = true,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isDark = LocalGardenColors.current.isDark
    val safeTier = visualTier.coerceIn(0, 8)
    val drawableRes = rtocStageDrawable(safeTier, isInkWash)

    val workoutRatio = if (weeklyWorkoutGoal > 0) {
        (weeklyWorkoutsDone.toFloat() / weeklyWorkoutGoal.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val sleepRatio = (goodSleepStreak.toFloat() / 4f).coerceIn(0f, 1f)
    val vitalityRatio = (workoutRatio * 0.60f + sleepRatio * 0.40f +
        (if (isWorkoutDoneToday) 0.12f else 0f) +
        (if (isLatestSleepGood) 0.08f else 0f)).coerceIn(0f, 1f)
    val litRunesCount = when {
        vitalityRatio >= 0.90f -> 4
        vitalityRatio >= 0.65f -> 3
        vitalityRatio >= 0.40f -> 2
        vitalityRatio >= 0.20f -> 1
        else -> 0
    }

    Box(modifier = modifier) {
        // Layers 1-4: High-craft 9-stage Seo Eun-hyun artwork (Ink-Wash or Sandbox)
        Crossfade(
            targetState = drawableRes,
            animationSpec = tween(durationMillis = 360),
            label = "rtoc_stage_artwork"
        ) { resId ->
            Image(
                painter = painterResource(id = resId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Static subtle bottom/edge vignette + 4 daily goal star runes + Mind Disturbance mist
        RtocStaticHudOverlay(
            isDark = isDark,
            isInkWash = isInkWash,
            litRunesCount = litRunesCount,
            isMindDisturbed = isMindDisturbed,
            compact = compact,
            modifier = Modifier.fillMaxSize()
        )

        // Layer 5: Isolated leaf animated overlay (spirit motes / falling petals)
        RtocAmbientMotionLayer(
            visualTier = safeTier,
            isDark = isDark,
            isInkWash = isInkWash,
            animationsEnabled = animationsEnabled,
            compact = compact,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun RtocStaticHudOverlay(
    isDark: Boolean,
    isInkWash: Boolean,
    litRunesCount: Int,
    isMindDisturbed: Boolean,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val starPath = remember { Path() }
    val vignetteColor = remember(isDark, isInkWash) {
        when {
            isDark && isInkWash -> Color(0xFF221E26)
            isDark -> Color(0xFF231A29)
            isInkWash -> Color(0xFF262420)
            else -> Color(0xFF2C4A3B)
        }
    }
    val goldAccent = remember(isDark) { if (isDark) Color(0xFFE0BA6E) else Color(0xFFC68B2C) }
    val qiGlow = remember(isDark) { if (isDark) Color(0xFF8CC4A3) else Color(0xFF4FA87E) }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Gentle bottom atmospheric veil so 4 goal runes read clearly without obscuring character
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.Transparent,
                    vignetteColor.copy(alpha = if (isDark) 0.34f else 0.18f)
                ),
                startY = h * 0.62f,
                endY = h
            ),
            size = size
        )

        // Mind Disturbance ("Tâm Ma Quấy Nhiễu") soft warm-amber & plum edge mist
        if (isMindDisturbed) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFFD95F02).copy(alpha = 0.22f),
                        Color(0xFF8A568C).copy(alpha = 0.20f)
                    ),
                    center = Offset(w * 0.5f, h * 0.45f),
                    radius = maxOf(w, h) * 0.68f
                ),
                size = size
            )
        }

        // 4 Star Runes along the bottom bar representing daily sleep + workout vitality
        val runeY = h - (if (compact) 11.dp else 14.dp).toPx()
        val runeXs = listOf(w * 0.10f, w * 0.17f, w * 0.83f, w * 0.90f)
        runeXs.forEachIndexed { idx, rx ->
            val pos = Offset(rx, runeY)
            val lit = idx < litRunesCount
            if (lit) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(goldAccent.copy(alpha = 0.50f), Color.Transparent),
                        center = pos,
                        radius = (if (compact) 8.dp else 10.dp).toPx()
                    ),
                    radius = (if (compact) 8.dp else 10.dp).toPx(),
                    center = pos
                )
            }
            drawFourPointStar(
                center = pos,
                radius = (if (lit) (if (compact) 4.4.dp else 5.2.dp) else (if (compact) 3.0.dp else 3.5.dp)).toPx(),
                color = if (lit) goldAccent else qiGlow.copy(alpha = 0.36f),
                path = starPath
            )
        }
    }
}

@Composable
private fun RtocAmbientMotionLayer(
    visualTier: Int,
    isDark: Boolean,
    isInkWash: Boolean,
    animationsEnabled: Boolean,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val isResumed = rememberIsAppResumed()
    val shouldAnimate = animationsEnabled && isResumed
    if (!shouldAnimate) return

    val transition = rememberInfiniteTransition(label = "rtoc_layer5_motion")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rtoc_motes_phase"
    )

    val goldAccent = remember(isDark) { if (isDark) Color(0xFFE0BA6E) else Color(0xFFD4A24C) }
    val qiGlow = remember(isDark) { if (isDark) Color(0xFF8CC4A3) else Color(0xFF5EC28E) }
    val petalRose = remember(isInkWash) { if (isInkWash) Color(0xFFE89B93) else Color(0xFFF5A9B8) }
    val isPetalStage = (visualTier == 4) // Stage 5 (Ngự Tiền Nhị Bộ — Seo Li falling petals)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val count = if (compact) 6 else 10

        for (i in 0 until count) {
            val seed = (i * 0.173f) % 1f
            val p = (phase + seed) % 1f
            val alpha = when {
                p < 0.18f -> p / 0.18f
                p > 0.82f -> (1f - p) / 0.18f
                else -> 1f
            } * (if (isDark) 0.72f else 0.56f)

            val mx = w * (0.08f + ((i * 0.091f + 0.05f) % 0.84f)) +
                sin(p * 2.0 * PI + i).toFloat() * 11.dp.toPx()
            val my = if (isPetalStage) {
                h * (0.06f + p * 0.82f)
            } else {
                h * (0.86f - p * 0.76f)
            }

            if (isPetalStage) {
                drawOval(
                    color = (if (i % 2 == 0) petalRose else Color(0xFFFFEFE6)).copy(alpha = alpha * 0.85f),
                    topLeft = Offset(mx - 3.dp.toPx(), my - 1.6.dp.toPx()),
                    size = Size(6.dp.toPx(), 3.2.dp.toPx())
                )
            } else {
                val c = when (i % 3) {
                    0 -> goldAccent
                    1 -> qiGlow
                    else -> Color(0xFFFFF4DC)
                }
                drawCircle(
                    color = c.copy(alpha = alpha * 0.32f),
                    radius = 4.6.dp.toPx(),
                    center = Offset(mx, my)
                )
                drawCircle(
                    color = Color(0xFFFFFAF0).copy(alpha = alpha * 0.88f),
                    radius = 1.5.dp.toPx(),
                    center = Offset(mx, my)
                )
            }
        }
    }
}

private fun DrawScope.drawFourPointStar(
    center: Offset,
    radius: Float,
    color: Color,
    path: Path
) {
    val inner = radius * 0.30f
    path.reset()
    path.moveTo(center.x, center.y - radius)
    path.lineTo(center.x + inner, center.y - inner)
    path.lineTo(center.x + radius, center.y)
    path.lineTo(center.x + inner, center.y + inner)
    path.lineTo(center.x, center.y + radius)
    path.lineTo(center.x - inner, center.y + inner)
    path.lineTo(center.x - radius, center.y)
    path.lineTo(center.x - inner, center.y - inner)
    path.close()
    drawPath(path, color = color)
}

/**
 * Vector Sumi-e Ink Ring & Calligraphy Seal Icon for "RTOC" (Thủy mặc) skin.
 */
@Composable
fun RtocInkBrushIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pad = minOf(w, h) * 0.14f
        drawArc(
            color = tint,
            startAngle = 28f,
            sweepAngle = 304f,
            useCenter = false,
            topLeft = Offset(pad, pad),
            size = Size(w - pad * 2f, h - pad * 2f),
            style = Stroke(width = (minOf(w, h) * 0.13f).coerceAtLeast(1.8f), cap = StrokeCap.Round)
        )
        // Small vermilion-style seal square accent
        drawRoundRect(
            color = tint.copy(alpha = 0.82f),
            topLeft = Offset(w * 0.52f, h * 0.50f),
            size = Size(w * 0.22f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
    }
}

/**
 * Brand accent next to Healthy title on Home Top Bar in "RTOC" (Thủy mặc) mode.
 */
@Composable
fun OverviewRtocAccent(modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val gold = LocalGardenColors.current.gold
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pad = minOf(w, h) * 0.12f
        drawCircle(color = primary.copy(alpha = 0.14f), radius = minOf(w, h) * 0.46f, center = Offset(w * 0.5f, h * 0.5f))
        drawArc(
            color = primary,
            startAngle = 24f,
            sweepAngle = 308f,
            useCenter = false,
            topLeft = Offset(pad, pad),
            size = Size(w - pad * 2f, h - pad * 2f),
            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
        )
        drawRoundRect(
            color = secondary,
            topLeft = Offset(w * 0.52f, h * 0.50f),
            size = Size(w * 0.22f, h * 0.22f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        drawCircle(color = gold, radius = 1.8.dp.toPx(), center = Offset(w * 0.34f, h * 0.34f))
    }
}

/**
 * Subtle corner sumi-e ink brush & calligraphy seal watermark (alpha 0.075f) for RTOC cards.
 */
@Composable
fun QuoteRtocWatermark(
    color: Color,
    modifier: Modifier = Modifier
) {
    val secondary = MaterialTheme.colorScheme.secondary
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val wmColor = color.copy(alpha = 0.075f)
        drawArc(
            color = wmColor,
            startAngle = 110f,
            sweepAngle = 260f,
            useCenter = false,
            topLeft = Offset(w * 0.18f, h * 0.12f),
            size = Size(w * 0.72f, h * 0.72f),
            style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
        )
        drawRoundRect(
            color = secondary.copy(alpha = 0.085f),
            topLeft = Offset(w * 0.58f, h * 0.54f),
            size = Size(w * 0.18f, h * 0.18f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
    }
}

/**
 * Vector Jade Seal & Star-Constellation Icon (Ngọc Ấn / Tinh Tú)
 * for Top Bar Theme Switcher & Bottom Navigation Bar in RTOC CULTIVATION (Sandbox) mode.
 */
@Composable
fun CultivationJadeSealIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    val octPath = remember { Path() }
    val starPath = remember { Path() }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val r = minOf(w, h) * 0.43f

        octPath.reset()
        for (i in 0 until 8) {
            val angle = (i * 45.0 - 22.5) * PI / 180.0
            val x = cx + (cos(angle) * r).toFloat()
            val y = cy + (sin(angle) * r).toFloat()
            if (i == 0) octPath.moveTo(x, y) else octPath.lineTo(x, y)
        }
        octPath.close()
        drawPath(
            path = octPath,
            color = tint,
            style = Stroke(width = (r * 0.19f).coerceAtLeast(1.5f), join = StrokeJoin.Round)
        )

        drawFourPointStar(
            center = Offset(cx, cy),
            radius = r * 0.58f,
            color = tint,
            path = starPath
        )
    }
}

/**
 * Brand accent next to Healthy title on Home Top Bar in RTOC CULTIVATION mode.
 */
@Composable
fun OverviewCultivationAccent(
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val gold = LocalGardenColors.current.gold
    val tertiary = MaterialTheme.colorScheme.tertiary
    val peakPath = remember { Path() }
    val starPath = remember { Path() }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val r = minOf(w, h) * 0.45f

        drawCircle(
            color = primary.copy(alpha = 0.16f),
            radius = r,
            center = Offset(cx, cy)
        )
        peakPath.reset()
        peakPath.moveTo(w * 0.16f, h * 0.74f)
        peakPath.lineTo(w * 0.42f, h * 0.38f)
        peakPath.lineTo(w * 0.58f, h * 0.56f)
        peakPath.lineTo(w * 0.72f, h * 0.44f)
        peakPath.lineTo(w * 0.86f, h * 0.74f)
        peakPath.close()
        drawPath(peakPath, color = primary)

        drawFourPointStar(
            center = Offset(w * 0.62f, h * 0.25f),
            radius = r * 0.38f,
            color = gold,
            path = starPath
        )
        drawCircle(
            color = tertiary.copy(alpha = 0.65f),
            radius = r * 0.12f,
            center = Offset(w * 0.28f, h * 0.30f)
        )
    }
}

/**
 * Subtle mountain-cloud & star-rune watermark (alpha 0.075f) for Top Quote Card in RTOC CULTIVATION mode.
 */
@Composable
fun QuoteCultivationWatermark(
    color: Color,
    modifier: Modifier = Modifier
) {
    val peakPath = remember { Path() }
    val cloudPath = remember { Path() }
    val starPath = remember { Path() }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = 1.6.dp.toPx()
        val wmColor = color.copy(alpha = 0.075f)

        peakPath.reset()
        peakPath.moveTo(w * 0.12f, h * 0.88f)
        peakPath.lineTo(w * 0.42f, h * 0.44f)
        peakPath.lineTo(w * 0.64f, h * 0.66f)
        peakPath.lineTo(w * 0.82f, h * 0.38f)
        peakPath.lineTo(w * 0.96f, h * 0.88f)
        drawPath(
            path = peakPath,
            color = wmColor,
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        cloudPath.reset()
        cloudPath.moveTo(w * 0.18f, h * 0.72f)
        cloudPath.quadraticTo(w * 0.40f, h * 0.62f, w * 0.62f, h * 0.72f)
        cloudPath.quadraticTo(w * 0.76f, h * 0.78f, w * 0.90f, h * 0.70f)
        drawPath(
            path = cloudPath,
            color = wmColor,
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )

        drawFourPointStar(
            center = Offset(w * 0.64f, h * 0.26f),
            radius = minOf(w, h) * 0.14f,
            color = wmColor,
            path = starPath
        )
        drawCircle(
            color = wmColor,
            radius = minOf(w, h) * 0.24f,
            center = Offset(w * 0.64f, h * 0.26f),
            style = Stroke(width = 1.1.dp.toPx())
        )
    }
}
