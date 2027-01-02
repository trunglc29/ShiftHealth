package com.shifthealth.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.shifthealth.app.R
import com.shifthealth.app.domain.DisciplineMilestones
import com.shifthealth.app.ui.theme.LocalGardenColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun fireStageForDays(completeDays: Long): PlantGrowthStage {
    val tier = DisciplineMilestones.infiniteTierNumber(completeDays)
    val stars = DisciplineMilestones.infiniteExtraStars(completeDays)
    return when {
        completeDays <= 2L -> PlantGrowthStage(0, R.string.fire_stage_0_title, R.string.fire_stage_0_desc)
        completeDays <= 6L -> PlantGrowthStage(1, R.string.fire_stage_1_title, R.string.fire_stage_1_desc)
        completeDays <= 13L -> PlantGrowthStage(2, R.string.fire_stage_2_title, R.string.fire_stage_2_desc)
        completeDays <= 29L -> PlantGrowthStage(3, R.string.fire_stage_3_title, R.string.fire_stage_3_desc)
        completeDays <= 59L -> PlantGrowthStage(4, R.string.fire_stage_4_title, R.string.fire_stage_4_desc)
        completeDays <= 89L -> PlantGrowthStage(5, R.string.fire_stage_5_title, R.string.fire_stage_5_desc)
        completeDays <= 179L -> PlantGrowthStage(6, R.string.fire_stage_6_title, R.string.fire_stage_6_desc)
        completeDays <= 364L -> PlantGrowthStage(7, R.string.fire_stage_7_title, R.string.fire_stage_7_desc)
        else -> PlantGrowthStage(
            stageIndex = 8,
            titleRes = R.string.fire_stage_8_title,
            descRes = R.string.fire_stage_8_desc,
            infiniteTierNumber = tier,
            extraStarCount = stars
        )
    }
}

/**
 * 5-Layer Campfire Valley & 9-Stage Evolving Flame Scene
 * ("Ráng Chiều Hồng Hỏa" Light / "Đêm Lửa Trại Hồng" Dark) — ZERO blue, cyan, or pure black.
 *
 * - Layers 1–4 are drawn in a static Canvas using remembered Paths & Colors (zero blur, zero per-frame allocs).
 * - Layer 5 (rising warm embers + gentle flame flicker) is isolated in an independent leaf composable
 *   that completely stops when Activity is not RESUMED or animationsEnabled == false.
 */
