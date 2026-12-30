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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import com.shifthealth.app.R
import com.shifthealth.app.ui.theme.LocalGardenColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun warriorStageForDays(completeDays: Long): PlantGrowthStage = when {
    completeDays <= 2L -> PlantGrowthStage(0, R.string.warrior_stage_0_title, R.string.warrior_stage_0_desc)
    completeDays <= 6L -> PlantGrowthStage(1, R.string.warrior_stage_1_title, R.string.warrior_stage_1_desc)
    completeDays <= 20L -> PlantGrowthStage(2, R.string.warrior_stage_2_title, R.string.warrior_stage_2_desc)
    completeDays <= 59L -> PlantGrowthStage(3, R.string.warrior_stage_3_title, R.string.warrior_stage_3_desc)
    completeDays <= 89L -> PlantGrowthStage(4, R.string.warrior_stage_4_title, R.string.warrior_stage_4_desc)
    else -> PlantGrowthStage(5, R.string.warrior_stage_5_title, R.string.warrior_stage_5_desc)
}

/**
 * 5-Layer Living Battlefield & Evolving Warrior Scene rendered purely via Jetpack Compose Canvas.
 * Matches [LivingGardenCanvas] parameters for smooth Crossfade switching in both Compact (Home)
 * and Full Panoramic (Battlefield tab) layouts.
 *
 * Adapts to both Warrior Dark ("Đêm Huyết Chiến") and Warrior Light ("Sa Trường Bình Minh"),
 * links live to daily steps (braziers/torches at 25/50/75/100%), workout completion (glowing blade
 * & intensified battle aura), and good sleep (clearer sky & sharper blood moon / dawn sun).
 */
