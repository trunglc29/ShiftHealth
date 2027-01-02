package com.shifthealth.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import com.shifthealth.app.ui.theme.LocalGardenColors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * 5-Layer Living Botanical Scene rendered purely via Jetpack Compose Canvas.
 * Supports both Compact Hero size (Home) and Full Panoramic size (Garden tab),
 * responds live to home workout weekly progress and good sleep streaks,
 * and respects [animationsEnabled] for zero-overhead battery saving when turned off.
 */
@Composable
fun LivingGardenCanvas(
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
    val isResumed = rememberIsAppResumed()
    val shouldAnimate = animationsEnabled && isResumed
    val stage = plantStageForDays(completeDays)

    val workoutRatio = if (weeklyWorkoutGoal > 0) {
        (weeklyWorkoutsDone.toFloat() / weeklyWorkoutGoal.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val sleepRatio = (goodSleepStreak.toFloat() / 4f).coerceIn(0f, 1f)
    val vitalityRatio = (workoutRatio * 0.60f + sleepRatio * 0.40f +
        (if (isWorkoutDoneToday) 0.12f else 0f) +
        (if (isLatestSleepGood) 0.08f else 0f)).coerceIn(0f, 1f)
    val flowerTierCount = when {
        vitalityRatio >= 0.90f -> 16
        vitalityRatio >= 0.65f -> 12
        vitalityRatio >= 0.40f -> 9
        vitalityRatio >= 0.20f -> 6
        else -> 3
    }

    // Single lightweight InfiniteTransition only when animations are enabled AND Activity is RESUMED
    val slowPhase: Float
    val swayRad: Float
    if (shouldAnimate) {
        val transition = rememberInfiniteTransition(label = "living_garden_transition")
        val animatedSlow by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "slow_phase"
        )
        val animatedSway by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "sway_rad"
        )
        slowPhase = animatedSlow
        swayRad = animatedSway
    } else {
        slowPhase = 0.28f
        swayRad = 0.7f
    }

    // Pre-allocate reusable Paths to avoid GC allocations inside onDraw
    val hillPath = remember { Path() }
    val beamPath = remember { Path() }
    val floraPath = remember { Path() }
    val treePath = remember { Path() }

    // Palette tuned for soft pastel botanical harmony (Nature Light & Moss-Forest Dark)
    val skyTop = if (isDark) {
        if (isLatestSleepGood) Color(0xFF172B21) else Color(0xFF1A2E24)
    } else {
        if (isLatestSleepGood) Color(0xFFE0F3DE) else Color(0xFFE6F4E4)
    }
    val skyBottom = if (isDark) {
        if (isLatestSleepGood) Color(0xFF284535) else Color(0xFF253F31)
    } else {
        if (isLatestSleepGood) Color(0xFFFFFAEB) else Color(0xFFFFF8E5)
    }

    val farHillColor = if (isDark) Color(0xFF233E2F) else Color(0xFFC4E8C9)
    val midHillColor = if (isDark) Color(0xFF1D3528) else Color(0xFFA1DAAC)
    val meadowTop = if (isDark) Color(0xFF274936) else Color(0xFF8CD39F)
    val meadowBottom = if (isDark) Color(0xFF1A3325) else Color(0xFF6BC084)

    val trunkColor = if (isDark) Color(0xFF7B6756) else Color(0xFF8C6E58)
    val stemColor = if (isDark) Color(0xFF6BC48B) else Color(0xFF3E945B)
    val leafLight = if (isDark) Color(0xFF84DDA3) else Color(0xFF59BF79)
    val leafMid = if (isDark) Color(0xFF5CB77D) else Color(0xFF42A663)
    val leafDeep = if (isDark) Color(0xFF3C8D5B) else Color(0xFF2E7F4B)
    val flowerPink = if (isDark) Color(0xFFF4A9BE) else Color(0xFFF497B0)
    val flowerCoral = if (isDark) Color(0xFFF09292) else Color(0xFFEF8585)
    val flowerCream = if (isDark) Color(0xFFFFF0C4) else Color(0xFFFFF9E6)
    val flowerCore = if (isDark) Color(0xFFFFDF7A) else Color(0xFFFFD35C)
    val pebbleColor = if (isDark) Color(0xFF334C40) else Color(0xFFD5E0D6)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val pulse = 0.72f + 0.28f * sin(swayRad)
        val treeSwayDeg = sin(swayRad) * 2.0f

        // ============================================================
        // LAYER 1: SKY, SUN / MOON, SUNBEAMS, CLOUDS OR TWINKLING STARS
        // ============================================================
        drawRect(
            brush = Brush.verticalGradient(listOf(skyTop, skyBottom)),
            size = size
        )

        if (isDark) {
            // Twinkling stars across upper sky
            val starCount = if (isWorkoutDoneToday) 13 else 10
            for (i in 0 until starCount) {
                val sx = w * ((0.08f + (i * 0.173f) % 0.86f))
                val sy = h * (0.08f + ((i * 0.137f) % 0.34f))
                val twinkle = 0.30f + 0.65f * ((sin(swayRad + i * 1.15f) + 1f) * 0.5f)
                val starR = (if (compact) 1.0f else 1.4f) + (i % 2) * 0.55f
                drawCircle(
                    color = Color(0xFFEAF7EE).copy(alpha = twinkle),
                    radius = starR,
                    center = Offset(sx, sy)
                )
            }

            // Moon (Full brighter moon when latest sleep was Good Sleep; gentle crescent otherwise)
            val moonCenter = Offset(w * 0.80f, h * 0.21f)
            val moonRadius = (if (compact) 13f else 20f) * (w / 320f).coerceIn(0.75f, 1.2f)
            val moonHaloStrength = if (isLatestSleepGood) 0.34f else 0.22f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFC8F4DC).copy(alpha = moonHaloStrength * pulse),
                        Color(0xFF7DD39A).copy(alpha = (moonHaloStrength * 0.45f) * pulse),
                        Color.Transparent
                    ),
                    center = moonCenter,
                    radius = moonRadius * 3.1f
                ),
                radius = moonRadius * 3.1f,
                center = moonCenter
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF8DF), Color(0xFFFFE5A6)),
                    center = Offset(moonCenter.x - moonRadius * 0.2f, moonCenter.y - moonRadius * 0.2f),
                    radius = moonRadius * 1.25f
                ),
                radius = moonRadius,
                center = moonCenter
            )
            if (!isLatestSleepGood) {
                drawCircle(
                    color = skyTop,
                    radius = moonRadius * 0.88f,
                    center = Offset(moonCenter.x + moonRadius * 0.42f, moonCenter.y - moonRadius * 0.16f)
                )
            }
        } else {
            // Morning Sun + Soft Radial Glow
            val sunCenter = Offset(w * 0.18f, h * 0.19f)
            val sunRadius = (if (compact) 14f else 21f) * (w / 320f).coerceIn(0.78f, 1.2f)
            val sunBoost = if (isWorkoutDoneToday) 1.25f else 1.0f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFE596).copy(alpha = (0.52f * pulse * sunBoost).coerceAtMost(0.72f)),
                        Color(0xFFFFF0B8).copy(alpha = 0.22f * pulse),
                        Color.Transparent
                    ),
                    center = sunCenter,
                    radius = sunRadius * 3.4f
                ),
                radius = sunRadius * 3.4f,
                center = sunCenter
            )
            drawCircle(
                color = Color(0xFFFFF3C2),
                radius = sunRadius,
                center = sunCenter
            )

            // 3-4 Diagonal translucent sunbeams slanting down across the meadow
            val beamBaseAlpha = (if (isWorkoutDoneToday) 0.16f else 0.10f) * pulse
            val beamOffsets = if (compact) floatArrayOf(0.06f, 0.24f, 0.44f) else floatArrayOf(0.04f, 0.19f, 0.36f, 0.54f)
            for (b in beamOffsets.indices) {
                val startX = w * beamOffsets[b]
                val beamTopW = w * 0.08f
                val beamBotW = w * 0.17f
                val shiftX = w * 0.28f
                beamPath.reset()
                beamPath.moveTo(startX, 0f)
                beamPath.lineTo(startX + beamTopW, 0f)
                beamPath.lineTo(startX + shiftX + beamBotW, h * 0.88f)
                beamPath.lineTo(startX + shiftX, h * 0.88f)
                beamPath.close()
                drawPath(
                    path = beamPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFFEFA8).copy(alpha = beamBaseAlpha * (if (b % 2 == 0) 1f else 0.72f)),
                            Color(0xFFFFF6D1).copy(alpha = 0.01f)
                        ),
                        startY = 0f,
                        endY = h * 0.86f
                    )
                )
            }

            // 1-2 Soft white clouds drifting ultra-slowly horizontally
            val cloud1X = ((w * 0.32f + slowPhase * w * 1.15f) % (w * 1.32f)) - w * 0.16f
            drawSoftCloud(
                center = Offset(cloud1X, h * 0.18f),
                scale = if (compact) 0.62f else 0.95f,
                color = Color.White.copy(alpha = 0.72f)
            )
            if (!compact) {
                val cloud2X = ((w * 0.78f + slowPhase * w * 0.85f) % (w * 1.35f)) - w * 0.18f
                drawSoftCloud(
                    center = Offset(cloud2X, h * 0.27f),
                    scale = 0.72f,
                    color = Color.White.copy(alpha = 0.56f)
                )
            }
        }

        // ============================================================
        // LAYER 2: DISTANT ROLLING HILLS & HORIZON SILHOUETTE BUSHES
        // ============================================================
        hillPath.reset()
        hillPath.moveTo(0f, h * 0.64f)
        hillPath.cubicTo(
            w * 0.24f, h * 0.50f,
            w * 0.54f, h * 0.56f,
            w * 0.78f, h * 0.60f
        )
        hillPath.cubicTo(
            w * 0.88f, h * 0.62f,
            w * 0.95f, h * 0.57f,
            w, h * 0.59f
        )
        hillPath.lineTo(w, h)
        hillPath.lineTo(0f, h)
        hillPath.close()
        drawPath(hillPath, color = farHillColor)

        // Distant tiny rounded horizon bushes
        val bushColor = if (isDark) Color(0xFF214132) else Color(0xFFB3E3C1)
        val bushPositions = listOf(0.14f to 0.57f, 0.21f to 0.555f, 0.82f to 0.595f, 0.89f to 0.585f)
        for ((bx, by) in bushPositions) {
            val r = (if (compact) 7f else 11f) * (w / 320f).coerceIn(0.8f, 1.15f)
            drawCircle(color = bushColor, radius = r, center = Offset(w * bx, h * by))
        }

        // Mid hill curving gently from the right
        hillPath.reset()
        hillPath.moveTo(0f, h * 0.72f)
        hillPath.cubicTo(
            w * 0.28f, h * 0.76f,
            w * 0.60f, h * 0.58f,
            w, h * 0.67f
        )
        hillPath.lineTo(w, h)
        hillPath.lineTo(0f, h)
        hillPath.close()
        drawPath(hillPath, color = midHillColor)

        // ============================================================
        // LAYER 3: FOREGROUND MEADOW, PEBBLES & SWAYING GRASS BLADES
        // ============================================================
        val groundCenterY = h * 0.75f
        hillPath.reset()
        hillPath.moveTo(0f, h * 0.77f)
        hillPath.cubicTo(
            w * 0.26f, h * 0.69f,
            w * 0.74f, h * 0.69f,
            w, h * 0.78f
        )
        hillPath.lineTo(w, h)
        hillPath.lineTo(0f, h)
        hillPath.close()
        drawPath(
            path = hillPath,
            brush = Brush.verticalGradient(
                colors = listOf(meadowTop, meadowBottom),
                startY = h * 0.68f,
                endY = h
            )
        )

        // Subtle curved path pebbles near the bottom
        drawOval(
            color = pebbleColor.copy(alpha = 0.70f),
            topLeft = Offset(cx - w * 0.14f, h * 0.89f),
            size = Size(w * 0.065f, h * 0.032f)
        )
        drawOval(
            color = pebbleColor.copy(alpha = 0.62f),
            topLeft = Offset(cx + w * 0.09f, h * 0.91f),
            size = Size(w * 0.055f, h * 0.028f)
        )
        drawOval(
            color = pebbleColor.copy(alpha = 0.50f),
            topLeft = Offset(cx - w * 0.02f, h * 0.935f),
            size = Size(w * 0.048f, h * 0.024f)
        )

        // 14-18 slender swaying grass blades flanking left & right meadow edges
        val grassCount = if (compact) 12 else 18
        val grassBladeColor = if (isDark) Color(0xFF479F6A) else Color(0xFF3E9C5D)
        val grassBladeLight = if (isDark) Color(0xFF69C68C) else Color(0xFF63C37F)
        for (i in 0 until grassCount) {
            val isLeft = i % 2 == 0
            val sideIdx = i / 2
            val gx = if (isLeft) {
                w * (0.04f + sideIdx * (if (compact) 0.052f else 0.036f))
            } else {
                w * (0.96f - sideIdx * (if (compact) 0.052f else 0.036f))
            }
            val gy = h * (0.83f + (sideIdx % 3) * 0.042f)
            val bladeH = h * (0.085f + (i % 3) * 0.022f)
            val lean = (if (isLeft) -1f else 1f) * bladeH * 0.25f + sin(swayRad + i * 0.72f) * bladeH * 0.16f

            floraPath.reset()
            floraPath.moveTo(gx, gy)
            floraPath.quadraticTo(
                gx + lean * 0.55f,
                gy - bladeH * 0.55f,
                gx + lean,
                gy - bladeH
            )
            drawPath(
                path = floraPath,
                color = if (i % 3 == 0) grassBladeLight else grassBladeColor,
                style = Stroke(width = if (compact) 2.2f else 2.8f, cap = StrokeCap.Round)
            )
        }

        // ============================================================
        // LAYER 4: CENTERPIECE LIVING TREE ROOTED IN THE MEADOW (9 STAGES: 0..8)
        // ============================================================
        // Stage 7 (Linh Thụ 180+) & Stage 8 (Thế Giới Thụ 365+): Luminous / Heaven-Earth Halo
        if (stage.stageIndex >= 7) {
            val auraCenter = Offset(cx, h * 0.44f)
            val auraR = if (stage.stageIndex >= 8) h * 0.50f else h * 0.43f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isDark) Color(0xFF9DF2BD) else Color(0xFFFFE59E)).copy(
                            alpha = (if (stage.stageIndex >= 8) 0.36f else 0.24f) * pulse
                        ),
                        (if (isDark) Color(0xFFF4A9BE) else Color(0xFFC5F2D4)).copy(alpha = 0.16f * pulse),
                        Color.Transparent
                    ),
                    center = auraCenter,
                    radius = auraR
                ),
                radius = auraR,
                center = auraCenter
            )
            if (stage.stageIndex >= 8) {
                // Heaven & Earth concentric celestial rings behind World Tree
                val ringR = h * 0.34f
                drawCircle(
                    color = (if (isDark) Color(0xFFFFE59E) else Color(0xFFE6B64E)).copy(alpha = 0.42f * pulse),
                    radius = ringR,
                    center = auraCenter,
                    style = Stroke(width = 1.8.dp.toPx())
                )
                drawCircle(
                    color = (if (isDark) Color(0xFF84DDA3) else Color(0xFF56B874)).copy(alpha = 0.32f * pulse),
                    radius = ringR * 0.80f,
                    center = auraCenter,
                    style = Stroke(width = 1.2.dp.toPx())
                )
                // Infinite Tier Golden Stars (>365 days)
                val visualStars = stage.extraStarCount.coerceAtMost(5)
                for (s in 0 until visualStars) {
                    val spread = if (visualStars == 1) 0f else (s - (visualStars - 1) / 2f) * 0.36f
                    val angle = -PI.toFloat() / 2f + spread
                    val sx = auraCenter.x + cos(angle) * (ringR * 1.12f)
                    val sy = auraCenter.y + sin(angle) * (ringR * 1.12f)
                    drawCircle(
                        color = Color(0xFFFFDF7A),
                        radius = if (compact) 2.8f else 3.8f,
                        center = Offset(sx, sy)
                    )
                }
            }
        }

        val rootY = groundCenterY + h * 0.04f
        val treeScale = if (compact) {
            (minOf(w / 172.dp.toPx(), h / 184.dp.toPx())).coerceIn(0.68f, 0.96f)
        } else {
            (minOf(w / 320.dp.toPx(), h / 215.dp.toPx())).coerceIn(0.92f, 1.12f)
        }

        // Soft shaded soil/moss knoll right beneath the roots
        drawOval(
            color = if (isDark) Color(0xFF15291E) else Color(0xFF56AD70).copy(alpha = 0.45f),
            topLeft = Offset(cx - 32.dp.toPx() * treeScale, rootY - 6.dp.toPx() * treeScale),
            size = Size(64.dp.toPx() * treeScale, 15.dp.toPx() * treeScale)
        )

        scale(scale = treeScale, pivot = Offset(cx, rootY)) {
            rotate(degrees = treeSwayDeg, pivot = Offset(cx, rootY)) {
                when (stage.stageIndex) {
                    0 -> drawLivingStage0Sprout(
                        cx = cx,
                        rootY = rootY,
                        stemColor = stemColor,
                        leafLight = leafLight,
                        leafDeep = leafDeep,
                        path = treePath
                    )
                    1 -> drawLivingStage1Shoot(
                        cx = cx,
                        rootY = rootY,
                        stemColor = stemColor,
                        leafLight = leafLight,
                        leafDeep = leafDeep,
                        budColor = flowerPink,
                        flowerCore = flowerCore,
                        path = treePath
                    )
                    2 -> drawLivingStage2YoungBamboo(
                        cx = cx,
                        rootY = rootY,
                        stemColor = stemColor,
                        leafLight = leafLight,
                        leafDeep = leafDeep,
                        flowerPink = flowerPink,
                        flowerCore = flowerCore,
                        path = treePath
                    )
                    3 -> drawLivingStage2YoungTree(
                        cx = cx,
                        rootY = rootY,
                        trunkColor = trunkColor,
                        leafLight = leafLight,
                        leafMid = leafMid,
                        leafDeep = leafDeep,
                        flowerPink = flowerPink,
                        flowerCore = flowerCore
                    )
                    4 -> drawLivingStage3MatureTreeWithCompanion(
                        cx = cx,
                        rootY = rootY,
                        trunkColor = trunkColor,
                        stemColor = stemColor,
                        leafLight = leafLight,
                        leafMid = leafMid,
                        leafDeep = leafDeep,
                        flowerPink = flowerPink,
                        flowerCoral = flowerCoral,
                        flowerCore = flowerCore
                    )
                    5 -> drawLivingStage5BambooGrove(
                        cx = cx,
                        rootY = rootY,
                        stemColor = stemColor,
                        leafLight = leafLight,
                        leafMid = leafMid,
                        leafDeep = leafDeep,
                        flowerPink = flowerPink,
                        flowerCoral = flowerCoral,
                        flowerCore = flowerCore,
                        path = treePath
                    )
                    6 -> drawLivingStage4Grove(
                        cx = cx,
                        rootY = rootY,
                        trunkColor = trunkColor,
                        leafLight = leafLight,
                        leafMid = leafMid,
                        leafDeep = leafDeep,
                        flowerPink = flowerPink,
                        flowerCoral = flowerCoral,
                        flowerCore = flowerCore
                    )
                    7 -> drawLivingStage7SpiritTree(
                        cx = cx,
                        rootY = rootY,
                        trunkColor = trunkColor,
                        leafLight = leafLight,
                        leafMid = leafMid,
                        leafDeep = leafDeep,
                        flowerPink = flowerPink,
                        flowerCream = flowerCream,
                        flowerCore = flowerCore,
                        pulse = pulse
                    )
                    else -> drawLivingStage8WorldTree(
                        cx = cx,
                        rootY = rootY,
                        trunkColor = trunkColor,
                        leafLight = leafLight,
                        leafMid = leafMid,
                        leafDeep = leafDeep,
                        flowerPink = flowerPink,
                        flowerCoral = flowerCoral,
                        flowerCream = flowerCream,
                        flowerCore = flowerCore,
                        pulse = pulse
                    )
                }
            }

            // Natural mossy stones & tiny grass tuft hugging the tree base
            drawOval(
                color = if (isDark) Color(0xFF42594E) else Color(0xFFC4D1C5),
                topLeft = Offset(cx - 22.dp.toPx(), rootY - 3.dp.toPx()),
                size = Size(14.dp.toPx(), 8.dp.toPx())
            )
            drawOval(
                color = if (isDark) Color(0xFF364B41) else Color(0xFFB5C4B7),
                topLeft = Offset(cx + 10.dp.toPx(), rootY - 1.dp.toPx()),
                size = Size(11.dp.toPx(), 6.5.dp.toPx())
            )
            for (t in -2..2) {
                val tx = cx + t * 5.dp.toPx()
                drawLine(
                    color = leafDeep,
                    start = Offset(tx, rootY + 2.dp.toPx()),
                    end = Offset(tx + t * 2.5.dp.toPx(), rootY - 7.dp.toPx()),
                    strokeWidth = 2.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        // Dynamic Wildflowers blooming across the meadow based on today's step milestones (25/50/75/100%)
        val flowerSlots = listOf(
            0.22f to 0.80f, 0.78f to 0.80f, 0.35f to 0.86f,
            0.66f to 0.86f, 0.14f to 0.88f, 0.86f to 0.88f,
            0.28f to 0.77f, 0.72f to 0.77f, 0.44f to 0.90f,
            0.57f to 0.90f, 0.10f to 0.82f, 0.90f to 0.82f,
            0.40f to 0.81f, 0.61f to 0.81f, 0.24f to 0.92f,
            0.76f to 0.92f
        )
        val totalVisibleFlowers = minOf(
            flowerSlots.size,
            flowerTierCount + when {
                stage.stageIndex >= 8 -> 6
                stage.stageIndex >= 5 -> 4
                else -> 0
            }
        )
        for (i in 0 until totalVisibleFlowers) {
            val (fxRatio, fyRatio) = flowerSlots[i]
            val fx = w * fxRatio
            val fy = h * fyRatio
            val color = when (i % 3) {
                0 -> flowerPink
                1 -> flowerCoral
                else -> flowerCream
            }
            val petalR = (if (compact) 2.6f else 3.4f) * (if (i % 4 == 0) 1.15f else 0.95f)
            drawMiniWildflower(
                center = Offset(fx, fy),
                petalRadius = petalR,
                petalColor = color,
                coreColor = flowerCore
            )
        }

        // ============================================================
        // LAYER 5: AMBIENT LIFE PARTICLES (SUN DUST, PETALS, BUTTERFLY / FIREFLIES)
        // ============================================================
        if (isDark) {
            val fireflyCount = (if (isWorkoutDoneToday) 9 else 7) + if (stage.stageIndex >= 8) 4 else 0
            val ffColors = arrayOf(Color(0xFFFFE58F), Color(0xFFA8F5C4))
            for (i in 0 until fireflyCount) {
                val baseX = w * (0.14f + (i * 0.115f) % 0.74f)
                val baseY = h * (0.28f + (i * 0.145f) % 0.52f)
                val angle = slowPhase * 2f * PI.toFloat() + i * 1.1f
                val fx = baseX + cos(angle) * (if (compact) 9f else 18f)
                val fy = baseY + sin(angle * 1.3f) * (if (compact) 7f else 13f)
                val glow = 0.35f + 0.65f * ((sin(swayRad + i * 1.35f) + 1f) * 0.5f)
                val tint = ffColors[i % 2]
                drawCircle(
                    color = tint.copy(alpha = 0.28f * glow),
                    radius = if (compact) 6.5f else 9.5f,
                    center = Offset(fx, fy)
                )
                drawCircle(
                    color = Color(0xFFFFFBE6).copy(alpha = 0.92f * glow),
                    radius = if (compact) 2.0f else 2.8f,
                    center = Offset(fx, fy)
                )
            }
        } else {
            // 4-5 Warm golden sun-dust motes drifting softly
            val dustCount = if (compact) 4 else 5
            for (i in 0 until dustCount) {
                val p = (slowPhase + i * 0.21f) % 1f
                val dx = w * (0.16f + i * 0.17f) + sin(p * 2f * PI.toFloat() + i) * 10f
                val dy = h * (0.72f - p * 0.55f)
                val alpha = sin(p * PI.toFloat()) * (if (isWorkoutDoneToday) 0.62f else 0.45f)
                drawCircle(
                    color = Color(0xFFFFE79A).copy(alpha = alpha),
                    radius = if (compact) 2.2f else 3.0f,
                    center = Offset(dx, dy)
                )
            }

            // 2-5 Soft pink petals gliding on a gentle sine curve (richer falling petals at Ancient/World Tree)
            val petalCount = (if (compact) 2 else 3) + if (stage.stageIndex >= 6) 2 else 0
            for (i in 0 until petalCount) {
                val p = (slowPhase * 1.2f + i * 0.34f) % 1f
                val px = w * (0.20f + i * 0.28f) + sin(p * 2f * PI.toFloat() + i) * 18f
                val py = h * (0.08f + p * 0.72f)
                val alpha = sin(p * PI.toFloat()).coerceIn(0f, 1f) * 0.82f
                rotate(degrees = p * 220f + i * 50f, pivot = Offset(px, py)) {
                    drawOval(
                        color = flowerPink.copy(alpha = alpha),
                        topLeft = Offset(px - 3.6f, py - 2.0f),
                        size = Size(7.2f, 4.0f)
                    )
                }
            }

            // 1 Tiny pastel butterfly fluttering along a smooth figure-8 loop above the canopy
            val bAngle = slowPhase * 2f * PI.toFloat()
            val bx = cx + sin(bAngle) * (w * (if (compact) 0.24f else 0.28f))
            val by = h * 0.32f + sin(bAngle * 2f) * (h * 0.08f)
            val wingFlap = 0.35f + 0.65f * abs(sin(swayRad * 3.0f))
            val wingSize = if (compact) 4.4f else 6.0f
            drawMiniButterfly(
                center = Offset(bx, by),
                wingSize = wingSize,
                flapScale = wingFlap,
                wingColor = flowerPink,
                accentColor = Color(0xFFFFE599)
            )
        }
    }
}

/**
 * Subtle translucent botanical twig watermark for the bottom-right corner of the Top Quote Card.
 */
@Composable
fun QuoteBotanicalWatermark(
    color: Color,
    modifier: Modifier = Modifier
) {
    val twigPath = remember { Path() }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        twigPath.reset()
        twigPath.moveTo(w * 0.92f, h * 0.96f)
        twigPath.quadraticTo(w * 0.58f, h * 0.62f, w * 0.22f, h * 0.16f)
        drawPath(
            path = twigPath,
            color = color.copy(alpha = 0.09f),
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
        )
        val leafOffsets = listOf(
            Triple(0.72f, 0.72f, -15f),
            Triple(0.56f, 0.55f, -72f),
            Triple(0.45f, 0.44f, -12f),
            Triple(0.30f, 0.26f, -68f)
        )
        for ((lx, ly, deg) in leafOffsets) {
            rotate(degrees = deg, pivot = Offset(w * lx, h * ly)) {
                drawOval(
                    color = color.copy(alpha = 0.08f),
                    topLeft = Offset(w * lx, h * ly - 5.dp.toPx()),
                    size = Size(18.dp.toPx(), 9.dp.toPx())
                )
            }
        }
    }
}