@Composable
fun LivingFireCanvas(
    completeDays: Long,
    weeklyWorkoutsDone: Int = 0,
    weeklyWorkoutGoal: Int = 4,
    goodSleepStreak: Int = 0,
    isWorkoutDoneToday: Boolean = false,
    isLatestSleepGood: Boolean = false,
    animationsEnabled: Boolean = true,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isDark = LocalGardenColors.current.isDark
    val stage = fireStageForDays(completeDays)
    val stageIdx = stage.stageIndex.coerceIn(0, 8)

    val workoutRatio = if (weeklyWorkoutGoal > 0) {
        (weeklyWorkoutsDone.toFloat() / weeklyWorkoutGoal.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val sleepRatio = (goodSleepStreak.toFloat() / 4f).coerceIn(0f, 1f)
    val dailyBoost = (if (isWorkoutDoneToday) 0.16f else 0f) + (if (isLatestSleepGood) 0.14f else 0f)
    val vitality = (workoutRatio * 0.45f + sleepRatio * 0.35f + dailyBoost).coerceIn(0f, 1f)

    // Pre-allocated Paths & Palette remembered across recompositions
    val hillFarPath = remember { Path() }
    val hillMidPath = remember { Path() }
    val streamPath = remember { Path() }
    val flamePath = remember { Path() }

    val skyTop = remember(isDark) { if (isDark) Color(0xFF322436) else Color(0xFFFFE2D6) }
    val skyBottom = remember(isDark) { if (isDark) Color(0xFF69384F) else Color(0xFFFFF1DE) }
    val hillFar = remember(isDark) { if (isDark) Color(0xFF4E2F45) else Color(0xFFF4B8A8) }
    val hillMid = remember(isDark) { if (isDark) Color(0xFF3D2437) else Color(0xFFE5988B) }
    val meadowTop = remember(isDark) { if (isDark) Color(0xFF442B3E) else Color(0xFFEFA596) }
    val meadowBot = remember(isDark) { if (isDark) Color(0xFF2D1E2E) else Color(0xFFD68478) }

    val skyBrush = remember(isDark) { Brush.verticalGradient(listOf(skyTop, skyBottom)) }
    val meadowBrush = remember(isDark) { Brush.verticalGradient(listOf(meadowTop, meadowBot)) }

    val growth = remember(stageIdx) { (0.24f + (stageIdx / 8f) * 0.76f).coerceIn(0.24f, 1f) }

    Box(modifier = modifier) {
        // ==================== LAYERS 1–4: STATIC SCENIC VALLEY, LOGS & FLAME ====================
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.50f
            val hearthY = h * (if (compact) 0.80f else 0.78f)

            // --- LAYER 1: Sky Gradient & Warm Celestial Body ---
            drawRect(brush = skyBrush, size = size)

            // Enhanced warm sunset/crimson horizon glow scaling with stage & daily goals
            val horizonGlowAlpha = (0.16f + stageIdx * 0.025f + vitality * 0.12f).coerceAtMost(0.45f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isDark) Color(0xFFFF6B57) else Color(0xFFF08A3C)).copy(alpha = horizonGlowAlpha),
                        (if (isDark) Color(0xFFF48A9A) else Color(0xFFE86F82)).copy(alpha = horizonGlowAlpha * 0.45f),
                        Color.Transparent
                    ),
                    center = Offset(cx, h * 0.62f),
                    radius = w * 0.68f
                ),
                radius = w * 0.68f,
                center = Offset(cx, h * 0.62f)
            )

            // Celestial body (Upper-right warm sunset sun or peach crescent moon)
            val orbX = w * 0.81f
            val orbY = h * 0.22f
            val orbR = (if (compact) 14.dp else 18.dp).toPx()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isDark) Color(0xFFFFC7A6) else Color(0xFFFFB76B)).copy(alpha = 0.42f),
                        Color.Transparent
                    ),
                    center = Offset(orbX, orbY),
                    radius = orbR * 2.6f
                ),
                radius = orbR * 2.6f,
                center = Offset(orbX, orbY)
            )
            if (isDark) {
                // Warm peach crescent moon + warm stars (zero cold white/blue)
                drawCircle(color = Color(0xFFFFDFC4), radius = orbR * 0.82f, center = Offset(orbX, orbY))
                drawCircle(color = skyTop, radius = orbR * 0.72f, center = Offset(orbX + orbR * 0.34f, orbY - orbR * 0.14f))

                val stars = listOf(
                    Triple(0.11f, 0.14f, 1.5f), Triple(0.20f, 0.22f, 1.1f), Triple(0.30f, 0.11f, 1.7f),
                    Triple(0.43f, 0.16f, 1.2f), Triple(0.57f, 0.12f, 1.5f), Triple(0.67f, 0.20f, 1.1f),
                    Triple(0.91f, 0.15f, 1.4f), Triple(0.15f, 0.32f, 1.1f), Triple(0.62f, 0.30f, 1.3f)
                )
                stars.forEachIndexed { idx, (sx, sy, sr) ->
                    val starColor = when (idx % 3) {
                        0 -> Color(0xFFFFD8A8).copy(alpha = 0.78f)
                        1 -> Color(0xFFFFB8C2).copy(alpha = 0.65f)
                        else -> Color(0xFFFFEAD9).copy(alpha = 0.68f)
                    }
                    drawCircle(color = starColor, radius = sr.dp.toPx() * 0.65f, center = Offset(w * sx, h * sy))
                }
            } else {
                drawCircle(color = Color(0xFFFFC57A), radius = orbR, center = Offset(orbX, orbY))
                drawCircle(color = Color(0xFFFFE7BA), radius = orbR * 0.68f, center = Offset(orbX - orbR * 0.12f, orbY - orbR * 0.10f))
            }

            // --- LAYER 2: Rolling Distant Hills & Soft Warm Clouds ---
            val cloudColor = if (isDark) Color(0xFF7D516C).copy(alpha = 0.36f) else Color(0xFFFFF5EC).copy(alpha = 0.68f)
            val cloudRim = if (isDark) Color(0xFFFF9BB0).copy(alpha = 0.24f) else Color(0xFFFFC2A3).copy(alpha = 0.45f)
            drawWarmCloud(Offset(w * 0.23f, h * 0.24f), w * 0.14f, h * 0.045f, cloudColor, cloudRim)
            drawWarmCloud(Offset(w * 0.64f, h * 0.30f), w * 0.12f, h * 0.040f, cloudColor, cloudRim)

            hillFarPath.reset()
            hillFarPath.moveTo(0f, h * 0.64f)
            hillFarPath.quadraticTo(w * 0.18f, h * 0.44f, w * 0.38f, h * 0.58f)
            hillFarPath.quadraticTo(w * 0.56f, h * 0.46f, w * 0.76f, h * 0.56f)
            hillFarPath.quadraticTo(w * 0.90f, h * 0.48f, w, h * 0.58f)
            hillFarPath.lineTo(w, h)
            hillFarPath.lineTo(0f, h)
            hillFarPath.close()
            drawPath(hillFarPath, color = hillFar)

            hillMidPath.reset()
            hillMidPath.moveTo(0f, h * 0.70f)
            hillMidPath.quadraticTo(w * 0.24f, h * 0.56f, w * 0.48f, h * 0.66f)
            hillMidPath.quadraticTo(w * 0.74f, h * 0.54f, w, h * 0.68f)
            hillMidPath.lineTo(w, h)
            hillMidPath.lineTo(0f, h)
            hillMidPath.close()
            drawPath(hillMidPath, color = hillMid)

            // --- LAYER 3: Scenic Valley Nature (Beautiful from Stage 1, Enriched with Progress) ---
            // Meadow clearing foreground
            drawOval(
                brush = meadowBrush,
                topLeft = Offset(-w * 0.15f, h * 0.67f),
                size = Size(w * 1.30f, h * 0.62f)
            )

            // Stage 4+ (index >= 3): Tranquil stream/pond behind the clearing reflecting orange-pink firelight
            if (stageIdx >= 3) {
                streamPath.reset()
                streamPath.moveTo(w * 0.10f, h * 0.68f)
                streamPath.quadraticTo(w * 0.34f, h * 0.64f, w * 0.54f, h * 0.69f)
                streamPath.quadraticTo(w * 0.76f, h * 0.73f, w * 0.94f, h * 0.67f)
                streamPath.lineTo(w * 0.96f, h * 0.72f)
                streamPath.quadraticTo(w * 0.74f, h * 0.77f, w * 0.52f, h * 0.73f)
                streamPath.quadraticTo(w * 0.30f, h * 0.69f, w * 0.08f, h * 0.72f)
                streamPath.close()
                drawPath(
                    path = streamPath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            if (isDark) Color(0xFF5A2A32) else Color(0xFFF6C2B5),
                            if (isDark) Color(0xFFCC584B) else Color(0xFFFFA87D),
                            if (isDark) Color(0xFF6A3039) else Color(0xFFF4B6AA)
                        )
                    )
                )
                // Warm reflection ripples on water
                val shimmerColor = Color(0xFFFFD1A6).copy(alpha = if (isDark) 0.50f else 0.65f)
                drawLine(shimmerColor, Offset(w * 0.42f, h * 0.70f), Offset(w * 0.58f, h * 0.70f), strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
                drawLine(shimmerColor.copy(alpha = 0.40f), Offset(w * 0.46f, h * 0.72f), Offset(w * 0.54f, h * 0.72f), strokeWidth = 1.2.dp.toPx(), cap = StrokeCap.Round)
            }

            // Stage 5+ (index >= 4): Rustic arched wooden bridge & warm hanging lanterns
            if (stageIdx >= 4 && !compact) {
                val bridgeColor = if (isDark) Color(0xFF663834) else Color(0xFF8C4E42)
                drawArc(
                    color = bridgeColor,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(w * 0.66f, h * 0.61f),
                    size = Size(w * 0.16f, h * 0.14f),
                    style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                )
                // Warm lantern posts left & right
                drawWarmLanternPost(Offset(w * 0.24f, h * 0.74f), 26.dp.toPx(), isDark)
                drawWarmLanternPost(Offset(w * 0.76f, h * 0.74f), 26.dp.toPx(), isDark)
            }

            // Stage 3+ (index >= 2): Flanking Red-Orange Maple & Coral-Pink Flowering Trees
            if (stageIdx >= 2) {
                val treeScale = (0.72f + (stageIdx - 2) * 0.06f).coerceAtMost(1.12f) * (if (compact) 0.74f else 1f)
                drawMapleOrBlossomTree(
                    base = Offset(w * 0.14f, h * 0.77f),
                    scale = treeScale,
                    isDark = isDark,
                    isBlossom = false
                )
                drawMapleOrBlossomTree(
                    base = Offset(w * 0.86f, h * 0.77f),
                    scale = treeScale,
                    isDark = isDark,
                    isBlossom = true
                )
                if (stageIdx >= 6 && !compact) {
                    drawMapleOrBlossomTree(
                        base = Offset(w * 0.05f, h * 0.82f),
                        scale = treeScale * 0.85f,
                        isDark = isDark,
                        isBlossom = true
                    )
                    drawMapleOrBlossomTree(
                        base = Offset(w * 0.95f, h * 0.82f),
                        scale = treeScale * 0.85f,
                        isDark = isDark,
                        isBlossom = false
                    )
                }
            }

            // Warm radial campfire light cast onto meadow around hearth
            val groundGlowR = w * (0.26f + growth * 0.18f + vitality * 0.08f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isDark) Color(0xFFFF8A4C) else Color(0xFFFFA447)).copy(alpha = if (isDark) 0.34f else 0.28f),
                        (if (isDark) Color(0xFFF48A9A) else Color(0xFFE86F82)).copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = Offset(cx, hearthY),
                    radius = groundGlowR
                ),
                radius = groundGlowR,
                center = Offset(cx, hearthY)
            )

            // Meadow grass tufts & tiny warm-lit wildflowers (present from Stage 1, richer as stage grows)
            val flowerCount = if (compact) (4 + stageIdx) else (6 + stageIdx * 2)
            val flowerPalette = listOf(
                Color(0xFFFF9FB0),
                Color(0xFFFFB76B),
                Color(0xFFE86F82),
                Color(0xFFFFD6A5)
            )
            for (i in 0 until flowerCount) {
                val side = if (i % 2 == 0) -1f else 1f
                val distFrac = 0.16f + ((i * 23) % 30) / 100f
                val fx = (cx + side * w * distFrac).coerceIn(w * 0.06f, w * 0.94f)
                val fy = h * (0.79f + ((i * 17) % 15) / 100f)
                val fR = (if (compact) 2.2.dp else 2.8.dp).toPx()
                drawCircle(color = flowerPalette[i % flowerPalette.size], radius = fR, center = Offset(fx, fy))
                drawCircle(color = Color(0xFFFFEBC8), radius = fR * 0.42f, center = Offset(fx, fy))
            }

            // --- LAYER 4: Centerpiece — Stone Ring, Crossed Firewood Logs, Glowing Embers & 9-Stage Flame ---
            val ringRx = (if (compact) 26.dp else 38.dp).toPx() * (0.82f + growth * 0.24f)
            val ringRy = ringRx * 0.30f
            val stoneDark = if (isDark) Color(0xFF4D3B4D) else Color(0xFF9C7B76)
            val stoneLight = if (isDark) Color(0xFF765E75) else Color(0xFFC5A39D)

            // Back stones of hearth ring
            for (i in 0..4) {
                val ang = PI + (i / 4.0) * PI
                val sx = cx + (cos(ang) * ringRx).toFloat()
                val sy = hearthY + (sin(ang) * ringRy).toFloat()
                drawOval(
                    color = stoneDark,
                    topLeft = Offset(sx - 6.dp.toPx(), sy - 3.5.dp.toPx()),
                    size = Size(12.dp.toPx(), 7.dp.toPx())
                )
            }

            // Glowing hot ember bed inside ring
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFB347).copy(alpha = 0.85f),
                        Color(0xFFFF6B57).copy(alpha = 0.65f),
                        Color(0xFF5E2424).copy(alpha = 0.0f)
                    ),
                    center = Offset(cx, hearthY),
                    radius = ringRx * 0.92f
                ),
                topLeft = Offset(cx - ringRx * 0.85f, hearthY - ringRy * 0.9f),
                size = Size(ringRx * 1.70f, ringRy * 1.8f)
            )

            // Crossed firewood logs (scales with stage; slate-plum lit by coral-gold in dark mode — zero brown)
            val logLen = ringRx * (1.28f + growth * 0.16f)
            val logThick = (if (compact) 5.5.dp else 7.2.dp).toPx() * (0.85f + growth * 0.22f)
            val logWood = if (isDark) Color(0xFF4E3648) else Color(0xFF7A4436)
            val logHighlight = if (isDark) Color(0xFF8C5B6E) else Color(0xFFA66350)

            drawCampfireLog(Offset(cx, hearthY - 1.dp.toPx()), logLen, logThick, -16f, logWood, logHighlight)
            drawCampfireLog(Offset(cx, hearthY - 1.dp.toPx()), logLen, logThick, 16f, logWood, logHighlight)
            if (stageIdx >= 2) {
                drawCampfireLog(Offset(cx - ringRx * 0.14f, hearthY - 4.dp.toPx()), logLen * 0.88f, logThick * 0.92f, -32f, logWood, logHighlight)
                drawCampfireLog(Offset(cx + ringRx * 0.14f, hearthY - 4.dp.toPx()), logLen * 0.88f, logThick * 0.92f, 32f, logWood, logHighlight)
            }
            if (stageIdx >= 5) {
                drawCampfireLog(Offset(cx, hearthY - 6.dp.toPx()), logLen * 0.78f, logThick * 0.86f, 4f, logWood, logHighlight)
            }

            // Glowing ember coals peeking between logs
            val emberSpots = listOf(-0.22f, -0.08f, 0.06f, 0.20f)
            emberSpots.forEachIndexed { idx, frac ->
                val ex = cx + ringRx * frac
                val ey = hearthY - (if (idx % 2 == 0) 2.dp else 4.dp).toPx()
                drawCircle(
                    color = if (idx % 2 == 0) Color(0xFFFFA447) else Color(0xFFFF6B57),
                    radius = (if (compact) 2.4.dp else 3.2.dp).toPx(),
                    center = Offset(ex, ey)
                )
            }

            // Multi-layered smooth organic Flame (9 evolving stages!)
            val flameBaseY = hearthY - (if (compact) 4.dp else 6.dp).toPx()
            val maxFlameH = h * (if (compact) 0.46f else 0.48f)
            val flameH = maxFlameH * (0.28f + growth * 0.72f)
            val flameW = ringRx * (0.58f + growth * 0.74f)

            // Outer coral-pink soft flame halo
            val haloR = maxOf(flameH, flameW) * (1.18f + vitality * 0.22f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFF8A65).copy(alpha = (0.34f + vitality * 0.16f).coerceAtMost(0.55f)),
                        Color(0xFFF48A9A).copy(alpha = (0.20f + stageIdx * 0.015f).coerceAtMost(0.36f)),
                        Color.Transparent
                    ),
                    center = Offset(cx, flameBaseY - flameH * 0.44f),
                    radius = haloR
                ),
                radius = haloR,
                center = Offset(cx, flameBaseY - flameH * 0.44f)
            )

            // Side flower-like flame tongues for higher stages
            if (stageIdx >= 3) {
                val sideScale = (0.52f + (stageIdx - 3) * 0.07f).coerceAtMost(0.86f)
                drawFlameTongue(
                    path = flamePath,
                    baseCenter = Offset(cx - flameW * 0.34f, flameBaseY),
                    width = flameW * 0.62f * sideScale,
                    height = flameH * 0.74f * sideScale,
                    tilt = -flameW * 0.22f,
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFFF48A9A), Color(0xFFD9483B)),
                        startY = flameBaseY - flameH * 0.74f * sideScale,
                        endY = flameBaseY
                    )
                )
                drawFlameTongue(
                    path = flamePath,
                    baseCenter = Offset(cx + flameW * 0.34f, flameBaseY),
                    width = flameW * 0.62f * sideScale,
                    height = flameH * 0.72f * sideScale,
                    tilt = flameW * 0.22f,
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFFF48A9A), Color(0xFFD9483B)),
                        startY = flameBaseY - flameH * 0.72f * sideScale,
                        endY = flameBaseY
                    )
                )
            }
            if (stageIdx >= 6) {
                drawFlameTongue(
                    path = flamePath,
                    baseCenter = Offset(cx - flameW * 0.54f, flameBaseY + 1.dp.toPx()),
                    width = flameW * 0.46f,
                    height = flameH * 0.58f,
                    tilt = -flameW * 0.30f,
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFFFFA447), Color(0xFFE86F82)),
                        startY = flameBaseY - flameH * 0.58f,
                        endY = flameBaseY
                    )
                )
                drawFlameTongue(
                    path = flamePath,
                    baseCenter = Offset(cx + flameW * 0.54f, flameBaseY + 1.dp.toPx()),
                    width = flameW * 0.46f,
                    height = flameH * 0.58f,
                    tilt = flameW * 0.30f,
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFFFFA447), Color(0xFFE86F82)),
                        startY = flameBaseY - flameH * 0.58f,
                        endY = flameBaseY
                    )
                )
            }

            // Main Flame Layer A: Outer crimson & coral-red body
            drawFlameTongue(
                path = flamePath,
                baseCenter = Offset(cx, flameBaseY),
                width = flameW,
                height = flameH,
                tilt = 0f,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFF8A7A), Color(0xFFFF6B57), Color(0xFFD9483B)),
                    startY = flameBaseY - flameH,
                    endY = flameBaseY
                )
            )

            // Main Flame Layer B: Mid vivid warm orange layer
            drawFlameTongue(
                path = flamePath,
                baseCenter = Offset(cx, flameBaseY - 1.dp.toPx()),
                width = flameW * 0.68f,
                height = flameH * 0.76f,
                tilt = flameW * 0.04f,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFB76B), Color(0xFFFF9248), Color(0xFFF08A3C)),
                    startY = flameBaseY - flameH * 0.76f,
                    endY = flameBaseY
                )
            )

            // Main Flame Layer C: Bright warm peach-gold core (intensifies with daily goals)
            val coreBoost = 1f + vitality * 0.14f
            drawFlameTongue(
                path = flamePath,
                baseCenter = Offset(cx, flameBaseY - 2.dp.toPx()),
                width = flameW * 0.38f * coreBoost,
                height = flameH * 0.48f * coreBoost,
                tilt = 0f,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFF4DF), Color(0xFFFFD8A6), Color(0xFFFFB35C)),
                    startY = flameBaseY - flameH * 0.48f * coreBoost,
                    endY = flameBaseY
                )
            )

            // Front stones of hearth ring (overlapping log bottom for realistic depth)
            for (i in 0..5) {
                val ang = (i / 5.0) * PI
                val sx = cx + (cos(ang) * ringRx).toFloat()
                val sy = hearthY + (sin(ang) * ringRy).toFloat() + 2.dp.toPx()
                drawOval(
                    color = stoneDark,
                    topLeft = Offset(sx - 6.5.dp.toPx(), sy - 3.6.dp.toPx()),
                    size = Size(13.dp.toPx(), 7.2.dp.toPx())
                )
                drawOval(
                    color = stoneLight,
                    topLeft = Offset(sx - 4.5.dp.toPx(), sy - 2.8.dp.toPx()),
                    size = Size(8.dp.toPx(), 3.6.dp.toPx())
                )
            }
        }

        // ==================== LAYER 5: ULTRA-LIGHTWEIGHT LEAF ANIMATION OVERLAY ====================
        FireEmbersAndFlickerOverlay(
            stageIdx = stageIdx,
            vitality = vitality,
            compact = compact,
            animationsEnabled = animationsEnabled,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Isolated leaf Composable for Layer 5: slow rising warm orange/coral embers & soft flame flicker.
 * Completely halts all animation frames when Activity is not RESUMED or animationsEnabled == false.
 */
@Composable
private fun FireEmbersAndFlickerOverlay(
    stageIdx: Int,
    vitality: Float,
    compact: Boolean,
    animationsEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val isResumed = rememberIsAppResumed()
    val shouldAnimate = animationsEnabled && isResumed
    if (!shouldAnimate) return

    val transition = rememberInfiniteTransition(label = "living_fire_layer5")
    val emberPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fire_ember_rise"
    )
    val flickerPulse by transition.animateFloat(
        initialValue = 0.86f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fire_breath_flicker"
    )

    val emberCount = remember(stageIdx, compact) {
        if (compact) (5 + stageIdx / 2) else (7 + stageIdx)
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.50f
        val hearthY = h * (if (compact) 0.80f else 0.78f)
        val growth = 0.24f + (stageIdx / 8f) * 0.76f
        val flameH = h * (if (compact) 0.46f else 0.48f) * (0.28f + growth * 0.72f)

        // Subtle soft breathing flame glow pulse
        val pulseR = flameH * (0.76f + vitality * 0.16f) * flickerPulse
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFD8A6).copy(alpha = 0.17f * flickerPulse),
                    Color(0xFFFF7A66).copy(alpha = 0.08f * flickerPulse),
                    Color.Transparent
                ),
                center = Offset(cx, hearthY - flameH * 0.42f),
                radius = pulseR
            ),
            radius = pulseR,
            center = Offset(cx, hearthY - flameH * 0.42f)
        )

        // Slow rising warm orange & coral-pink embers
        for (i in 0 until emberCount) {
            val offset = (i * 0.173f) % 1f
            val progress = (emberPhase + offset) % 1f
            val spreadX = ((i % 5) - 2) * w * 0.048f
            val drift = sin((progress * 2.0 * PI) + i * 1.1).toFloat() * 9.dp.toPx()
            val ex = cx + spreadX + drift
            val ey = (hearthY - flameH * 0.20f) - progress * (h * 0.64f)

            val alpha = when {
                progress < 0.14f -> progress / 0.14f
                progress > 0.75f -> (1f - progress) / 0.25f
                else -> 1f
            } * 0.82f

            val emberColor = when (i % 3) {
                0 -> Color(0xFFFFC57A)
                1 -> Color(0xFFFF8A65)
                else -> Color(0xFFF48A9A)
            }
            val r = ((if (compact) 1.6.dp else 2.1.dp).toPx()) * (1f - progress * 0.35f)
            drawCircle(color = emberColor.copy(alpha = alpha * 0.35f), radius = r * 2.4f, center = Offset(ex, ey))
            drawCircle(color = emberColor.copy(alpha = alpha), radius = r, center = Offset(ex, ey))
        }
    }
}