@Composable
fun LivingWarriorCanvas(
    completeDays: Long,
    todaySteps: Int = 0,
    stepGoal: Int = 8000,
    isWorkoutDoneToday: Boolean = false,
    isLatestSleepGood: Boolean = false,
    animationsEnabled: Boolean = true,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isDark = LocalGardenColors.current.isDark
    val stage = warriorStageForDays(completeDays)

    val stepRatio = if (stepGoal > 0) (todaySteps.toFloat() / stepGoal.toFloat()).coerceIn(0f, 1.5f) else 0f
    val litTorchesCount = when {
        stepRatio >= 1.0f -> 4
        stepRatio >= 0.75f -> 3
        stepRatio >= 0.50f -> 2
        stepRatio >= 0.25f -> 1
        else -> 0
    }

    // Shared lightweight InfiniteTransition when animations are enabled
    val slowPhase: Float
    val swayRad: Float
    if (animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "living_warrior_transition")
        val animatedSlow by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 15000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "warrior_slow_phase"
        )
        val animatedSway by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "warrior_sway_rad"
        )
        slowPhase = animatedSlow
        swayRad = animatedSway
    } else {
        slowPhase = 0.32f
        swayRad = 0.85f
    }

    // Reusable Paths to avoid allocations inside onDraw
    val terrainPath = remember { Path() }
    val bannerPath = remember { Path() }
    val warriorPath = remember { Path() }

    // Dual-mode Battlefield Palettes
    val skyTop = if (isDark) {
        if (isLatestSleepGood) Color(0xFF17090C) else Color(0xFF1A0B0E)
    } else {
        if (isLatestSleepGood) Color(0xFFFEEFE8) else Color(0xFFFCE9E2)
    }
    val skyBottom = if (isDark) {
        if (isLatestSleepGood) Color(0xFF3E1419) else Color(0xFF381216)
    } else {
        if (isLatestSleepGood) Color(0xFFF6CEBE) else Color(0xFFF4C8B8)
    }

    val farMountainColor = if (isDark) Color(0xFF271115) else Color(0xFFDDA89B)
    val midMountainColor = if (isDark) Color(0xFF1E0D11) else Color(0xFFC28277)
    val cliffTopColor = if (isDark) Color(0xFF2C181B) else Color(0xFF8C645E)
    val cliffBottomColor = if (isDark) Color(0xFF140B0D) else Color(0xFF5D3F3B)
    val cliffHighlightColor = if (isDark) Color(0xFF47272B) else Color(0xFFA97F78)

    val crimsonBanner = if (isDark) Color(0xFFB71C1C) else Color(0xFFA31616)
    val crimsonBright = if (isDark) Color(0xFFE53935) else Color(0xFFC62828)
    val bronzeGold = if (isDark) Color(0xFFE5A94C) else Color(0xFFB87B28)
    val brightGold = if (isDark) Color(0xFFFFD57A) else Color(0xFFE2A84B)
    val flameOrange = if (isDark) Color(0xFFFF7043) else Color(0xFFE65100)
    val flameCore = if (isDark) Color(0xFFFFE082) else Color(0xFFFFCC80)
    val armorDark = if (isDark) Color(0xFF2E2225) else Color(0xFF38282B)
    val armorSteel = if (isDark) Color(0xFF6B5C60) else Color(0xFF5C4B4F)
    val armorHighlight = if (isDark) Color(0xFF9C8B90) else Color(0xFF8A777C)
    val bladeSteel = if (isDark) Color(0xFFE8E2E4) else Color(0xFFD8D0D2)
    val emberCrackColor = if (isDark) Color(0xFFFF5722) else Color(0xFFC84A20)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val pulse = 0.78f + 0.22f * sin(swayRad)
        val fastFlicker = 0.72f + 0.28f * sin(swayRad * 2.4f)

        // ============================================================
        // LAYER 1: BATTLEFIELD SKY, BLOOD MOON / DAWN SUN & SMOKE/CLOUDS
        // ============================================================
        drawRect(
            brush = Brush.verticalGradient(listOf(skyTop, skyBottom)),
            size = size
        )

        // Warm horizon fire/dawn haze
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    (if (isDark) Color(0xFFB71C1C) else Color(0xFFE57350)).copy(
                        alpha = (if (isDark) 0.28f else 0.26f) * pulse
                    ),
                    Color.Transparent
                ),
                center = Offset(cx, h * 0.66f),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(cx, h * 0.66f)
        )

        if (isDark) {
            // Subtle distant stars visible when sky is clear (good sleep)
            val starCount = if (isLatestSleepGood) 10 else 5
            for (i in 0 until starCount) {
                val sx = w * (0.07f + (i * 0.191f) % 0.86f)
                val sy = h * (0.07f + (i * 0.129f) % 0.28f)
                val alpha = (if (isLatestSleepGood) 0.65f else 0.30f) *
                    (0.4f + 0.6f * ((sin(swayRad + i * 1.2f) + 1f) * 0.5f))
                drawCircle(
                    color = Color(0xFFFFE5D9).copy(alpha = alpha),
                    radius = if (compact) 1.0f else 1.4f,
                    center = Offset(sx, sy)
                )
            }

            // Blood Moon (sharp & vivid when latest sleep was Good Sleep)
            val moonCenter = Offset(w * 0.78f, h * 0.22f)
            val moonRadius = (if (compact) 14f else 22f) * (w / 320f).coerceIn(0.75f, 1.2f)
            val haloAlpha = if (isLatestSleepGood) 0.44f else 0.26f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFE53935).copy(alpha = haloAlpha * pulse),
                        Color(0xFFFF7043).copy(alpha = (haloAlpha * 0.42f) * pulse),
                        Color.Transparent
                    ),
                    center = moonCenter,
                    radius = moonRadius * 3.4f
                ),
                radius = moonRadius * 3.4f,
                center = moonCenter
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        if (isLatestSleepGood) Color(0xFFFFB4A2) else Color(0xFFEF7B6A),
                        if (isLatestSleepGood) Color(0xFFE53935) else Color(0xFFB71C1C),
                        Color(0xFF7F1215)
                    ),
                    center = Offset(moonCenter.x - moonRadius * 0.25f, moonCenter.y - moonRadius * 0.25f),
                    radius = moonRadius * 1.3f
                ),
                radius = moonRadius,
                center = moonCenter
            )
            if (isLatestSleepGood) {
                // Crisp subtle lunar rim highlight
                drawCircle(
                    color = Color(0xFFFFDAD6).copy(alpha = 0.45f),
                    radius = moonRadius,
                    center = moonCenter,
                    style = Stroke(width = 1.2f)
                )
            }

            // Drifting battlefield smoke wisps (thinner when sleep is good)
            val smokeAlpha = if (isLatestSleepGood) 0.08f else 0.17f
            val smoke1X = ((w * 0.22f + slowPhase * w * 1.2f) % (w * 1.4f)) - w * 0.2f
            drawWarSmokeBand(
                center = Offset(smoke1X, h * 0.28f),
                scale = if (compact) 0.65f else 1.0f,
                color = Color(0xFF5D2A2E).copy(alpha = smokeAlpha)
            )
            if (!compact) {
                val smoke2X = ((w * 0.72f + slowPhase * w * 0.9f) % (w * 1.4f)) - w * 0.2f
                drawWarSmokeBand(
                    center = Offset(smoke2X, h * 0.40f),
                    scale = 0.85f,
                    color = Color(0xFF4A1D21).copy(alpha = smokeAlpha * 0.9f)
                )
            }
        } else {
            // Dawn Vermilion Sun on Warrior Light
            val sunCenter = Offset(w * 0.20f, h * 0.21f)
            val sunRadius = (if (compact) 15f else 23f) * (w / 320f).coerceIn(0.78f, 1.2f)
            val sunGlowAlpha = if (isLatestSleepGood) 0.50f else 0.34f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFF8A65).copy(alpha = sunGlowAlpha * pulse),
                        Color(0xFFFFCC80).copy(alpha = 0.22f * pulse),
                        Color.Transparent
                    ),
                    center = sunCenter,
                    radius = sunRadius * 3.5f
                ),
                radius = sunRadius * 3.5f,
                center = sunCenter
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        if (isLatestSleepGood) Color(0xFFFFE0B2) else Color(0xFFFFCCBC),
                        Color(0xFFE64A19),
                        Color(0xFFB71C1C)
                    ),
                    center = Offset(sunCenter.x - sunRadius * 0.2f, sunCenter.y - sunRadius * 0.2f),
                    radius = sunRadius * 1.3f
                ),
                radius = sunRadius,
                center = sunCenter
            )

            // Subtle warm battlefield clouds drifting
            val cloudAlpha = if (isLatestSleepGood) 0.24f else 0.44f
            val cloud1X = ((w * 0.36f + slowPhase * w * 1.15f) % (w * 1.35f)) - w * 0.18f
            drawWarSmokeBand(
                center = Offset(cloud1X, h * 0.20f),
                scale = if (compact) 0.62f else 0.92f,
                color = Color(0xFFFFF5F0).copy(alpha = cloudAlpha)
            )
            if (!compact) {
                val cloud2X = ((w * 0.80f + slowPhase * w * 0.85f) % (w * 1.35f)) - w * 0.18f
                drawWarSmokeBand(
                    center = Offset(cloud2X, h * 0.31f),
                    scale = 0.78f,
                    color = Color(0xFFFBE3DA).copy(alpha = cloudAlpha * 0.85f)
                )
            }
        }

        // ============================================================
        // LAYER 2: JAGGED ROCKY MOUNTAINS & WAVING DISTANT WAR BANNERS
        // ============================================================
        // Far jagged mountain range
        terrainPath.reset()
        terrainPath.moveTo(0f, h * 0.66f)
        terrainPath.lineTo(w * 0.12f, h * 0.50f)
        terrainPath.lineTo(w * 0.25f, h * 0.59f)
        terrainPath.lineTo(w * 0.40f, h * 0.46f)
        terrainPath.lineTo(w * 0.56f, h * 0.58f)
        terrainPath.lineTo(w * 0.72f, h * 0.48f)
        terrainPath.lineTo(w * 0.86f, h * 0.56f)
        terrainPath.lineTo(w, h * 0.51f)
        terrainPath.lineTo(w, h)
        terrainPath.lineTo(0f, h)
        terrainPath.close()
        drawPath(terrainPath, color = farMountainColor)

        // Mid craggy ridge
        terrainPath.reset()
        terrainPath.moveTo(0f, h * 0.74f)
        terrainPath.lineTo(w * 0.16f, h * 0.62f)
        terrainPath.lineTo(w * 0.30f, h * 0.69f)
        terrainPath.lineTo(w * 0.48f, h * 0.64f)
        terrainPath.lineTo(w * 0.68f, h * 0.69f)
        terrainPath.lineTo(w * 0.84f, h * 0.60f)
        terrainPath.lineTo(w, h * 0.68f)
        terrainPath.lineTo(w, h)
        terrainPath.lineTo(0f, h)
        terrainPath.close()
        drawPath(terrainPath, color = midMountainColor)

        // Distant waving crimson pennants planted on ridge slopes
        drawDistantWarFlag(
            base = Offset(w * 0.16f, h * 0.63f),
            poleHeight = h * (if (compact) 0.15f else 0.17f),
            flagLength = w * (if (compact) 0.085f else 0.068f),
            waveRad = swayRad,
            poleColor = armorDark,
            flagColor = crimsonBanner,
            trimColor = bronzeGold,
            path = bannerPath
        )
        if (!compact) {
            drawDistantWarFlag(
                base = Offset(w * 0.84f, h * 0.61f),
                poleHeight = h * 0.15f,
                flagLength = w * 0.062f,
                waveRad = swayRad + 1.4f,
                poleColor = armorDark,
                flagColor = crimsonBanner,
                trimColor = bronzeGold,
                path = bannerPath
            )
        }

        // ============================================================
        // LAYER 3: FOREGROUND ROCKY OUTCROP, EMBER CRACKS & STEP TORCHES
        // ============================================================
        val groundCenterY = h * 0.76f
        terrainPath.reset()
        terrainPath.moveTo(0f, h * 0.84f)
        terrainPath.lineTo(w * 0.15f, h * 0.77f)
        terrainPath.lineTo(w * 0.32f, h * 0.73f)
        terrainPath.lineTo(w * 0.45f, h * 0.72f)
        terrainPath.lineTo(w * 0.56f, h * 0.72f)
        terrainPath.lineTo(w * 0.70f, h * 0.74f)
        terrainPath.lineTo(w * 0.86f, h * 0.79f)
        terrainPath.lineTo(w, h * 0.85f)
        terrainPath.lineTo(w, h)
        terrainPath.lineTo(0f, h)
        terrainPath.close()
        drawPath(
            path = terrainPath,
            brush = Brush.verticalGradient(
                colors = listOf(cliffTopColor, cliffBottomColor),
                startY = h * 0.71f,
                endY = h
            )
        )

        // Angular rock ridge facet highlight
        terrainPath.reset()
        terrainPath.moveTo(w * 0.32f, h * 0.73f)
        terrainPath.lineTo(w * 0.45f, h * 0.72f)
        terrainPath.lineTo(w * 0.56f, h * 0.72f)
        terrainPath.lineTo(w * 0.64f, h * 0.77f)
        terrainPath.lineTo(w * 0.42f, h * 0.78f)
        terrainPath.close()
        drawPath(terrainPath, color = cliffHighlightColor.copy(alpha = 0.45f))

        // Subtle glowing ember cracks near base of the rocky cliff
        val crackAlpha = (if (isDark) 0.55f else 0.35f) * pulse
        val cracks = listOf(
            listOf(Offset(w * 0.24f, h * 0.88f), Offset(w * 0.30f, h * 0.85f), Offset(w * 0.35f, h * 0.89f)),
            listOf(Offset(w * 0.64f, h * 0.87f), Offset(w * 0.71f, h * 0.84f), Offset(w * 0.77f, h * 0.88f)),
            listOf(Offset(w * 0.44f, h * 0.92f), Offset(w * 0.50f, h * 0.89f), Offset(w * 0.55f, h * 0.93f))
        )
        for (pts in cracks) {
            terrainPath.reset()
            terrainPath.moveTo(pts[0].x, pts[0].y)
            terrainPath.lineTo(pts[1].x, pts[1].y)
            terrainPath.lineTo(pts[2].x, pts[2].y)
            drawPath(
                path = terrainPath,
                color = emberCrackColor.copy(alpha = crackAlpha * 0.45f),
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = terrainPath,
                color = flameCore.copy(alpha = crackAlpha),
                style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        // 4 Step-Milestone Torches flanking left & right of the cliff (25% / 50% / 75% / 100%)
        val torchPositions = listOf(
            Offset(w * (if (compact) 0.16f else 0.20f), h * 0.79f),
            Offset(w * (if (compact) 0.84f else 0.80f), h * 0.79f),
            Offset(w * (if (compact) 0.08f else 0.11f), h * 0.85f),
            Offset(w * (if (compact) 0.92f else 0.89f), h * 0.85f)
        )
        val torchScale = if (compact) 0.72f else 1.0f
        torchPositions.forEachIndexed { idx, pos ->
            drawBattlefieldTorch(
                base = pos,
                isLit = idx < litTorchesCount,
                scaleFactor = torchScale,
                flicker = 0.78f + 0.22f * sin(swayRad * 2.3f + idx * 1.3f),
                isDark = isDark,
                ironColor = armorDark,
                flameOuter = crimsonBright,
                flameMid = flameOrange,
                flameCore = flameCore
            )
        }

        // ============================================================
        // LAYER 4: CENTERPIECE WARRIOR (6 EVOLUTION STAGES)
        // ============================================================
        val footY = groundCenterY + h * 0.01f
        val warriorScale = if (compact) {
            (minOf(w / 168.dp.toPx(), h / 178.dp.toPx())).coerceIn(0.68f, 0.96f)
        } else {
            (minOf(w / 305.dp.toPx(), h / 212.dp.toPx())).coerceIn(0.92f, 1.14f)
        }

        // Battle Aura behind warrior (Stage 4 Warlord / Stage 5 War God / or Workout Done boost)
        val hasStageAura = stage.stageIndex >= 4
        if (hasStageAura || isWorkoutDoneToday) {
            val auraCenter = Offset(cx, footY - 48.dp.toPx() * warriorScale)
            val auraRadius = (if (stage.stageIndex >= 5) 72.dp.toPx() else 56.dp.toPx()) * warriorScale
            val baseStrength = when {
                stage.stageIndex >= 5 -> 0.44f
                stage.stageIndex == 4 -> 0.30f
                else -> 0.24f
            }
            val boostedStrength = (baseStrength * if (isWorkoutDoneToday) 1.30f else 1.0f).coerceAtMost(0.62f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        brightGold.copy(alpha = boostedStrength * pulse),
                        crimsonBright.copy(alpha = (boostedStrength * 0.65f) * pulse),
                        Color.Transparent
                    ),
                    center = auraCenter,
                    radius = auraRadius
                ),
                radius = auraRadius,
                center = auraCenter
            )
            // Majestic war ring for Warlord (Stage 4) & War God (Stage 5)
            if (stage.stageIndex >= 4) {
                drawCircle(
                    color = (if (stage.stageIndex >= 5) brightGold else crimsonBright)
                        .copy(alpha = (if (isWorkoutDoneToday) 0.55f else 0.36f) * pulse),
                    radius = auraRadius * 0.62f,
                    center = auraCenter,
                    style = Stroke(width = (if (stage.stageIndex >= 5) 2.2f else 1.5f).dp.toPx())
                )
            }
        }

        // Subtle shadow underfoot on the stone outcrop
        drawOval(
            color = Color.Black.copy(alpha = if (isDark) 0.48f else 0.24f),
            topLeft = Offset(cx - 24.dp.toPx() * warriorScale, footY - 3.dp.toPx() * warriorScale),
            size = Size(48.dp.toPx() * warriorScale, 9.dp.toPx() * warriorScale)
        )

        scale(scale = warriorScale, pivot = Offset(cx, footY)) {
            drawEvolvingWarrior(
                stageIndex = stage.stageIndex,
                cx = cx,
                footY = footY,
                swayRad = swayRad,
                pulse = pulse,
                flicker = fastFlicker,
                isWorkoutDone = isWorkoutDoneToday,
                armorDark = armorDark,
                armorSteel = armorSteel,
                armorHighlight = armorHighlight,
                crimsonPrimary = crimsonBright,
                crimsonDeep = crimsonBanner,
                bronzeGold = bronzeGold,
                brightGold = brightGold,
                bladeSteel = bladeSteel,
                flameOrange = flameOrange,
                flameCore = flameCore,
                path = warriorPath
            )
        }

        // ============================================================
        // LAYER 5: FLOATING EMBERS (8–12 embers rising & fading smoothly)
        // ============================================================
        val emberCount = if (compact) 9 else 12
        val emberColors = arrayOf(flameOrange, crimsonBright, brightGold)
        for (i in 0 until emberCount) {
            val p = (slowPhase * (1.0f + (i % 3) * 0.22f) + i * 0.137f) % 1f
            val baseX = w * (0.08f + ((i * 0.173f) % 0.84f))
            val driftX = sin(p * 2f * PI.toFloat() + i * 1.1f) * (if (compact) 9f else 16f)
            val ex = baseX + driftX
            val ey = h * (0.94f - p * 0.86f)
            val fadeAlpha = (sin(p * PI.toFloat()).coerceIn(0f, 1f)) *
                (if (isDark) 0.92f else 0.72f) *
                (if (isWorkoutDoneToday) 1.1f else 0.92f)
            val clampedAlpha = fadeAlpha.coerceIn(0f, 0.96f)
            val emberColor = emberColors[i % emberColors.size]
            val coreR = (if (compact) 1.5f else 2.2f) + (i % 2) * 0.7f

            // Soft ember halo
            drawCircle(
                color = emberColor.copy(alpha = clampedAlpha * 0.36f),
                radius = coreR * 2.8f,
                center = Offset(ex, ey)
            )
            // Bright ember spark core
            drawCircle(
                color = if (i % 3 == 2) flameCore.copy(alpha = clampedAlpha) else emberColor.copy(alpha = clampedAlpha),
                radius = coreR,
                center = Offset(ex, ey)
            )
        }
    }
}