// ==================== INTERNAL DRAWING HELPERS ====================

private fun DrawScope.drawSoftCloud(center: Offset, scale: Float, color: Color) {
    val r = 13.dp.toPx() * scale
    drawCircle(color, radius = r * 0.85f, center = Offset(center.x - r * 0.95f, center.y + r * 0.12f))
    drawCircle(color, radius = r * 1.12f, center = Offset(center.x, center.y - r * 0.15f))
    drawCircle(color, radius = r * 0.82f, center = Offset(center.x + r * 0.98f, center.y + r * 0.14f))
}

private fun DrawScope.drawMiniWildflower(
    center: Offset,
    petalRadius: Float,
    petalColor: Color,
    coreColor: Color
) {
    for (i in 0 until 5) {
        val a = (i * 2.0 * PI / 5.0).toFloat()
        drawCircle(
            color = petalColor,
            radius = petalRadius * 0.72f,
            center = Offset(
                center.x + cos(a) * petalRadius * 0.85f,
                center.y + sin(a) * petalRadius * 0.85f
            )
        )
    }
    drawCircle(color = coreColor, radius = petalRadius * 0.55f, center = center)
}

private fun DrawScope.drawMiniButterfly(
    center: Offset,
    wingSize: Float,
    flapScale: Float,
    wingColor: Color,
    accentColor: Color
) {
    val wX = wingSize * flapScale
    drawOval(
        color = wingColor.copy(alpha = 0.88f),
        topLeft = Offset(center.x - wX * 1.45f, center.y - wingSize * 0.95f),
        size = Size(wX * 1.35f, wingSize * 1.1f)
    )
    drawOval(
        color = accentColor.copy(alpha = 0.88f),
        topLeft = Offset(center.x + wX * 0.10f, center.y - wingSize * 0.95f),
        size = Size(wX * 1.35f, wingSize * 1.1f)
    )
    drawOval(
        color = wingColor.copy(alpha = 0.72f),
        topLeft = Offset(center.x - wX * 1.10f, center.y + wingSize * 0.05f),
        size = Size(wX * 1.0f, wingSize * 0.78f)
    )
    drawOval(
        color = accentColor.copy(alpha = 0.72f),
        topLeft = Offset(center.x + wX * 0.10f, center.y + wingSize * 0.05f),
        size = Size(wX * 1.0f, wingSize * 0.78f)
    )
    drawLine(
        color = Color(0xFF4F3840),
        start = Offset(center.x, center.y - wingSize * 0.55f),
        end = Offset(center.x, center.y + wingSize * 0.65f),
        strokeWidth = 1.6f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawBotanicalLeaf(
    pivot: Offset,
    length: Float,
    width: Float,
    angleDeg: Float,
    color: Color,
    path: Path
) {
    rotate(degrees = angleDeg, pivot = pivot) {
        path.reset()
        path.moveTo(pivot.x, pivot.y)
        path.quadraticTo(pivot.x - width, pivot.y - length * 0.45f, pivot.x, pivot.y - length)
        path.quadraticTo(pivot.x + width, pivot.y - length * 0.45f, pivot.x, pivot.y)
        path.close()
        drawPath(path, color = color)
    }
}

private fun DrawScope.drawLivingStage0Sprout(
    cx: Float,
    rootY: Float,
    stemColor: Color,
    leafLight: Color,
    leafDeep: Color,
    path: Path
) {
    val topY = rootY - 28.dp.toPx()
    drawLine(
        color = stemColor,
        start = Offset(cx, rootY),
        end = Offset(cx, topY),
        strokeWidth = 4.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawBotanicalLeaf(Offset(cx, topY + 2.dp.toPx()), 24.dp.toPx(), 10.dp.toPx(), -44f, leafLight, path)
    drawBotanicalLeaf(Offset(cx, topY + 3.dp.toPx()), 22.dp.toPx(), 9.dp.toPx(), 42f, leafDeep, path)
    // Morning dewdrop glistening on the left sprout leaf
    val dewCenter = Offset(cx - 12.dp.toPx(), topY - 8.dp.toPx())
    drawCircle(color = Color(0xFFD6F6FF), radius = 3.2.dp.toPx(), center = dewCenter)
    drawCircle(
        color = Color.White,
        radius = 1.2.dp.toPx(),
        center = Offset(dewCenter.x - 0.9.dp.toPx(), dewCenter.y - 0.9.dp.toPx())
    )
}

private fun DrawScope.drawLivingStage1Shoot(
    cx: Float,
    rootY: Float,
    stemColor: Color,
    leafLight: Color,
    leafDeep: Color,
    budColor: Color,
    flowerCore: Color,
    path: Path
) {
    val topY = rootY - 58.dp.toPx()
    drawLine(
        color = stemColor,
        start = Offset(cx, rootY),
        end = Offset(cx, topY),
        strokeWidth = 5.5.dp.toPx(),
        cap = StrokeCap.Round
    )
    // Bamboo nodes
    drawLine(
        color = leafLight.copy(alpha = 0.7f),
        start = Offset(cx - 3.5.dp.toPx(), rootY - 20.dp.toPx()),
        end = Offset(cx + 3.5.dp.toPx(), rootY - 20.dp.toPx()),
        strokeWidth = 1.8.dp.toPx()
    )
    drawLine(
        color = leafLight.copy(alpha = 0.7f),
        start = Offset(cx - 3.dp.toPx(), rootY - 40.dp.toPx()),
        end = Offset(cx + 3.dp.toPx(), rootY - 40.dp.toPx()),
        strokeWidth = 1.8.dp.toPx()
    )
    drawBotanicalLeaf(Offset(cx, rootY - 22.dp.toPx()), 28.dp.toPx(), 10.dp.toPx(), -52f, leafDeep, path)
    drawBotanicalLeaf(Offset(cx, rootY - 34.dp.toPx()), 28.dp.toPx(), 10.dp.toPx(), 50f, leafLight, path)
    drawBotanicalLeaf(Offset(cx, topY + 4.dp.toPx()), 25.dp.toPx(), 9.dp.toPx(), -30f, leafLight, path)
    drawBotanicalLeaf(Offset(cx, topY + 4.dp.toPx()), 23.dp.toPx(), 8.5.dp.toPx(), 32f, leafDeep, path)
    // Pink bud at apex + tiny blossom by the root
    drawCircle(color = budColor, radius = 5.dp.toPx(), center = Offset(cx, topY - 4.dp.toPx()))
    drawMiniWildflower(Offset(cx - 16.dp.toPx(), rootY - 4.dp.toPx()), 3.5.dp.toPx(), budColor, flowerCore)
    drawMiniWildflower(Offset(cx + 15.dp.toPx(), rootY - 3.dp.toPx()), 3.dp.toPx(), budColor, flowerCore)
}

private fun DrawScope.drawLivingStage2YoungTree(
    cx: Float,
    rootY: Float,
    trunkColor: Color,
    leafLight: Color,
    leafMid: Color,
    leafDeep: Color,
    flowerPink: Color,
    flowerCore: Color
) {
    val crownY = rootY - 56.dp.toPx()
    drawLine(
        color = trunkColor,
        start = Offset(cx, rootY),
        end = Offset(cx, crownY + 10.dp.toPx()),
        strokeWidth = 7.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawCircle(leafDeep, radius = 26.dp.toPx(), center = Offset(cx - 16.dp.toPx(), crownY + 6.dp.toPx()))
    drawCircle(leafDeep, radius = 24.dp.toPx(), center = Offset(cx + 17.dp.toPx(), crownY + 8.dp.toPx()))
    drawCircle(leafMid, radius = 30.dp.toPx(), center = Offset(cx, crownY - 4.dp.toPx()))
    drawCircle(leafLight, radius = 20.dp.toPx(), center = Offset(cx - 8.dp.toPx(), crownY - 12.dp.toPx()))
    drawMiniWildflower(Offset(cx - 14.dp.toPx(), crownY - 8.dp.toPx()), 4.5.dp.toPx(), flowerPink, flowerCore)
    drawMiniWildflower(Offset(cx + 14.dp.toPx(), crownY + 2.dp.toPx()), 4.dp.toPx(), flowerPink, flowerCore)
    drawMiniWildflower(Offset(cx + 2.dp.toPx(), crownY - 16.dp.toPx()), 3.8.dp.toPx(), flowerPink, flowerCore)
}

private fun DrawScope.drawLivingStage3MatureTreeWithCompanion(
    cx: Float,
    rootY: Float,
    trunkColor: Color,
    stemColor: Color,
    leafLight: Color,
    leafMid: Color,
    leafDeep: Color,
    flowerPink: Color,
    flowerCoral: Color,
    flowerCore: Color
) {
    // Companion baby tree growing naturally on the right
    val compX = cx + 38.dp.toPx()
    val compTopY = rootY - 28.dp.toPx()
    drawLine(
        color = stemColor,
        start = Offset(compX, rootY + 2.dp.toPx()),
        end = Offset(compX, compTopY + 4.dp.toPx()),
        strokeWidth = 3.5.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawCircle(leafMid, radius = 14.dp.toPx(), center = Offset(compX, compTopY))
    drawCircle(leafLight, radius = 9.dp.toPx(), center = Offset(compX - 4.dp.toPx(), compTopY - 4.dp.toPx()))
    drawMiniWildflower(Offset(compX + 4.dp.toPx(), compTopY - 2.dp.toPx()), 2.8.dp.toPx(), flowerPink, flowerCore)

    // Main mature tree
    val crownY = rootY - 68.dp.toPx()
    drawLine(
        color = trunkColor,
        start = Offset(cx, rootY),
        end = Offset(cx, crownY + 14.dp.toPx()),
        strokeWidth = 9.5.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = trunkColor,
        start = Offset(cx, rootY - 26.dp.toPx()),
        end = Offset(cx - 18.dp.toPx(), crownY + 18.dp.toPx()),
        strokeWidth = 5.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = trunkColor,
        start = Offset(cx, rootY - 30.dp.toPx()),
        end = Offset(cx + 18.dp.toPx(), crownY + 18.dp.toPx()),
        strokeWidth = 5.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawCircle(leafDeep, radius = 30.dp.toPx(), center = Offset(cx - 24.dp.toPx(), crownY + 10.dp.toPx()))
    drawCircle(leafDeep, radius = 28.dp.toPx(), center = Offset(cx + 24.dp.toPx(), crownY + 12.dp.toPx()))
    drawCircle(leafMid, radius = 35.dp.toPx(), center = Offset(cx, crownY - 2.dp.toPx()))
    drawCircle(leafLight, radius = 24.dp.toPx(), center = Offset(cx - 11.dp.toPx(), crownY - 14.dp.toPx()))
    drawCircle(leafLight, radius = 19.dp.toPx(), center = Offset(cx + 14.dp.toPx(), crownY - 8.dp.toPx()))

    val blossoms = listOf(
        Offset(cx - 22.dp.toPx(), crownY + 6.dp.toPx()),
        Offset(cx - 8.dp.toPx(), crownY - 16.dp.toPx()),
        Offset(cx + 16.dp.toPx(), crownY - 6.dp.toPx()),
        Offset(cx + 24.dp.toPx(), crownY + 12.dp.toPx())
    )
    blossoms.forEach { drawMiniWildflower(it, 4.4.dp.toPx(), flowerPink, flowerCore) }
    drawCircle(flowerCoral, radius = 3.5.dp.toPx(), center = Offset(cx - 14.dp.toPx(), crownY + 16.dp.toPx()))
    drawCircle(flowerCoral, radius = 3.5.dp.toPx(), center = Offset(cx + 6.dp.toPx(), crownY + 8.dp.toPx()))
}

private fun DrawScope.drawLivingStage4Grove(
    cx: Float,
    rootY: Float,
    trunkColor: Color,
    leafLight: Color,
    leafMid: Color,
    leafDeep: Color,
    flowerPink: Color,
    flowerCoral: Color,
    flowerCore: Color
) {
    // Left secondary trunk
    drawLine(
        color = trunkColor,
        start = Offset(cx - 26.dp.toPx(), rootY + 2.dp.toPx()),
        end = Offset(cx - 34.dp.toPx(), rootY - 48.dp.toPx()),
        strokeWidth = 6.dp.toPx(),
        cap = StrokeCap.Round
    )
    // Right secondary trunk
    drawLine(
        color = trunkColor,
        start = Offset(cx + 26.dp.toPx(), rootY + 2.dp.toPx()),
        end = Offset(cx + 34.dp.toPx(), rootY - 44.dp.toPx()),
        strokeWidth = 6.dp.toPx(),
        cap = StrokeCap.Round
    )
    // Central main trunk
    val crownY = rootY - 72.dp.toPx()
    drawLine(
        color = trunkColor,
        start = Offset(cx, rootY),
        end = Offset(cx, crownY + 14.dp.toPx()),
        strokeWidth = 10.dp.toPx(),
        cap = StrokeCap.Round
    )

    drawCircle(leafDeep, radius = 26.dp.toPx(), center = Offset(cx - 38.dp.toPx(), crownY + 24.dp.toPx()))
    drawCircle(leafDeep, radius = 26.dp.toPx(), center = Offset(cx + 38.dp.toPx(), crownY + 26.dp.toPx()))
    drawCircle(leafMid, radius = 34.dp.toPx(), center = Offset(cx - 18.dp.toPx(), crownY + 4.dp.toPx()))
    drawCircle(leafMid, radius = 34.dp.toPx(), center = Offset(cx + 18.dp.toPx(), crownY + 6.dp.toPx()))
    drawCircle(leafLight, radius = 30.dp.toPx(), center = Offset(cx, crownY - 12.dp.toPx()))

    val blossoms = listOf(
        Offset(cx - 36.dp.toPx(), crownY + 20.dp.toPx()),
        Offset(cx - 16.dp.toPx(), crownY - 4.dp.toPx()),
        Offset(cx + 4.dp.toPx(), crownY - 18.dp.toPx()),
        Offset(cx + 22.dp.toPx(), crownY + 2.dp.toPx()),
        Offset(cx + 38.dp.toPx(), crownY + 22.dp.toPx())
    )
    blossoms.forEach { drawMiniWildflower(it, 4.5.dp.toPx(), flowerPink, flowerCore) }
    drawCircle(flowerCoral, radius = 3.8.dp.toPx(), center = Offset(cx - 24.dp.toPx(), crownY + 14.dp.toPx()))
    drawCircle(flowerCoral, radius = 3.8.dp.toPx(), center = Offset(cx + 12.dp.toPx(), crownY + 14.dp.toPx()))
    drawCircle(flowerCoral, radius = 3.4.dp.toPx(), center = Offset(cx - 2.dp.toPx(), crownY + 4.dp.toPx()))
}

private fun DrawScope.drawLivingStage5GreatTree(
    cx: Float,
    rootY: Float,
    trunkColor: Color,
    leafLight: Color,
    leafMid: Color,
    leafDeep: Color,
    flowerPink: Color,
    flowerCoral: Color,
    flowerCream: Color,
    flowerCore: Color
) {
    val crownY = rootY - 78.dp.toPx()
    // Strong majestic trunk & wide branches
    drawLine(
        color = trunkColor,
        start = Offset(cx, rootY + 2.dp.toPx()),
        end = Offset(cx, crownY + 16.dp.toPx()),
        strokeWidth = 12.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = trunkColor,
        start = Offset(cx - 2.dp.toPx(), rootY - 26.dp.toPx()),
        end = Offset(cx - 34.dp.toPx(), crownY + 26.dp.toPx()),
        strokeWidth = 7.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = trunkColor,
        start = Offset(cx + 2.dp.toPx(), rootY - 26.dp.toPx()),
        end = Offset(cx + 34.dp.toPx(), crownY + 26.dp.toPx()),
        strokeWidth = 7.dp.toPx(),
        cap = StrokeCap.Round
    )

    // Layered majestic canopy
    drawCircle(leafDeep, radius = 32.dp.toPx(), center = Offset(cx - 42.dp.toPx(), crownY + 24.dp.toPx()))
    drawCircle(leafDeep, radius = 32.dp.toPx(), center = Offset(cx + 42.dp.toPx(), crownY + 24.dp.toPx()))
    drawCircle(leafMid, radius = 38.dp.toPx(), center = Offset(cx - 20.dp.toPx(), crownY + 4.dp.toPx()))
    drawCircle(leafMid, radius = 38.dp.toPx(), center = Offset(cx + 20.dp.toPx(), crownY + 4.dp.toPx()))
    drawCircle(leafLight, radius = 34.dp.toPx(), center = Offset(cx, crownY - 14.dp.toPx()))
    drawCircle(leafLight.copy(alpha = 0.85f), radius = 20.dp.toPx(), center = Offset(cx - 26.dp.toPx(), crownY - 6.dp.toPx()))
    drawCircle(leafLight.copy(alpha = 0.85f), radius = 20.dp.toPx(), center = Offset(cx + 26.dp.toPx(), crownY - 6.dp.toPx()))

    // Radiant blossoms & berries crowning the Great Tree
    val pinkBlossoms = listOf(
        Offset(cx - 42.dp.toPx(), crownY + 18.dp.toPx()),
        Offset(cx - 22.dp.toPx(), crownY - 8.dp.toPx()),
        Offset(cx, crownY - 24.dp.toPx()),
        Offset(cx + 22.dp.toPx(), crownY - 8.dp.toPx()),
        Offset(cx + 42.dp.toPx(), crownY + 18.dp.toPx())
    )
    pinkBlossoms.forEach { drawMiniWildflower(it, 4.8.dp.toPx(), flowerPink, flowerCore) }
    drawMiniWildflower(Offset(cx - 10.dp.toPx(), crownY + 8.dp.toPx()), 4.dp.toPx(), flowerCream, flowerCore)
    drawMiniWildflower(Offset(cx + 12.dp.toPx(), crownY + 10.dp.toPx()), 4.dp.toPx(), flowerCream, flowerCore)
    drawCircle(flowerCoral, radius = 4.dp.toPx(), center = Offset(cx - 28.dp.toPx(), crownY + 12.dp.toPx()))
    drawCircle(flowerCoral, radius = 4.dp.toPx(), center = Offset(cx + 28.dp.toPx(), crownY + 12.dp.toPx()))
    drawCircle(flowerCoral, radius = 3.6.dp.toPx(), center = Offset(cx, crownY - 2.dp.toPx()))
}

private fun DrawScope.drawLivingStage2YoungBamboo(
    cx: Float,
    rootY: Float,
    stemColor: Color,
    leafLight: Color,
    leafDeep: Color,
    flowerPink: Color,
    flowerCore: Color,
    path: Path
) {
    val topY = rootY - 76.dp.toPx()
    // Slender segmented green bamboo culm
    drawLine(
        color = stemColor,
        start = Offset(cx, rootY),
        end = Offset(cx, topY),
        strokeWidth = 6.dp.toPx(),
        cap = StrokeCap.Round
    )
    for (n in 1..4) {
        val ny = rootY - n * 16.dp.toPx()
        drawLine(
            color = leafLight,
            start = Offset(cx - 4.2.dp.toPx(), ny),
            end = Offset(cx + 4.2.dp.toPx(), ny),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
    drawBotanicalLeaf(Offset(cx, rootY - 22.dp.toPx()), 30.dp.toPx(), 9.dp.toPx(), -56f, leafDeep, path)
    drawBotanicalLeaf(Offset(cx, rootY - 34.dp.toPx()), 30.dp.toPx(), 9.dp.toPx(), 54f, leafLight, path)
    drawBotanicalLeaf(Offset(cx, rootY - 50.dp.toPx()), 28.dp.toPx(), 8.5.dp.toPx(), -46f, leafLight, path)
    drawBotanicalLeaf(Offset(cx, rootY - 58.dp.toPx()), 28.dp.toPx(), 8.5.dp.toPx(), 44f, leafDeep, path)
    drawBotanicalLeaf(Offset(cx, topY + 6.dp.toPx()), 24.dp.toPx(), 8.dp.toPx(), -22f, leafLight, path)
    drawBotanicalLeaf(Offset(cx, topY + 6.dp.toPx()), 22.dp.toPx(), 7.5.dp.toPx(), 24f, leafDeep, path)

    // 2 delicate pink blossoms
    drawMiniWildflower(Offset(cx - 14.dp.toPx(), rootY - 56.dp.toPx()), 4.dp.toPx(), flowerPink, flowerCore)
    drawMiniWildflower(Offset(cx + 12.dp.toPx(), topY + 2.dp.toPx()), 4.2.dp.toPx(), flowerPink, flowerCore)
}

private fun DrawScope.drawLivingStage5BambooGrove(
    cx: Float,
    rootY: Float,
    stemColor: Color,
    leafLight: Color,
    leafMid: Color,
    leafDeep: Color,
    flowerPink: Color,
    flowerCoral: Color,
    flowerCore: Color,
    path: Path
) {
    // 5 lush clustered bamboo stalks forming a serene East Asian grove
    val stalks = listOf(
        Triple(-30f, 64f, -7f),
        Triple(-15f, 80f, -3f),
        Triple(0f, 88f, 0f),
        Triple(16f, 78f, 4f),
        Triple(31f, 62f, 8f)
    )
    for ((xOff, hDp, leanDp) in stalks) {
        val sx = cx + xOff.dp.toPx()
        val topX = sx + leanDp.dp.toPx()
        val topY = rootY - hDp.dp.toPx()
        drawLine(
            color = if (xOff == 0f) leafMid else stemColor,
            start = Offset(sx, rootY + 2.dp.toPx()),
            end = Offset(topX, topY),
            strokeWidth = (if (xOff == 0f) 6.5f else 5.2f).dp.toPx(),
            cap = StrokeCap.Round
        )
        for (n in 1..3) {
            val frac = n / 4f
            val nx = sx + (topX - sx) * frac
            val ny = rootY - hDp.dp.toPx() * frac
            drawLine(
                color = leafLight.copy(alpha = 0.8f),
                start = Offset(nx - 3.5.dp.toPx(), ny),
                end = Offset(nx + 3.5.dp.toPx(), ny),
                strokeWidth = 1.6.dp.toPx()
            )
        }
        drawBotanicalLeaf(Offset(topX, topY + 14.dp.toPx()), 24.dp.toPx(), 7.5.dp.toPx(), -48f, leafDeep, path)
        drawBotanicalLeaf(Offset(topX, topY + 10.dp.toPx()), 24.dp.toPx(), 7.5.dp.toPx(), 46f, leafLight, path)
        drawBotanicalLeaf(Offset(topX, topY + 2.dp.toPx()), 22.dp.toPx(), 7.dp.toPx(), if (xOff < 0f) -24f else 24f, leafMid, path)
    }

    // Dense flower carpet framing the grove
    val groveBlossoms = listOf(
        Offset(cx - 32.dp.toPx(), rootY - 6.dp.toPx()),
        Offset(cx - 18.dp.toPx(), rootY - 22.dp.toPx()),
        Offset(cx + 2.dp.toPx(), rootY - 68.dp.toPx()),
        Offset(cx + 20.dp.toPx(), rootY - 26.dp.toPx()),
        Offset(cx + 34.dp.toPx(), rootY - 6.dp.toPx())
    )
    groveBlossoms.forEach { drawMiniWildflower(it, 4.2.dp.toPx(), flowerPink, flowerCore) }
    drawCircle(flowerCoral, radius = 3.2.dp.toPx(), center = Offset(cx - 10.dp.toPx(), rootY - 8.dp.toPx()))
    drawCircle(flowerCoral, radius = 3.2.dp.toPx(), center = Offset(cx + 12.dp.toPx(), rootY - 8.dp.toPx()))
}

private fun DrawScope.drawLivingStage7SpiritTree(
    cx: Float,
    rootY: Float,
    trunkColor: Color,
    leafLight: Color,
    leafMid: Color,
    leafDeep: Color,
    flowerPink: Color,
    flowerCream: Color,
    flowerCore: Color,
    pulse: Float
) {
    // Ancient tree base glowing with gentle spirit energy
    drawLivingStage5GreatTree(
        cx = cx,
        rootY = rootY,
        trunkColor = trunkColor,
        leafLight = leafLight,
        leafMid = leafMid,
        leafDeep = leafDeep,
        flowerPink = flowerPink,
        flowerCoral = flowerCream,
        flowerCream = flowerCream,
        flowerCore = flowerCore
    )
    val crownY = rootY - 78.dp.toPx()
    // Soft luminous spirit motes nestled in the canopy
    val spiritSpots = listOf(
        Offset(cx - 34.dp.toPx(), crownY + 12.dp.toPx()),
        Offset(cx - 14.dp.toPx(), crownY - 16.dp.toPx()),
        Offset(cx + 16.dp.toPx(), crownY - 12.dp.toPx()),
        Offset(cx + 34.dp.toPx(), crownY + 14.dp.toPx()),
        Offset(cx, crownY + 6.dp.toPx())
    )
    for (pt in spiritSpots) {
        drawCircle(
            color = Color(0xFFFFF4C2).copy(alpha = 0.36f * pulse),
            radius = 9.dp.toPx(),
            center = pt
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.88f * pulse),
            radius = 2.4.dp.toPx(),
            center = pt
        )
    }
}

private fun DrawScope.drawLivingStage8WorldTree(
    cx: Float,
    rootY: Float,
    trunkColor: Color,
    leafLight: Color,
    leafMid: Color,
    leafDeep: Color,
    flowerPink: Color,
    flowerCoral: Color,
    flowerCream: Color,
    flowerCore: Color,
    pulse: Float
) {
    val crownY = rootY - 82.dp.toPx()
    // Ancient monumental roots & grand luminous trunk
    drawLine(
        color = trunkColor,
        start = Offset(cx - 18.dp.toPx(), rootY + 3.dp.toPx()),
        end = Offset(cx - 4.dp.toPx(), rootY - 14.dp.toPx()),
        strokeWidth = 6.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = trunkColor,
        start = Offset(cx + 18.dp.toPx(), rootY + 3.dp.toPx()),
        end = Offset(cx + 4.dp.toPx(), rootY - 14.dp.toPx()),
        strokeWidth = 6.dp.toPx(),
        cap = StrokeCap.Round
    )

    drawLivingStage5GreatTree(
        cx = cx,
        rootY = rootY,
        trunkColor = trunkColor,
        leafLight = leafLight,
        leafMid = leafMid,
        leafDeep = leafDeep,
        flowerPink = flowerPink,
        flowerCoral = flowerCoral,
        flowerCream = flowerCream,
        flowerCore = flowerCore
    )

    // Luminous golden-emerald veins running up the World Tree heart
    drawLine(
        color = Color(0xFFFFE59E).copy(alpha = 0.55f * pulse),
        start = Offset(cx, rootY - 4.dp.toPx()),
        end = Offset(cx, crownY + 18.dp.toPx()),
        strokeWidth = 2.2.dp.toPx(),
        cap = StrokeCap.Round
    )

    // Crown blossom + celestial golden starlights woven into the canopy
    drawMiniWildflower(Offset(cx, crownY - 30.dp.toPx()), 5.8.dp.toPx(), flowerCream, flowerCore)
    val starlights = listOf(
        Offset(cx - 44.dp.toPx(), crownY + 8.dp.toPx()),
        Offset(cx - 26.dp.toPx(), crownY - 18.dp.toPx()),
        Offset(cx, crownY - 30.dp.toPx()),
        Offset(cx + 26.dp.toPx(), crownY - 18.dp.toPx()),
        Offset(cx + 44.dp.toPx(), crownY + 8.dp.toPx()),
        Offset(cx - 12.dp.toPx(), crownY + 14.dp.toPx()),
        Offset(cx + 12.dp.toPx(), crownY + 14.dp.toPx())
    )
    for (pt in starlights) {
        drawCircle(
            color = Color(0xFFFFE59E).copy(alpha = 0.40f * pulse),
            radius = 8.5.dp.toPx(),
            center = pt
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.92f * pulse),
            radius = 2.3.dp.toPx(),
            center = pt
        )
    }
}