private fun DrawScope.drawWarmCloud(
    center: Offset,
    rx: Float,
    ry: Float,
    fill: Color,
    rim: Color
) {
    drawOval(color = rim, topLeft = Offset(center.x - rx, center.y - ry * 0.6f), size = Size(rx * 2f, ry * 1.7f))
    drawOval(color = fill, topLeft = Offset(center.x - rx * 0.92f, center.y - ry), size = Size(rx * 1.84f, ry * 1.6f))
    drawOval(color = fill, topLeft = Offset(center.x - rx * 0.45f, center.y - ry * 1.35f), size = Size(rx * 1.0f, ry * 1.4f))
}

private fun DrawScope.drawCampfireLog(
    center: Offset,
    length: Float,
    thickness: Float,
    degrees: Float,
    woodColor: Color,
    highlightColor: Color
) {
    rotate(degrees = degrees, pivot = center) {
        drawRoundRect(
            color = woodColor,
            topLeft = Offset(center.x - length * 0.5f, center.y - thickness * 0.5f),
            size = Size(length, thickness),
            cornerRadius = CornerRadius(thickness * 0.45f, thickness * 0.45f)
        )
        drawRoundRect(
            color = highlightColor,
            topLeft = Offset(center.x - length * 0.44f, center.y - thickness * 0.32f),
            size = Size(length * 0.88f, thickness * 0.28f),
            cornerRadius = CornerRadius(thickness * 0.2f, thickness * 0.2f)
        )
    }
}