/**
 * Vector Shield & Flaming Sword brand emblem for the Home Top Bar when Warrior theme is active.
 */
@Composable
fun OverviewWarriorAccent(
    modifier: Modifier = Modifier
) {
    val isDark = LocalGardenColors.current.isDark
    val shieldFill = if (isDark) Color(0xFF4A1416) else Color(0xFFB71C1C)
    val shieldBorder = if (isDark) Color(0xFFE5A94C) else Color(0xFFA66E24)
    val bladeColor = if (isDark) Color(0xFFFFDAD6) else Color(0xFFFFF5F3)
    val flameAccent = if (isDark) Color(0xFFFF7043) else Color(0xFFFFB74D)
    val path = remember { Path() }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        // Shield body
        path.reset()
        path.moveTo(cx, h * 0.12f)
        path.lineTo(w * 0.84f, h * 0.24f)
        path.lineTo(w * 0.78f, h * 0.62f)
        path.quadraticTo(w * 0.68f, h * 0.84f, cx, h * 0.94f)
        path.quadraticTo(w * 0.32f, h * 0.84f, w * 0.22f, h * 0.62f)
        path.lineTo(w * 0.16f, h * 0.24f)
        path.close()

        drawPath(path, color = shieldFill)
        drawPath(
            path = path,
            color = shieldBorder,
            style = Stroke(width = w * 0.075f, join = StrokeJoin.Round)
        )

        // Subtle flame aura behind sword tip
        drawCircle(
            color = flameAccent.copy(alpha = 0.45f),
            radius = w * 0.16f,
            center = Offset(cx, h * 0.36f)
        )

        // Vertical flaming sword centered on shield
        drawLine(
            color = bladeColor,
            start = Offset(cx, h * 0.24f),
            end = Offset(cx, h * 0.78f),
            strokeWidth = w * 0.09f,
            cap = StrokeCap.Round
        )
        // Crossguard
        drawLine(
            color = shieldBorder,
            start = Offset(cx - w * 0.17f, h * 0.63f),
            end = Offset(cx + w * 0.17f, h * 0.63f),
            strokeWidth = w * 0.08f,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Ultra-subtle crossed sword & war-cloud watermark (alpha = 0.07f) for the Top Quote Card in Warrior mode.
 */
@Composable
fun QuoteWarriorWatermark(
    color: Color,
    modifier: Modifier = Modifier
) {
    val path = remember { Path() }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val watermarkColor = color.copy(alpha = 0.07f)

        // Diagonal greatsword silhouette
        rotate(degrees = -34f, pivot = Offset(w * 0.56f, h * 0.56f)) {
            // Blade
            path.reset()
            path.moveTo(w * 0.56f, h * 0.08f)
            path.lineTo(w * 0.62f, h * 0.20f)
            path.lineTo(w * 0.60f, h * 0.72f)
            path.lineTo(w * 0.52f, h * 0.72f)
            path.lineTo(w * 0.50f, h * 0.20f)
            path.close()
            drawPath(path, color = watermarkColor)

            // Crossguard
            drawRoundRect(
                color = watermarkColor,
                topLeft = Offset(w * 0.36f, h * 0.70f),
                size = Size(w * 0.40f, h * 0.065f),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
            // Hilt & Pommel
            drawLine(
                color = watermarkColor,
                start = Offset(w * 0.56f, h * 0.76f),
                end = Offset(w * 0.56f, h * 0.92f),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = watermarkColor,
                radius = 4.dp.toPx(),
                center = Offset(w * 0.56f, h * 0.94f)
            )
        }

        // Subtle sweeping war-cloud arc across bottom right
        path.reset()
        path.moveTo(w * 0.14f, h * 0.86f)
        path.quadraticTo(w * 0.46f, h * 0.68f, w * 0.94f, h * 0.78f)
        drawPath(
            path = path,
            color = watermarkColor,
            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

/**
 * Crisp monochrome vector Shield + Sword icon for Top Bar quick theme switch and Bottom Navigation tab.
 */
@Composable
fun WarriorShieldSwordIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    val path = remember { Path() }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        // Shield outline
        path.reset()
        path.moveTo(cx, h * 0.12f)
        path.lineTo(w * 0.84f, h * 0.24f)
        path.lineTo(w * 0.78f, h * 0.60f)
        path.quadraticTo(w * 0.68f, h * 0.82f, cx, h * 0.92f)
        path.quadraticTo(w * 0.32f, h * 0.82f, w * 0.22f, h * 0.60f)
        path.lineTo(w * 0.16f, h * 0.24f)
        path.close()
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = w * 0.10f, join = StrokeJoin.Round, cap = StrokeCap.Round)
        )

        // Sword blade inside shield
        drawLine(
            color = tint,
            start = Offset(cx, h * 0.26f),
            end = Offset(cx, h * 0.76f),
            strokeWidth = w * 0.095f,
            cap = StrokeCap.Round
        )
        // Crossguard
        drawLine(
            color = tint,
            start = Offset(cx - w * 0.17f, h * 0.60f),
            end = Offset(cx + w * 0.17f, h * 0.60f),
            strokeWidth = w * 0.09f,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Crisp monochrome vector Leaf icon for switching back to Nature Garden theme in Top Bar.
 */
@Composable
fun NatureLeafIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    val path = remember { Path() }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        path.reset()
        path.moveTo(w * 0.20f, h * 0.82f)
        path.cubicTo(w * 0.16f, h * 0.36f, w * 0.44f, h * 0.14f, w * 0.84f, h * 0.16f)
        path.cubicTo(w * 0.82f, h * 0.56f, w * 0.60f, h * 0.82f, w * 0.20f, h * 0.82f)
        path.close()
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = w * 0.10f, join = StrokeJoin.Round, cap = StrokeCap.Round)
        )

        // Central vein + stem
        drawLine(
            color = tint,
            start = Offset(w * 0.14f, h * 0.88f),
            end = Offset(w * 0.66f, h * 0.36f),
            strokeWidth = w * 0.09f,
            cap = StrokeCap.Round
        )
    }
}

// ==================== INTERNAL BATTLEFIELD DRAWING HELPERS ====================

private fun DrawScope.drawWarSmokeBand(center: Offset, scale: Float, color: Color) {
    val r = 16.dp.toPx() * scale
    drawOval(
        color = color,
        topLeft = Offset(center.x - r * 2.2f, center.y - r * 0.55f),
        size = Size(r * 4.4f, r * 1.1f)
    )
    drawOval(
        color = color.copy(alpha = color.alpha * 0.75f),
        topLeft = Offset(center.x - r * 1.1f, center.y - r * 0.85f),
        size = Size(r * 3.0f, r * 1.0f)
    )
}

private fun DrawScope.drawDistantWarFlag(
    base: Offset,
    poleHeight: Float,
    flagLength: Float,
    waveRad: Float,
    poleColor: Color,
    flagColor: Color,
    trimColor: Color,
    path: Path
) {
    val top = Offset(base.x, base.y - poleHeight)
    drawLine(
        color = poleColor,
        start = base,
        end = top,
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round
    )
    // Spearhead tip
    drawCircle(color = trimColor, radius = 1.8.dp.toPx(), center = top)

    // Pennant waving smoothly with sine
    val wave1 = sin(waveRad) * 3.5.dp.toPx()
    val wave2 = sin(waveRad + 1.2f) * 4.5.dp.toPx()
    val flagH = poleHeight * 0.34f
    path.reset()
    path.moveTo(top.x, top.y + 1.dp.toPx())
    path.quadraticTo(
        top.x + flagLength * 0.55f,
        top.y + wave1,
        top.x + flagLength,
        top.y + flagH * 0.45f + wave2
    )
    path.quadraticTo(
        top.x + flagLength * 0.55f,
        top.y + flagH + wave1 * 0.8f,
        top.x,
        top.y + flagH
    )
    path.close()
    drawPath(path, color = flagColor)
}