private fun DrawScope.drawFlameTongue(
    path: Path,
    baseCenter: Offset,
    width: Float,
    height: Float,
    tilt: Float,
    brush: Brush
) {
    val halfW = width * 0.5f
    val tipX = baseCenter.x + tilt
    val tipY = baseCenter.y - height
    path.reset()
    path.moveTo(baseCenter.x, baseCenter.y)
    path.cubicTo(
        baseCenter.x - halfW * 1.15f, baseCenter.y - height * 0.14f,
        baseCenter.x - halfW * 0.92f, baseCenter.y - height * 0.62f,
        tipX, tipY
    )
    path.cubicTo(
        baseCenter.x + halfW * 0.92f, baseCenter.y - height * 0.62f,
        baseCenter.x + halfW * 1.15f, baseCenter.y - height * 0.14f,
        baseCenter.x, baseCenter.y
    )
    path.close()
    drawPath(path = path, brush = brush)
}

private fun DrawScope.drawMapleOrBlossomTree(
    base: Offset,
    scale: Float,
    isDark: Boolean,
    isBlossom: Boolean
) {
    val trunkH = 34.dp.toPx() * scale
    val trunkW = 5.2.dp.toPx() * scale
    val trunkColor = if (isDark) Color(0xFF4A282B) else Color(0xFF7D4B43)
    drawLine(
        color = trunkColor,
        start = base,
        end = Offset(base.x, base.y - trunkH),
        strokeWidth = trunkW,
        cap = StrokeCap.Round
    )
    val c1 = if (isBlossom) {
        if (isDark) Color(0xFFB54B60) else Color(0xFFE86F82)
    } else {
        if (isDark) Color(0xFFBF4438) else Color(0xFFD9483B)
    }
    val c2 = if (isBlossom) {
        if (isDark) Color(0xFFF48A9A) else Color(0xFFFFA5B4)
    } else {
        if (isDark) Color(0xFFFF8F4D) else Color(0xFFF08A3C)
    }
    val topY = base.y - trunkH - 6.dp.toPx() * scale
    val r = 16.dp.toPx() * scale
    drawCircle(color = c1, radius = r * 0.85f, center = Offset(base.x - r * 0.65f, topY + r * 0.32f))
    drawCircle(color = c1, radius = r * 0.85f, center = Offset(base.x + r * 0.65f, topY + r * 0.32f))
    drawCircle(color = c2, radius = r, center = Offset(base.x, topY))
    drawCircle(color = Color(0xFFFFD1A6).copy(alpha = 0.45f), radius = r * 0.42f, center = Offset(base.x - r * 0.18f, topY - r * 0.22f))
}