private fun DrawScope.drawBattlefieldTorch(
    base: Offset,
    isLit: Boolean,
    scaleFactor: Float,
    flicker: Float,
    isDark: Boolean,
    ironColor: Color,
    flameOuter: Color,
    flameMid: Color,
    flameCore: Color
) {
    val poleH = 20.dp.toPx() * scaleFactor
    val top = Offset(base.x, base.y - poleH)

    // Iron brazier stand
    drawLine(
        color = ironColor,
        start = base,
        end = top,
        strokeWidth = 2.6.dp.toPx() * scaleFactor,
        cap = StrokeCap.Round
    )
    // Brazier bowl
    drawRoundRect(
        color = ironColor,
        topLeft = Offset(top.x - 5.dp.toPx() * scaleFactor, top.y - 2.dp.toPx() * scaleFactor),
        size = Size(10.dp.toPx() * scaleFactor, 4.5.dp.toPx() * scaleFactor),
        cornerRadius = CornerRadius(2.dp.toPx() * scaleFactor, 2.dp.toPx() * scaleFactor)
    )

    if (isLit) {
        val glowR = 19.dp.toPx() * scaleFactor * flicker
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    flameMid.copy(alpha = (if (isDark) 0.48f else 0.34f) * flicker),
                    flameOuter.copy(alpha = 0.14f * flicker),
                    Color.Transparent
                ),
                center = Offset(top.x, top.y - 5.dp.toPx() * scaleFactor),
                radius = glowR
            ),
            radius = glowR,
            center = Offset(top.x, top.y - 5.dp.toPx() * scaleFactor)
        )
        // Outer red-orange flame tear
        drawOval(
            color = flameOuter,
            topLeft = Offset(top.x - 4.2.dp.toPx() * scaleFactor, top.y - 12.dp.toPx() * scaleFactor * flicker),
            size = Size(8.4.dp.toPx() * scaleFactor, 11.dp.toPx() * scaleFactor * flicker)
        )
        // Mid orange flame
        drawOval(
            color = flameMid,
            topLeft = Offset(top.x - 3.0.dp.toPx() * scaleFactor, top.y - 9.5.dp.toPx() * scaleFactor * flicker),
            size = Size(6.0.dp.toPx() * scaleFactor, 8.5.dp.toPx() * scaleFactor * flicker)
        )
        // Bright golden core
        drawCircle(
            color = flameCore,
            radius = 2.1.dp.toPx() * scaleFactor,
            center = Offset(top.x, top.y - 4.2.dp.toPx() * scaleFactor)
        )
    }
}

private fun DrawScope.drawEvolvingWarrior(
    stageIndex: Int,
    cx: Float,
    footY: Float,
    swayRad: Float,
    pulse: Float,
    flicker: Float,
    isWorkoutDone: Boolean,
    armorDark: Color,
    armorSteel: Color,
    armorHighlight: Color,
    crimsonPrimary: Color,
    crimsonDeep: Color,
    bronzeGold: Color,
    brightGold: Color,
    bladeSteel: Color,
    flameOrange: Color,
    flameCore: Color,
    path: Path
) {
    val breatheY = sin(swayRad) * 1.1.dp.toPx()
    val capeWave = sin(swayRad) * 5.dp.toPx()
    val capeWave2 = sin(swayRad + 1.1f) * 6.dp.toPx()

    // Anchor body coordinates relative to (cx, footY)
    val hipY = footY - 26.dp.toPx() + breatheY * 0.4f
    val shoulderY = footY - 52.dp.toPx() + breatheY
    val headCenterY = footY - 63.dp.toPx() + breatheY

    // ==================== 1. BEHIND-THE-BACK ELEMENTS ====================

    // Stage 4 (Warlord) & Stage 5 (War God): Grand diagonal war banner planted behind back
    if (stageIndex >= 4) {
        val poleStart = Offset(cx - 24.dp.toPx(), footY + 1.dp.toPx())
        val poleEnd = Offset(cx + 22.dp.toPx(), footY - 102.dp.toPx())
        drawLine(
            color = armorDark,
            start = poleStart,
            end = poleEnd,
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Round
        )
        // Golden spear tip
        path.reset()
        path.moveTo(poleEnd.x + 2.dp.toPx(), poleEnd.y - 7.dp.toPx())
        path.lineTo(poleEnd.x + 4.dp.toPx(), poleEnd.y + 1.dp.toPx())
        path.lineTo(poleEnd.x - 3.dp.toPx(), poleEnd.y + 1.dp.toPx())
        path.close()
        drawPath(path, color = brightGold)

        // Large fluttering war banner
        val bTop = Offset(poleEnd.x - 1.dp.toPx(), poleEnd.y + 4.dp.toPx())
        path.reset()
        path.moveTo(bTop.x, bTop.y)
        path.cubicTo(
            bTop.x + 18.dp.toPx(), bTop.y - 2.dp.toPx() + capeWave * 0.6f,
            bTop.x + 32.dp.toPx(), bTop.y + 6.dp.toPx() + capeWave2,
            bTop.x + 44.dp.toPx(), bTop.y + 10.dp.toPx() + capeWave2
        )
        path.lineTo(bTop.x + 36.dp.toPx(), bTop.y + 18.dp.toPx() + capeWave2 * 0.8f)
        path.lineTo(bTop.x + 42.dp.toPx(), bTop.y + 27.dp.toPx() + capeWave)
        path.cubicTo(
            bTop.x + 26.dp.toPx(), bTop.y + 25.dp.toPx() + capeWave * 0.6f,
            bTop.x + 12.dp.toPx(), bTop.y + 24.dp.toPx(),
            bTop.x - 6.dp.toPx(), bTop.y + 26.dp.toPx()
        )
        path.close()
        drawPath(
            path = path,
            brush = Brush.horizontalGradient(
                colors = listOf(crimsonDeep, crimsonPrimary),
                startX = bTop.x - 6.dp.toPx(),
                endX = bTop.x + 44.dp.toPx()
            )
        )
        drawPath(
            path = path,
            color = bronzeGold.copy(alpha = 0.85f),
            style = Stroke(width = 1.4.dp.toPx(), join = StrokeJoin.Round)
        )
    }

    // Stage 2+ (Vanguard, Commander, Warlord, War God): Flowing animated crimson cape
    if (stageIndex >= 2) {
        val capeWidth = when {
            stageIndex >= 5 -> 42.dp.toPx()
            stageIndex >= 3 -> 36.dp.toPx()
            else -> 28.dp.toPx()
        }
        val capeBottomY = if (stageIndex >= 3) footY - 2.dp.toPx() else footY - 9.dp.toPx()
        path.reset()
        path.moveTo(cx - 11.dp.toPx(), shoulderY + 1.dp.toPx())
        path.lineTo(cx + 11.dp.toPx(), shoulderY + 1.dp.toPx())
        path.cubicTo(
            cx + 14.dp.toPx() + capeWave * 0.4f, hipY,
            cx + 8.dp.toPx() + capeWave * 0.7f, capeBottomY - 6.dp.toPx(),
            cx + 4.dp.toPx() + capeWave * 0.5f, capeBottomY
        )
        path.quadraticTo(
            cx - capeWidth * 0.55f + capeWave,
            capeBottomY + 2.dp.toPx(),
            cx - capeWidth + capeWave2,
            capeBottomY - 4.dp.toPx()
        )
        path.cubicTo(
            cx - capeWidth * 0.75f + capeWave * 0.6f, hipY + 2.dp.toPx(),
            cx - 18.dp.toPx(), shoulderY + 10.dp.toPx(),
            cx - 11.dp.toPx(), shoulderY + 1.dp.toPx()
        )
        path.close()
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = if (stageIndex >= 5) listOf(crimsonPrimary, crimsonDeep) else listOf(crimsonDeep, Color(0xFF6B0F12)),
                startY = shoulderY,
                endY = capeBottomY
            )
        )
        if (stageIndex >= 3) {
            // Gold cape trim along bottom hem
            drawPath(
                path = path,
                color = bronzeGold.copy(alpha = 0.55f),
                style = Stroke(width = 1.2.dp.toPx(), join = StrokeJoin.Round)
            )
        }
    }

    // ==================== 2. STAGE 0 CAMPFIRE (REKINDLING WILL) ====================
    if (stageIndex == 0) {
        val fireX = cx - 26.dp.toPx()
        val fireY = footY - 1.dp.toPx()
        // Crossed firewood logs
        drawLine(
            color = Color(0xFF5D3A29),
            start = Offset(fireX - 9.dp.toPx(), fireY + 1.dp.toPx()),
            end = Offset(fireX + 9.dp.toPx(), fireY - 3.dp.toPx()),
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF4A2C1F),
            start = Offset(fireX - 8.dp.toPx(), fireY - 3.dp.toPx()),
            end = Offset(fireX + 8.dp.toPx(), fireY + 1.dp.toPx()),
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Round
        )
        // Warm campfire radial glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    flameOrange.copy(alpha = 0.45f * flicker),
                    crimsonPrimary.copy(alpha = 0.16f * flicker),
                    Color.Transparent
                ),
                center = Offset(fireX, fireY - 8.dp.toPx()),
                radius = 22.dp.toPx()
            ),
            radius = 22.dp.toPx(),
            center = Offset(fireX, fireY - 8.dp.toPx())
        )
        // Campfire flame tongues
        path.reset()
        path.moveTo(fireX - 6.dp.toPx(), fireY - 1.dp.toPx())
        path.quadraticTo(fireX - 7.dp.toPx(), fireY - 10.dp.toPx(), fireX, fireY - 17.dp.toPx() * flicker)
        path.quadraticTo(fireX + 7.dp.toPx(), fireY - 10.dp.toPx(), fireX + 6.dp.toPx(), fireY - 1.dp.toPx())
        path.close()
        drawPath(path, color = flameOrange)

        path.reset()
        path.moveTo(fireX - 3.2.dp.toPx(), fireY - 1.dp.toPx())
        path.quadraticTo(fireX, fireY - 11.dp.toPx() * flicker, fireX + 3.2.dp.toPx(), fireY - 1.dp.toPx())
        path.close()
        drawPath(path, color = flameCore)
    }

    // ==================== 3. LEGS & GREAVES ====================
    val legColor = when {
        stageIndex >= 5 -> crimsonDeep
        stageIndex >= 3 -> armorSteel
        else -> armorDark
    }
    val bootColor = if (stageIndex >= 4) bronzeGold else armorDark
    // Left leg
    drawLine(
        color = legColor,
        start = Offset(cx - 5.5.dp.toPx(), hipY),
        end = Offset(cx - 9.5.dp.toPx(), footY - 2.dp.toPx()),
        strokeWidth = 6.8.dp.toPx(),
        cap = StrokeCap.Round
    )
    // Right leg
    drawLine(
        color = legColor,
        start = Offset(cx + 5.5.dp.toPx(), hipY),
        end = Offset(cx + 9.5.dp.toPx(), footY - 2.dp.toPx()),
        strokeWidth = 6.8.dp.toPx(),
        cap = StrokeCap.Round
    )
    // Knee / Greave metallic plates (Stage 3+)
    if (stageIndex >= 3) {
        drawCircle(color = bootColor, radius = 3.2.dp.toPx(), center = Offset(cx - 7.5.dp.toPx(), footY - 13.dp.toPx()))
        drawCircle(color = bootColor, radius = 3.2.dp.toPx(), center = Offset(cx + 7.5.dp.toPx(), footY - 13.dp.toPx()))
    }

    // ==================== 4. TORSO / ARMOR CUIRASS ====================
    val chestHalfW = when {
        stageIndex >= 4 -> 13.5.dp.toPx()
        stageIndex >= 2 -> 12.dp.toPx()
        else -> 10.5.dp.toPx()
    }
    val waistHalfW = 8.5.dp.toPx()
    val torsoFill = when {
        stageIndex >= 5 -> crimsonDeep
        stageIndex >= 2 -> armorSteel
        else -> armorDark
    }
    path.reset()
    path.moveTo(cx - chestHalfW, shoulderY)
    path.lineTo(cx + chestHalfW, shoulderY)
    path.lineTo(cx + waistHalfW, hipY + 3.dp.toPx())
    path.lineTo(cx - waistHalfW, hipY + 3.dp.toPx())
    path.close()
    drawPath(path, color = torsoFill)

    // Armor chest details & trim by stage
    when {
        stageIndex >= 5 -> {
            // War God: Crimson-blood & ornate royal gold breastplate
            drawPath(path, color = brightGold, style = Stroke(width = 1.8.dp.toPx(), join = StrokeJoin.Round))
            // Golden V-plate & glowing core crest
            path.reset()
            path.moveTo(cx - 8.dp.toPx(), shoulderY + 4.dp.toPx())
            path.lineTo(cx, shoulderY + 14.dp.toPx())
            path.lineTo(cx + 8.dp.toPx(), shoulderY + 4.dp.toPx())
            drawPath(path, color = brightGold, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
            drawCircle(color = flameCore, radius = 2.8.dp.toPx(), center = Offset(cx, shoulderY + 9.dp.toPx()))
        }
        stageIndex >= 3 -> {
            // Commander / Warlord: Steel plate with gold trim & crimson surcoat sash
            drawPath(path, color = bronzeGold, style = Stroke(width = 1.4.dp.toPx(), join = StrokeJoin.Round))
            drawLine(
                color = crimsonPrimary,
                start = Offset(cx, shoulderY + 3.dp.toPx()),
                end = Offset(cx, hipY + 8.dp.toPx()),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = bronzeGold,
                start = Offset(cx - 8.dp.toPx(), shoulderY + 8.dp.toPx()),
                end = Offset(cx + 8.dp.toPx(), shoulderY + 8.dp.toPx()),
                strokeWidth = 1.5.dp.toPx()
            )
        }
        stageIndex == 2 -> {
            // Vanguard: Steel breastplate with crimson chest chevron
            drawPath(path, color = armorHighlight, style = Stroke(width = 1.2.dp.toPx(), join = StrokeJoin.Round))
            path.reset()
            path.moveTo(cx - 6.dp.toPx(), shoulderY + 6.dp.toPx())
            path.lineTo(cx, shoulderY + 12.dp.toPx())
            path.lineTo(cx + 6.dp.toPx(), shoulderY + 6.dp.toPx())
            drawPath(path, color = crimsonPrimary, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
        }
        else -> {
            // Recruit & Foot Soldier: Crossed leather strap / sash
            drawLine(
                color = if (stageIndex == 0) crimsonDeep else bronzeGold,
                start = Offset(cx - 8.dp.toPx(), shoulderY + 2.dp.toPx()),
                end = Offset(cx + 7.dp.toPx(), hipY),
                strokeWidth = 2.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }

    // Belt / Waist armor skirt
    drawRoundRect(
        color = if (stageIndex >= 3) bronzeGold else armorHighlight,
        topLeft = Offset(cx - waistHalfW - 1.dp.toPx(), hipY - 2.dp.toPx()),
        size = Size((waistHalfW + 1.dp.toPx()) * 2f, 4.2.dp.toPx()),
        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
    )
    if (stageIndex >= 2) {
        // Armored battle tasset / crimson waist cloth hanging between legs
        path.reset()
        path.moveTo(cx - 4.5.dp.toPx(), hipY + 2.dp.toPx())
        path.lineTo(cx + 4.5.dp.toPx(), hipY + 2.dp.toPx())
        path.lineTo(cx + 3.dp.toPx(), footY - 9.dp.toPx())
        path.lineTo(cx, footY - 6.dp.toPx())
        path.lineTo(cx - 3.dp.toPx(), footY - 9.dp.toPx())
        path.close()
        drawPath(path, color = crimsonPrimary)
    }

    // ==================== 5. SHOULDERS / PAULDRONS ====================
    if (stageIndex >= 3) {
        val pauldronR = if (stageIndex >= 4) 7.5.dp.toPx() else 6.2.dp.toPx()
        val pFill = if (stageIndex >= 5) crimsonDeep else armorSteel
        val pTrim = if (stageIndex >= 5) brightGold else bronzeGold
        // Left pauldron
        drawOval(
            color = pFill,
            topLeft = Offset(cx - chestHalfW - pauldronR * 0.7f, shoulderY - 3.dp.toPx()),
            size = Size(pauldronR * 1.9f, pauldronR * 1.4f)
        )
        drawOval(
            color = pTrim,
            topLeft = Offset(cx - chestHalfW - pauldronR * 0.7f, shoulderY - 3.dp.toPx()),
            size = Size(pauldronR * 1.9f, pauldronR * 1.4f),
            style = Stroke(width = 1.6.dp.toPx())
        )
        // Right pauldron
        drawOval(
            color = pFill,
            topLeft = Offset(cx + chestHalfW - pauldronR * 1.2f, shoulderY - 3.dp.toPx()),
            size = Size(pauldronR * 1.9f, pauldronR * 1.4f)
        )
        drawOval(
            color = pTrim,
            topLeft = Offset(cx + chestHalfW - pauldronR * 1.2f, shoulderY - 3.dp.toPx()),
            size = Size(pauldronR * 1.9f, pauldronR * 1.4f),
            style = Stroke(width = 1.6.dp.toPx())
        )
    }

    // ==================== 6. LEFT ARM & SHIELD (STAGE 1+) ====================
    val leftHand = Offset(cx - 17.dp.toPx(), hipY - 3.dp.toPx())
    drawLine(
        color = torsoFill,
        start = Offset(cx - chestHalfW + 1.dp.toPx(), shoulderY + 3.dp.toPx()),
        end = leftHand,
        strokeWidth = 5.4.dp.toPx(),
        cap = StrokeCap.Round
    )
    if (stageIndex == 1 || stageIndex == 4) {
        // Foot Soldier (Stage 1): Round bronze-rimmed shield; Warlord (Stage 4): Kite battle shield
        if (stageIndex == 1) {
            drawCircle(color = armorDark, radius = 11.dp.toPx(), center = leftHand)
            drawCircle(
                color = bronzeGold,
                radius = 11.dp.toPx(),
                center = leftHand,
                style = Stroke(width = 2.2.dp.toPx())
            )
            drawCircle(color = bronzeGold, radius = 3.dp.toPx(), center = leftHand)
        } else {
            path.reset()
            path.moveTo(leftHand.x, leftHand.y - 12.dp.toPx())
            path.lineTo(leftHand.x + 9.dp.toPx(), leftHand.y - 8.dp.toPx())
            path.lineTo(leftHand.x + 7.dp.toPx(), leftHand.y + 6.dp.toPx())
            path.lineTo(leftHand.x, leftHand.y + 14.dp.toPx())
            path.lineTo(leftHand.x - 7.dp.toPx(), leftHand.y + 6.dp.toPx())
            path.lineTo(leftHand.x - 9.dp.toPx(), leftHand.y - 8.dp.toPx())
            path.close()
            drawPath(path, color = crimsonDeep)
            drawPath(path, color = bronzeGold, style = Stroke(width = 1.8.dp.toPx(), join = StrokeJoin.Round))
        }
    }

    // ==================== 7. RIGHT ARM & WEAPON (EVOLVING SWORD) ====================
    val rightHand = Offset(cx + 16.dp.toPx(), shoulderY + 14.dp.toPx())
    drawLine(
        color = torsoFill,
        start = Offset(cx + chestHalfW - 1.dp.toPx(), shoulderY + 3.dp.toPx()),
        end = rightHand,
        strokeWidth = 5.4.dp.toPx(),
        cap = StrokeCap.Round
    )

    val swordLen = when (stageIndex) {
        0 -> 26.dp.toPx() // Short sword
        1 -> 38.dp.toPx() // Steel longsword
        2 -> 42.dp.toPx() // Vanguard blade
        3 -> 52.dp.toPx() // Crimson greatsword
        4 -> 54.dp.toPx() // Warlord greatsword
        else -> 60.dp.toPx() // War God radiant blade
    }
    val swordHalfW = when {
        stageIndex >= 5 -> 3.6.dp.toPx()
        stageIndex >= 3 -> 3.2.dp.toPx()
        else -> 2.1.dp.toPx()
    }
    val swordAngle = when (stageIndex) {
        0 -> 28f
        1 -> 20f
        2 -> 14f
        3 -> 16f
        4 -> 18f
        else -> 12f
    }

    rotate(degrees = swordAngle, pivot = rightHand) {
        // Workout boost OR Stage 3+ crimson/radiant blade glow
        val hasBladeGlow = isWorkoutDone || stageIndex >= 3
        if (hasBladeGlow) {
            val glowColor = when {
                stageIndex >= 5 -> flameCore
                isWorkoutDone -> flameOrange
                else -> crimsonPrimary
            }
            val glowAlpha = when {
                stageIndex >= 5 && isWorkoutDone -> 0.65f * pulse
                stageIndex >= 5 -> 0.48f * pulse
                isWorkoutDone -> 0.52f * pulse
                else -> 0.32f * pulse
            }
            drawLine(
                color = glowColor.copy(alpha = glowAlpha),
                start = Offset(rightHand.x, rightHand.y - 4.dp.toPx()),
                end = Offset(rightHand.x, rightHand.y - swordLen - 2.dp.toPx()),
                strokeWidth = swordHalfW * 4.2f,
                cap = StrokeCap.Round
            )
        }

        // Sword blade polygon
        path.reset()
        path.moveTo(rightHand.x, rightHand.y - swordLen - 4.dp.toPx())
        path.lineTo(rightHand.x + swordHalfW, rightHand.y - swordLen + 5.dp.toPx())
        path.lineTo(rightHand.x + swordHalfW * 0.85f, rightHand.y - 3.dp.toPx())
        path.lineTo(rightHand.x - swordHalfW * 0.85f, rightHand.y - 3.dp.toPx())
        path.lineTo(rightHand.x - swordHalfW, rightHand.y - swordLen + 5.dp.toPx())
        path.close()
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = when {
                    stageIndex >= 5 -> listOf(flameCore, Color(0xFFFFB74D), crimsonPrimary)
                    stageIndex >= 3 -> listOf(Color(0xFFFFDAD6), bladeSteel, crimsonPrimary.copy(alpha = 0.75f))
                    isWorkoutDone -> listOf(flameCore, bladeSteel)
                    else -> listOf(Color.White, bladeSteel)
                },
                startY = rightHand.y - swordLen - 4.dp.toPx(),
                endY = rightHand.y - 3.dp.toPx()
            )
        )

        // Bright energy core line running down the blade when Workout is done or Stage 5
        if (isWorkoutDone || stageIndex >= 5) {
            drawLine(
                color = Color.White.copy(alpha = 0.88f * pulse),
                start = Offset(rightHand.x, rightHand.y - 6.dp.toPx()),
                end = Offset(rightHand.x, rightHand.y - swordLen + 2.dp.toPx()),
                strokeWidth = 1.4.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Stage 5 War God: Radiant light rays bursting from the sword tip
        if (stageIndex >= 5) {
            val tip = Offset(rightHand.x, rightHand.y - swordLen - 3.dp.toPx())
            val rayLen = (if (isWorkoutDone) 12.dp.toPx() else 9.dp.toPx()) * pulse
            for (r in 0 until 6) {
                val a = (r * 60.0) * PI / 180.0
                drawLine(
                    color = flameCore.copy(alpha = 0.80f * pulse),
                    start = tip,
                    end = Offset(
                        tip.x + (cos(a) * rayLen).toFloat(),
                        tip.y + (sin(a) * rayLen).toFloat()
                    ),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        // Crossguard
        val guardW = if (stageIndex >= 3) 14.dp.toPx() else 10.dp.toPx()
        drawLine(
            color = if (stageIndex >= 2) bronzeGold else armorHighlight,
            start = Offset(rightHand.x - guardW * 0.5f, rightHand.y - 3.dp.toPx()),
            end = Offset(rightHand.x + guardW * 0.5f, rightHand.y - 3.dp.toPx()),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
        // Hilt & pommel
        drawLine(
            color = armorDark,
            start = Offset(rightHand.x, rightHand.y - 2.dp.toPx()),
            end = Offset(rightHand.x, rightHand.y + 7.dp.toPx()),
            strokeWidth = 2.6.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(
            color = if (stageIndex >= 2) brightGold else bronzeGold,
            radius = 2.2.dp.toPx(),
            center = Offset(rightHand.x, rightHand.y + 8.dp.toPx())
        )
    }

    // ==================== 8. HEAD, HEADBAND / HELMET / CROWN ====================
    val headR = 8.2.dp.toPx()
    drawCircle(
        color = armorDark,
        radius = headR,
        center = Offset(cx, headCenterY)
    )

    when (stageIndex) {
        0 -> {
            // Recruit: Crimson headband + fluttering headband tails
            drawLine(
                color = crimsonPrimary,
                start = Offset(cx - headR, headCenterY - 2.5.dp.toPx()),
                end = Offset(cx + headR, headCenterY - 2.5.dp.toPx()),
                strokeWidth = 3.2.dp.toPx(),
                cap = StrokeCap.Round
            )
            // Fluttering ribbon tails to the left
            path.reset()
            path.moveTo(cx - headR + 1.dp.toPx(), headCenterY - 2.5.dp.toPx())
            path.quadraticTo(
                cx - headR - 8.dp.toPx(), headCenterY - 3.dp.toPx() + capeWave * 0.35f,
                cx - headR - 14.dp.toPx(), headCenterY + 2.dp.toPx() + capeWave * 0.5f
            )
            drawPath(
                path = path,
                color = crimsonPrimary,
                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        1 -> {
            // Foot Soldier: Domed steel helmet
            drawArc(
                color = armorSteel,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - headR - 1.5.dp.toPx(), headCenterY - headR - 1.5.dp.toPx()),
                size = Size((headR + 1.5.dp.toPx()) * 2f, (headR + 1.5.dp.toPx()) * 2f)
            )
            drawLine(
                color = bronzeGold,
                start = Offset(cx - headR - 1.5.dp.toPx(), headCenterY),
                end = Offset(cx + headR + 1.5.dp.toPx(), headCenterY),
                strokeWidth = 1.8.dp.toPx()
            )
        }
        2 -> {
            // Vanguard: Steel helm + crimson crest plume
            drawArc(
                color = armorSteel,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - headR - 1.5.dp.toPx(), headCenterY - headR - 1.5.dp.toPx()),
                size = Size((headR + 1.5.dp.toPx()) * 2f, (headR + 1.5.dp.toPx()) * 2f)
            )
            // Flowing crimson helmet plume
            path.reset()
            path.moveTo(cx, headCenterY - headR - 1.dp.toPx())
            path.quadraticTo(
                cx - 9.dp.toPx(), headCenterY - headR - 10.dp.toPx() + capeWave * 0.3f,
                cx - 16.dp.toPx(), headCenterY - headR + 1.dp.toPx() + capeWave * 0.4f
            )
            drawPath(
                path = path,
                color = crimsonPrimary,
                style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
            )
            // Subtle visor slit
            drawLine(
                color = armorHighlight,
                start = Offset(cx - 4.dp.toPx(), headCenterY - 1.dp.toPx()),
                end = Offset(cx + 4.dp.toPx(), headCenterY - 1.dp.toPx()),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        3, 4 -> {
            // Commander (3) & Warlord (4): Ornate horned/crested bronze-trimmed war helm
            drawCircle(
                color = if (stageIndex == 4) armorSteel else armorDark,
                radius = headR + 1.2.dp.toPx(),
                center = Offset(cx, headCenterY)
            )
            drawCircle(
                color = bronzeGold,
                radius = headR + 1.2.dp.toPx(),
                center = Offset(cx, headCenterY),
                style = Stroke(width = 1.6.dp.toPx())
            )
            // Crescent gold brow horns
            path.reset()
            path.moveTo(cx - 6.dp.toPx(), headCenterY - 5.dp.toPx())
            path.quadraticTo(cx - 13.dp.toPx(), headCenterY - 13.dp.toPx(), cx - 10.dp.toPx(), headCenterY - 18.dp.toPx())
            drawPath(path, color = bronzeGold, style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))
            path.reset()
            path.moveTo(cx + 6.dp.toPx(), headCenterY - 5.dp.toPx())
            path.quadraticTo(cx + 13.dp.toPx(), headCenterY - 13.dp.toPx(), cx + 10.dp.toPx(), headCenterY - 18.dp.toPx())
            drawPath(path, color = bronzeGold, style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))

            // Crimson plume
            path.reset()
            path.moveTo(cx, headCenterY - headR - 1.dp.toPx())
            path.quadraticTo(
                cx - 10.dp.toPx(), headCenterY - headR - 12.dp.toPx() + capeWave * 0.3f,
                cx - 19.dp.toPx(), headCenterY - headR + 2.dp.toPx() + capeWave * 0.45f
            )
            drawPath(path, color = crimsonPrimary, style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round))

            // Fierce glowing visor eyes
            drawLine(
                color = flameCore.copy(alpha = 0.9f),
                start = Offset(cx - 4.5.dp.toPx(), headCenterY - 0.5.dp.toPx()),
                end = Offset(cx - 1.2.dp.toPx(), headCenterY - 0.5.dp.toPx()),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = flameCore.copy(alpha = 0.9f),
                start = Offset(cx + 1.2.dp.toPx(), headCenterY - 0.5.dp.toPx()),
                end = Offset(cx + 4.5.dp.toPx(), headCenterY - 0.5.dp.toPx()),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        else -> {
            // Stage 5 (War God): Crimson & royal gold crowned helm with radiant fiery crest
            drawCircle(
                color = crimsonDeep,
                radius = headR + 1.6.dp.toPx(),
                center = Offset(cx, headCenterY)
            )
            drawCircle(
                color = brightGold,
                radius = headR + 1.6.dp.toPx(),
                center = Offset(cx, headCenterY),
                style = Stroke(width = 2.dp.toPx())
            )
            // Royal winged golden crown
            path.reset()
            path.moveTo(cx - 8.dp.toPx(), headCenterY - 5.dp.toPx())
            path.lineTo(cx - 15.dp.toPx(), headCenterY - 17.dp.toPx())
            path.lineTo(cx - 5.dp.toPx(), headCenterY - 11.dp.toPx())
            path.lineTo(cx, headCenterY - 21.dp.toPx())
            path.lineTo(cx + 5.dp.toPx(), headCenterY - 11.dp.toPx())
            path.lineTo(cx + 15.dp.toPx(), headCenterY - 17.dp.toPx())
            path.lineTo(cx + 8.dp.toPx(), headCenterY - 5.dp.toPx())
            path.close()
            drawPath(path, color = brightGold)

            // Fierce golden-white War God eyes
            drawLine(
                color = Color.White,
                start = Offset(cx - 5.dp.toPx(), headCenterY - 0.5.dp.toPx()),
                end = Offset(cx - 1.2.dp.toPx(), headCenterY - 0.5.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(cx + 1.2.dp.toPx(), headCenterY - 0.5.dp.toPx()),
                end = Offset(cx + 5.dp.toPx(), headCenterY - 0.5.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}