private fun DrawScope.drawWarmLanternPost(
    base: Offset,
    postHeight: Float,
    isDark: Boolean
) {
    val postColor = if (isDark) Color(0xFF5A3132) else Color(0xFF82493E)
    val topY = base.y - postHeight
    drawLine(postColor, base, Offset(base.x, topY), strokeWidth = 2.4.dp.toPx(), cap = StrokeCap.Round)
    drawLine(postColor, Offset(base.x, topY + 2.dp.toPx()), Offset(base.x + 6.dp.toPx(), topY + 2.dp.toPx()), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
    val lx = base.x + 6.dp.toPx()
    val ly = topY + 7.dp.toPx()
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFFFB76B).copy(alpha = 0.55f), Color.Transparent),
            center = Offset(lx, ly),
            radius = 12.dp.toPx()
        ),
        radius = 12.dp.toPx(),
        center = Offset(lx, ly)
    )
    drawOval(
        color = Color(0xFFFFA447),
        topLeft = Offset(lx - 3.dp.toPx(), ly - 4.dp.toPx()),
        size = Size(6.dp.toPx(), 8.dp.toPx())
    )
    drawCircle(color = Color(0xFFFFEED2), radius = 1.6.dp.toPx(), center = Offset(lx, ly))
}

// ==================== FIRE SKIN CUSTOM ICONS & CARD WATERMARK ====================

@Composable
fun FireFlameIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    val outerPath = remember { Path() }
    val innerPath = remember { Path() }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        outerPath.reset()
        outerPath.moveTo(w * 0.50f, h * 0.08f)
        outerPath.cubicTo(w * 0.72f, h * 0.30f, w * 0.86f, h * 0.50f, w * 0.80f, h * 0.72f)
        outerPath.cubicTo(w * 0.75f, h * 0.88f, w * 0.62f, h * 0.94f, w * 0.50f, h * 0.94f)
        outerPath.cubicTo(w * 0.34f, h * 0.94f, w * 0.20f, h * 0.84f, w * 0.20f, h * 0.66f)
        outerPath.cubicTo(w * 0.20f, h * 0.50f, w * 0.30f, h * 0.38f, w * 0.36f, h * 0.30f)
        outerPath.cubicTo(w * 0.36f, h * 0.40f, w * 0.40f, h * 0.44f, w * 0.44f, h * 0.40f)
        outerPath.cubicTo(w * 0.42f, h * 0.26f, w * 0.46f, h * 0.16f, w * 0.50f, h * 0.08f)
        outerPath.close()
        drawPath(outerPath, color = tint)

        innerPath.reset()
        innerPath.moveTo(w * 0.52f, h * 0.48f)
        innerPath.cubicTo(w * 0.64f, h * 0.60f, w * 0.66f, h * 0.76f, w * 0.50f, h * 0.84f)
        innerPath.cubicTo(w * 0.36f, h * 0.78f, w * 0.38f, h * 0.62f, w * 0.52f, h * 0.48f)
        innerPath.close()
        drawPath(innerPath, color = Color(0xFFFFE6CC).copy(alpha = 0.72f))
    }
}

@Composable
fun OverviewFireAccent(modifier: Modifier = Modifier) {
    val isDark = LocalGardenColors.current.isDark
    val outer = if (isDark) Color(0xFFFF6B57) else Color(0xFFD9483B)
    val mid = if (isDark) Color(0xFFFFA447) else Color(0xFFF08A3C)
    val core = Color(0xFFFFEAD2)
    val path = remember { Path() }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        path.reset()
        path.moveTo(w * 0.50f, h * 0.08f)
        path.cubicTo(w * 0.78f, h * 0.34f, w * 0.88f, h * 0.58f, w * 0.76f, h * 0.80f)
        path.cubicTo(w * 0.68f, h * 0.92f, w * 0.32f, h * 0.92f, w * 0.24f, h * 0.80f)
        path.cubicTo(w * 0.14f, h * 0.62f, w * 0.24f, h * 0.38f, w * 0.50f, h * 0.08f)
        path.close()
        drawPath(path, brush = Brush.verticalGradient(listOf(mid, outer)))

        path.reset()
        path.moveTo(w * 0.50f, h * 0.38f)
        path.cubicTo(w * 0.66f, h * 0.56f, w * 0.66f, h * 0.78f, w * 0.50f, h * 0.85f)
        path.cubicTo(w * 0.34f, h * 0.78f, w * 0.34f, h * 0.56f, w * 0.50f, h * 0.38f)
        path.close()
        drawPath(path, color = core)
    }
}

/**
 * Subtle corner card watermark for FIRE skin (alpha 0.06–0.08: warm sparks & red maple leaves).
 */
@Composable
fun QuoteFireWatermark(
    color: Color,
    modifier: Modifier = Modifier
) {
    val leafPath = remember { Path() }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val leafFill = color.copy(alpha = 0.075f)
        val sparkFill = Color(0xFFF08A3C).copy(alpha = 0.075f)

        // Stylized maple / flame-leaf silhouette
        leafPath.reset()
        leafPath.moveTo(w * 0.72f, h * 0.92f)
        leafPath.cubicTo(w * 0.52f, h * 0.82f, w * 0.42f, h * 0.60f, w * 0.56f, h * 0.38f)
        leafPath.cubicTo(w * 0.62f, h * 0.48f, w * 0.70f, h * 0.32f, w * 0.78f, h * 0.22f)
        leafPath.cubicTo(w * 0.86f, h * 0.42f, w * 0.94f, h * 0.66f, w * 0.72f, h * 0.92f)
        leafPath.close()
        drawPath(leafPath, color = leafFill)

        // Delicate rising spark accents
        drawCircle(sparkFill, radius = w * 0.055f, center = Offset(w * 0.36f, h * 0.54f))
        drawCircle(leafFill, radius = w * 0.040f, center = Offset(w * 0.48f, h * 0.26f))
        drawCircle(sparkFill, radius = w * 0.032f, center = Offset(w * 0.26f, h * 0.76f))
        drawCircle(leafFill, radius = w * 0.028f, center = Offset(w * 0.62f, h * 0.14f))
    }
}
