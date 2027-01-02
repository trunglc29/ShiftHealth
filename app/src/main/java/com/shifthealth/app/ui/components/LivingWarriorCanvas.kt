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
import com.shifthealth.app.domain.DisciplineMilestones
import com.shifthealth.app.ui.theme.LocalGardenColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun warriorStageForDays(completeDays: Long): PlantGrowthStage {
    val tier = DisciplineMilestones.infiniteTierNumber(completeDays)
    val stars = DisciplineMilestones.infiniteExtraStars(completeDays)
    return when {
        completeDays <= 2L -> PlantGrowthStage(0, R.string.warrior_stage_0_title, R.string.warrior_stage_0_desc)
        completeDays <= 6L -> PlantGrowthStage(1, R.string.warrior_stage_1_title, R.string.warrior_stage_1_desc)
        completeDays <= 13L -> PlantGrowthStage(2, R.string.warrior_stage_2_title, R.string.warrior_stage_2_desc)
        completeDays <= 29L -> PlantGrowthStage(3, R.string.warrior_stage_3_title, R.string.warrior_stage_3_desc)
        completeDays <= 59L -> PlantGrowthStage(4, R.string.warrior_stage_4_title, R.string.warrior_stage_4_desc)
        completeDays <= 89L -> PlantGrowthStage(5, R.string.warrior_stage_5_title, R.string.warrior_stage_5_desc)
        completeDays <= 179L -> PlantGrowthStage(6, R.string.warrior_stage_6_title, R.string.warrior_stage_6_desc)
        completeDays <= 364L -> PlantGrowthStage(7, R.string.warrior_stage_7_title, R.string.warrior_stage_7_desc)
        else -> PlantGrowthStage(
            stageIndex = 8,
            titleRes = R.string.warrior_stage_8_title,
            descRes = R.string.warrior_stage_8_desc,
            infiniteTierNumber = tier,
            extraStarCount = stars
        )
    }
}

/**
 * 5-Layer 100% East Asian Classical Battlefield & 9-Stage Evolving Warrior Scene
 * rendered purely via Jetpack Compose Canvas.
 *
 * Features jagged rocky battlefield terrain studded with slanted ancient East Asian
 * swords/sabers with fluttering red tassels, bronze fire braziers linked to home workout
 * progress & good sleep streaks, serrated rectangular war banners, 9 East Asian warrior ranks
 * (Militia -> Emperor + infinite realms beyond 365 days), workout blade qi, good-sleep clear
 * blood moon/dawn sun, and rising embers respecting [animationsEnabled].
 */
@Composable
fun LivingWarriorCanvas(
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
    val stage = warriorStageForDays(completeDays)

    val workoutRatio = if (weeklyWorkoutGoal > 0) {
        (weeklyWorkoutsDone.toFloat() / weeklyWorkoutGoal.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val sleepRatio = (goodSleepStreak.toFloat() / 4f).coerceIn(0f, 1f)
    val vitalityRatio = (workoutRatio * 0.60f + sleepRatio * 0.40f +
        (if (isWorkoutDoneToday) 0.12f else 0f) +
        (if (isLatestSleepGood) 0.08f else 0f)).coerceIn(0f, 1f)
    val litBraziersCount = when {
        vitalityRatio >= 0.90f -> 4
        vitalityRatio >= 0.65f -> 3
        vitalityRatio >= 0.40f -> 2
        vitalityRatio >= 0.20f -> 1
        else -> 0
    }

    val slowPhase: Float
    val swayRad: Float
    if (shouldAnimate) {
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

    val terrainPath = remember { Path() }
    val bannerPath = remember { Path() }
    val warriorPath = remember { Path() }

    // Dual-mode East Asian Battlefield Palettes (Mahogany crimson-brown night & warm dawn)
    val skyTop = if (isDark) {
        if (isLatestSleepGood) Color(0xFF281216) else Color(0xFF2B1418)
    } else {
        if (isLatestSleepGood) Color(0xFFFEEFE8) else Color(0xFFFCE9E0)
    }
    val skyBottom = if (isDark) {
        if (isLatestSleepGood) Color(0xFF4D1C22) else Color(0xFF471A1F)
    } else {
        if (isLatestSleepGood) Color(0xFFF6CEBE) else Color(0xFFF4C8B8)
    }

    val farMountainColor = if (isDark) Color(0xFF36181D) else Color(0xFFDDA89B)
    val midMountainColor = if (isDark) Color(0xFF2A1317) else Color(0xFFC28277)
    val rockTopColor = if (isDark) Color(0xFF3A2125) else Color(0xFF8B655E)
    val rockMidColor = if (isDark) Color(0xFF2B171B) else Color(0xFF6F4D47)
    val rockDeepColor = if (isDark) Color(0xFF1F1013) else Color(0xFF523733)
    val rockEdgeHighlight = if (isDark) Color(0xFF5E363D) else Color(0xFFB38B82)

    val crimsonBanner = if (isDark) Color(0xFFC64848) else Color(0xFFA31616)
    val crimsonBright = if (isDark) Color(0xFFE04844) else Color(0xFFB71C1C)
    val crimsonDeep = if (isDark) Color(0xFF8A2226) else Color(0xFF7F1215)
    val bronzeGold = if (isDark) Color(0xFFE5A94C) else Color(0xFFA86F24)
    val brightGold = if (isDark) Color(0xFFFFD57A) else Color(0xFFE5AD48)
    val flameOrange = if (isDark) Color(0xFFFF784E) else Color(0xFFD84315)
    val flameCore = if (isDark) Color(0xFFFFE082) else Color(0xFFFFCC80)
    val armorDark = if (isDark) Color(0xFF332327) else Color(0xFF36272A)
    val armorSteel = if (isDark) Color(0xFF75656A) else Color(0xFF5C4C50)
    val armorHighlight = if (isDark) Color(0xFFA8979D) else Color(0xFF8C7B80)
    val bladeSteel = if (isDark) Color(0xFFECE6E8) else Color(0xFFDED7D9)
    val jadeColor = if (isDark) Color(0xFF66B58B) else Color(0xFF2E7D52)
    val emberCrackColor = if (isDark) Color(0xFFFF6E40) else Color(0xFFC84A20)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val pulse = 0.78f + 0.22f * sin(swayRad)
        val fastFlicker = 0.74f + 0.26f * sin(swayRad * 2.3f)

        // ============================================================
        // LAYER 1: SKY, BLOOD MOON / DAWN SUN & WAR SMOKE/CLOUDS
        // ============================================================
        drawRect(
            brush = Brush.verticalGradient(listOf(skyTop, skyBottom)),
            size = size
        )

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

            val moonCenter = Offset(w * 0.79f, h * 0.21f)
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
                drawCircle(
                    color = Color(0xFFFFDAD6).copy(alpha = 0.45f),
                    radius = moonRadius,
                    center = moonCenter,
                    style = Stroke(width = 1.2f)
                )
            }

            val smokeAlpha = if (isLatestSleepGood) 0.08f else 0.16f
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

            val cloudAlpha = if (isLatestSleepGood) 0.24f else 0.42f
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
        // LAYER 2: STEEP EAST ASIAN CRAG PEAKS & DISTANT SERRATED WAR BANNERS
        // ============================================================
        terrainPath.reset()
        terrainPath.moveTo(0f, h * 0.65f)
        terrainPath.lineTo(w * 0.11f, h * 0.49f)
        terrainPath.lineTo(w * 0.23f, h * 0.59f)
        terrainPath.lineTo(w * 0.37f, h * 0.45f)
        terrainPath.lineTo(w * 0.53f, h * 0.57f)
        terrainPath.lineTo(w * 0.70f, h * 0.47f)
        terrainPath.lineTo(w * 0.85f, h * 0.56f)
        terrainPath.lineTo(w, h * 0.50f)
        terrainPath.lineTo(w, h)
        terrainPath.lineTo(0f, h)
        terrainPath.close()
        drawPath(terrainPath, color = farMountainColor)

        terrainPath.reset()
        terrainPath.moveTo(0f, h * 0.74f)
        terrainPath.lineTo(w * 0.15f, h * 0.62f)
        terrainPath.lineTo(w * 0.31f, h * 0.69f)
        terrainPath.lineTo(w * 0.50f, h * 0.65f)
        terrainPath.lineTo(w * 0.69f, h * 0.70f)
        terrainPath.lineTo(w * 0.85f, h * 0.61f)
        terrainPath.lineTo(w, h * 0.68f)
        terrainPath.lineTo(w, h)
        terrainPath.lineTo(0f, h)
        terrainPath.close()
        drawPath(terrainPath, color = midMountainColor)

        // Distant rectangular serrated-edge East Asian war banners on the ridge
        drawOrientalSerratedBanner(
            base = Offset(w * 0.15f, h * 0.63f),
            poleHeight = h * (if (compact) 0.15f else 0.17f),
            flagWidth = w * (if (compact) 0.075f else 0.056f),
            flagHeight = h * (if (compact) 0.068f else 0.076f),
            waveRad = swayRad,
            poleColor = armorDark,
            flagColor = crimsonBanner,
            trimColor = bronzeGold,
            path = bannerPath
        )
        if (!compact) {
            drawOrientalSerratedBanner(
                base = Offset(w * 0.85f, h * 0.62f),
                poleHeight = h * 0.15f,
                flagWidth = w * 0.052f,
                flagHeight = h * 0.070f,
                waveRad = swayRad + 1.5f,
                poleColor = armorDark,
                flagColor = crimsonBanner,
                trimColor = bronzeGold,
                path = bannerPath
            )
        }

        // ============================================================
        // LAYER 3: CRAGGY ROCKY BATTLEFIELD GROUND (NO MOUNDS, NO T-CROSSES)
        //          + 3–5 PLANTED ANCIENT ORIENTAL SWORDS/SABERS WITH RED TASSELS
        //          + LOW-PROFILE BRONZE FIRE BRAZIERS FOR DAILY STEPS
        // ============================================================
        val groundY = h * 0.78f

        // Broad stepped angular rocky plateau spanning full width (flat rugged battlefield rock, never a burial mound)
        terrainPath.reset()
        terrainPath.moveTo(0f, h * 0.79f)
        terrainPath.lineTo(w * 0.09f, h * 0.76f)
        terrainPath.lineTo(w * 0.18f, h * 0.80f)
        terrainPath.lineTo(w * 0.29f, h * 0.77f)
        terrainPath.lineTo(w * 0.42f, h * 0.78f)
        terrainPath.lineTo(w * 0.58f, h * 0.78f)
        terrainPath.lineTo(w * 0.71f, h * 0.765f)
        terrainPath.lineTo(w * 0.83f, h * 0.80f)
        terrainPath.lineTo(w * 0.92f, h * 0.765f)
        terrainPath.lineTo(w, h * 0.79f)
        terrainPath.lineTo(w, h)
        terrainPath.lineTo(0f, h)
        terrainPath.close()
        drawPath(
            path = terrainPath,
            brush = Brush.verticalGradient(
                colors = listOf(rockTopColor, rockMidColor, rockDeepColor),
                startY = h * 0.75f,
                endY = h
            )
        )

        // Angular basalt rock slabs & fractured cliff facets
        terrainPath.reset()
        terrainPath.moveTo(0f, h * 0.87f)
        terrainPath.lineTo(w * 0.14f, h * 0.83f)
        terrainPath.lineTo(w * 0.28f, h * 0.86f)
        terrainPath.lineTo(w * 0.36f, h * 0.92f)
        terrainPath.lineTo(0f, h * 0.95f)
        terrainPath.close()
        drawPath(terrainPath, color = rockDeepColor.copy(alpha = 0.72f))

        terrainPath.reset()
        terrainPath.moveTo(w, h * 0.86f)
        terrainPath.lineTo(w * 0.84f, h * 0.825f)
        terrainPath.lineTo(w * 0.68f, h * 0.87f)
        terrainPath.lineTo(w * 0.62f, h * 0.93f)
        terrainPath.lineTo(w, h * 0.95f)
        terrainPath.close()
        drawPath(terrainPath, color = rockDeepColor.copy(alpha = 0.72f))

        // Crisp chiseled stone top-edge highlights
        drawLine(
            color = rockEdgeHighlight.copy(alpha = 0.65f),
            start = Offset(w * 0.29f, h * 0.77f),
            end = Offset(w * 0.42f, h * 0.78f),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = rockEdgeHighlight.copy(alpha = 0.65f),
            start = Offset(w * 0.58f, h * 0.78f),
            end = Offset(w * 0.71f, h * 0.765f),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Subtle glowing ember fissures deep in the battlefield stone
        val crackAlpha = (if (isDark) 0.50f else 0.30f) * pulse
        val fissures = listOf(
            listOf(Offset(w * 0.22f, h * 0.91f), Offset(w * 0.29f, h * 0.88f), Offset(w * 0.34f, h * 0.92f)),
            listOf(Offset(w * 0.66f, h * 0.90f), Offset(w * 0.73f, h * 0.87f), Offset(w * 0.79f, h * 0.91f))
        )
        for (pts in fissures) {
            terrainPath.reset()
            terrainPath.moveTo(pts[0].x, pts[0].y)
            terrainPath.lineTo(pts[1].x, pts[1].y)
            terrainPath.lineTo(pts[2].x, pts[2].y)
            drawPath(
                path = terrainPath,
                color = emberCrackColor.copy(alpha = crackAlpha * 0.42f),
                style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = terrainPath,
                color = flameCore.copy(alpha = crackAlpha),
                style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        // 3–5 Ancient East Asian Swords & Curved Sabers planted slantwise in the rocky ground
        // Each has bright steel blade, compact bronze oriental guard, wrapped hilt & fluttering red silk tassel!
        val weaponScale = if (compact) 0.76f else 1.0f
        drawPlantedOrientalBlade(
            groundPoint = Offset(w * 0.14f, h * 0.84f),
            length = 29.dp.toPx() * weaponScale,
            tiltDeg = -18f,
            isCurvedDao = false,
            waveRad = swayRad,
            bladeColor = bladeSteel,
            guardColor = bronzeGold,
            hiltColor = armorDark,
            tasselColor = crimsonBright,
            path = terrainPath
        )
        drawPlantedOrientalBlade(
            groundPoint = Offset(w * 0.86f, h * 0.84f),
            length = 30.dp.toPx() * weaponScale,
            tiltDeg = 20f,
            isCurvedDao = true,
            waveRad = swayRad + 1.1f,
            bladeColor = bladeSteel,
            guardColor = bronzeGold,
            hiltColor = armorDark,
            tasselColor = crimsonBright,
            path = terrainPath
        )
        drawPlantedOrientalBlade(
            groundPoint = Offset(w * 0.27f, h * 0.88f),
            length = 24.dp.toPx() * weaponScale,
            tiltDeg = 14f,
            isCurvedDao = true,
            waveRad = swayRad + 2.2f,
            bladeColor = bladeSteel,
            guardColor = bronzeGold,
            hiltColor = armorDark,
            tasselColor = crimsonBright,
            path = terrainPath
        )
        if (!compact) {
            drawPlantedOrientalBlade(
                groundPoint = Offset(w * 0.74f, h * 0.88f),
                length = 26.dp.toPx(),
                tiltDeg = -15f,
                isCurvedDao = false,
                waveRad = swayRad + 0.6f,
                bladeColor = bladeSteel,
                guardColor = bronzeGold,
                hiltColor = armorDark,
                tasselColor = crimsonBright,
                path = terrainPath
            )
            drawPlantedOrientalBlade(
                groundPoint = Offset(w * 0.06f, h * 0.90f),
                length = 23.dp.toPx(),
                tiltDeg = 12f,
                isCurvedDao = false,
                waveRad = swayRad + 1.8f,
                bladeColor = bladeSteel,
                guardColor = bronzeGold,
                hiltColor = armorDark,
                tasselColor = crimsonBright,
                path = terrainPath
            )
        }

        // 4 Low-Profile Oriental Bronze Fire Braziers (seated flush on rock — never T-shaped poles!)
        val brazierPositions = listOf(
            Offset(w * (if (compact) 0.22f else 0.23f), h * 0.80f),
            Offset(w * (if (compact) 0.78f else 0.77f), h * 0.80f),
            Offset(w * (if (compact) 0.10f else 0.11f), h * 0.87f),
            Offset(w * (if (compact) 0.90f else 0.89f), h * 0.87f)
        )
        val brazierScale = if (compact) 0.76f else 1.0f
        brazierPositions.forEachIndexed { idx, pos ->
            drawOrientalFireBrazier(
                base = pos,
                isLit = idx < litBraziersCount,
                scaleFactor = brazierScale,
                flicker = 0.78f + 0.22f * sin(swayRad * 2.2f + idx * 1.4f),
                isDark = isDark,
                bronzeDark = armorDark,
                bronzeTrim = bronzeGold,
                flameOuter = crimsonBright,
                flameMid = flameOrange,
                flameCore = flameCore,
                path = terrainPath
            )
        }

        // ============================================================
        // LAYER 4: CENTERPIECE 100% EAST ASIAN WARRIOR (9 STAGES: 0..8)
        // ============================================================
        val footY = groundY + h * 0.01f
        val warriorScale = if (compact) {
            (minOf(w / 168.dp.toPx(), h / 182.dp.toPx())).coerceIn(0.68f, 0.96f)
        } else {
            (minOf(w / 305.dp.toPx(), h / 214.dp.toPx())).coerceIn(0.92f, 1.14f)
        }

        // Heroic Aura / Imperial Sun-and-Moon Halo behind Warrior (Stage 6+, or Workout Done boost)
        if (stage.stageIndex >= 6 || isWorkoutDoneToday) {
            val auraCenter = Offset(cx, footY - 48.dp.toPx() * warriorScale)
            val auraRadius = (when {
                stage.stageIndex >= 8 -> 76.dp.toPx()
                stage.stageIndex == 7 -> 66.dp.toPx()
                else -> 56.dp.toPx()
            }) * warriorScale

            val baseStrength = when {
                stage.stageIndex >= 8 -> 0.48f
                stage.stageIndex == 7 -> 0.36f
                stage.stageIndex == 6 -> 0.30f
                else -> 0.22f
            }
            val strength = (baseStrength * if (isWorkoutDoneToday) 1.25f else 1.0f).coerceAtMost(0.64f)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        brightGold.copy(alpha = strength * pulse),
                        crimsonBright.copy(alpha = (strength * 0.62f) * pulse),
                        Color.Transparent
                    ),
                    center = auraCenter,
                    radius = auraRadius
                ),
                radius = auraRadius,
                center = auraCenter
            )

            // Stage 7 (Royal Prince): Luminous royal aura ring
            if (stage.stageIndex == 7) {
                drawCircle(
                    color = brightGold.copy(alpha = 0.46f * pulse),
                    radius = auraRadius * 0.64f,
                    center = auraCenter,
                    style = Stroke(width = 1.8.dp.toPx())
                )
            }

            // Stage 8 (Emperor 365+): Majestic Imperial Sun & Moon Celestial Halo (Hào quang Nhật Nguyệt)
            if (stage.stageIndex >= 8) {
                val ringR = auraRadius * 0.66f
                drawCircle(
                    color = brightGold.copy(alpha = 0.65f * pulse),
                    radius = ringR,
                    center = auraCenter,
                    style = Stroke(width = 2.2.dp.toPx())
                )
                drawCircle(
                    color = crimsonBright.copy(alpha = 0.42f * pulse),
                    radius = ringR * 0.84f,
                    center = auraCenter,
                    style = Stroke(width = 1.3.dp.toPx())
                )
                // Golden Sun Orb (Nhật) on upper-left of halo
                val sunOrb = Offset(auraCenter.x - ringR * 0.78f, auraCenter.y - ringR * 0.56f)
                drawCircle(color = flameOrange.copy(alpha = 0.40f * pulse), radius = 11.dp.toPx() * warriorScale, center = sunOrb)
                drawCircle(color = brightGold, radius = 6.2.dp.toPx() * warriorScale, center = sunOrb)
                drawCircle(color = Color.White.copy(alpha = 0.85f), radius = 2.6.dp.toPx() * warriorScale, center = sunOrb)

                // Luminous Crescent Moon Orb (Nguyệt) on upper-right of halo
                val moonOrb = Offset(auraCenter.x + ringR * 0.78f, auraCenter.y - ringR * 0.56f)
                drawCircle(color = Color(0xFFFFF3D1).copy(alpha = 0.34f * pulse), radius = 10.dp.toPx() * warriorScale, center = moonOrb)
                drawCircle(color = Color(0xFFFFF6DE), radius = 5.6.dp.toPx() * warriorScale, center = moonOrb)
                drawCircle(
                    color = if (isDark) Color(0xFF2B1014) else Color(0xFFF6D0C2),
                    radius = 4.6.dp.toPx() * warriorScale,
                    center = Offset(moonOrb.x + 2.4.dp.toPx() * warriorScale, moonOrb.y - 1.2.dp.toPx() * warriorScale)
                )

                // Infinite Realm Golden Stars (>365 days, +1 star per 180 days, up to 5 visual stars)
                val visualStars = stage.extraStarCount.coerceAtMost(5)
                for (s in 0 until visualStars) {
                    val spread = if (visualStars == 1) 0f else (s - (visualStars - 1) / 2f) * 0.36f
                    val angle = -PI.toFloat() / 2f + spread
                    val sx = auraCenter.x + cos(angle) * (ringR * 1.15f)
                    val sy = auraCenter.y + sin(angle) * (ringR * 1.15f)
                    drawTinyGoldenStar(
                        center = Offset(sx, sy),
                        radius = 4.2.dp.toPx() * warriorScale,
                        color = brightGold
                    )
                }
            }
        }

        // Subtle flat ground contact shadow beneath boots (thin line shadow, never a mound)
        drawLine(
            color = Color.Black.copy(alpha = if (isDark) 0.48f else 0.25f),
            start = Offset(cx - 17.dp.toPx() * warriorScale, footY + 1.dp.toPx() * warriorScale),
            end = Offset(cx + 17.dp.toPx() * warriorScale, footY + 1.dp.toPx() * warriorScale),
            strokeWidth = 4.dp.toPx() * warriorScale,
            cap = StrokeCap.Round
        )

        scale(scale = warriorScale, pivot = Offset(cx, footY)) {
            drawEastAsianWarrior(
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
                crimsonDeep = crimsonDeep,
                crimsonBanner = crimsonBanner,
                bronzeGold = bronzeGold,
                brightGold = brightGold,
                bladeSteel = bladeSteel,
                jadeColor = jadeColor,
                flameOrange = flameOrange,
                flameCore = flameCore,
                path = warriorPath
            )
        }

        // ============================================================
        // LAYER 5: RISING LIVING EMBERS (8–12 embers, respects animationsEnabled)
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

            drawCircle(
                color = emberColor.copy(alpha = clampedAlpha * 0.36f),
                radius = coreR * 2.8f,
                center = Offset(ex, ey)
            )
            drawCircle(
                color = if (i % 3 == 2) flameCore.copy(alpha = clampedAlpha) else emberColor.copy(alpha = clampedAlpha),
                radius = coreR,
                center = Offset(ex, ey)
            )
        }
    }
}

/**
 * Vector East Asian War Emblem (Crimson Octagonal Crest + Oriental Sword & Flame)
 * for the Home Top Bar when Warrior theme is active.
 */
@Composable
fun OverviewWarriorAccent(
    modifier: Modifier = Modifier
) {
    val isDark = LocalGardenColors.current.isDark
    val crestFill = if (isDark) Color(0xFF4A1416) else Color(0xFFB71C1C)
    val crestGold = if (isDark) Color(0xFFE5A94C) else Color(0xFFA66E24)
    val bladeColor = if (isDark) Color(0xFFFFDAD6) else Color(0xFFFFF5F3)
    val flameAccent = if (isDark) Color(0xFFFF7043) else Color(0xFFFFB74D)
    val path = remember { Path() }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        // Traditional East Asian Hexagonal/Octagonal War Medallion
        path.reset()
        path.moveTo(cx, h * 0.10f)
        path.lineTo(w * 0.84f, h * 0.28f)
        path.lineTo(w * 0.84f, h * 0.70f)
        path.lineTo(cx, h * 0.92f)
        path.lineTo(w * 0.16f, h * 0.70f)
        path.lineTo(w * 0.16f, h * 0.28f)
        path.close()
        drawPath(path, color = crestFill)
        drawPath(path, color = crestGold, style = Stroke(width = w * 0.075f, join = StrokeJoin.Round))

        drawCircle(
            color = flameAccent.copy(alpha = 0.42f),
            radius = w * 0.17f,
            center = Offset(cx, h * 0.38f)
        )

        // East Asian Straight Sword (Jian) centered
        drawLine(
            color = bladeColor,
            start = Offset(cx, h * 0.22f),
            end = Offset(cx, h * 0.76f),
            strokeWidth = w * 0.09f,
            cap = StrokeCap.Round
        )
        // Compact diamond oriental guard (hộ thủ)
        path.reset()
        path.moveTo(cx, h * 0.58f)
        path.lineTo(cx + w * 0.13f, h * 0.64f)
        path.lineTo(cx, h * 0.69f)
        path.lineTo(cx - w * 0.13f, h * 0.64f)
        path.close()
        drawPath(path, color = crestGold)
    }
}

/**
 * Ultra-subtle East Asian Jian sword & auspicious cloud watermark (alpha = 0.07f)
 * for the Top Quote Card in Warrior mode.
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

        rotate(degrees = -34f, pivot = Offset(w * 0.56f, h * 0.56f)) {
            path.reset()
            path.moveTo(w * 0.56f, h * 0.08f)
            path.lineTo(w * 0.61f, h * 0.19f)
            path.lineTo(w * 0.59f, h * 0.70f)
            path.lineTo(w * 0.53f, h * 0.70f)
            path.lineTo(w * 0.51f, h * 0.19f)
            path.close()
            drawPath(path, color = watermarkColor)

            // Compact diamond oriental guard
            path.reset()
            path.moveTo(w * 0.56f, h * 0.67f)
            path.lineTo(w * 0.68f, h * 0.73f)
            path.lineTo(w * 0.56f, h * 0.78f)
            path.lineTo(w * 0.44f, h * 0.73f)
            path.close()
            drawPath(path, color = watermarkColor)

            // Hilt & tassel arc
            drawLine(
                color = watermarkColor,
                start = Offset(w * 0.56f, h * 0.77f),
                end = Offset(w * 0.56f, h * 0.91f),
                strokeWidth = 3.5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = watermarkColor,
                radius = 3.8.dp.toPx(),
                center = Offset(w * 0.56f, h * 0.93f)
            )
        }

        // Subtle sweeping auspicious war-cloud curve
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
 * Crisp monochrome vector Oriental Crest + Jian Sword icon for Top Bar & Bottom Nav.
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

        path.reset()
        path.moveTo(cx, h * 0.12f)
        path.lineTo(w * 0.84f, h * 0.28f)
        path.lineTo(w * 0.84f, h * 0.68f)
        path.lineTo(cx, h * 0.90f)
        path.lineTo(w * 0.16f, h * 0.68f)
        path.lineTo(w * 0.16f, h * 0.28f)
        path.close()
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = w * 0.095f, join = StrokeJoin.Round, cap = StrokeCap.Round)
        )

        drawLine(
            color = tint,
            start = Offset(cx, h * 0.25f),
            end = Offset(cx, h * 0.76f),
            strokeWidth = w * 0.09f,
            cap = StrokeCap.Round
        )
        // Compact diamond oriental guard
        path.reset()
        path.moveTo(cx, h * 0.56f)
        path.lineTo(cx + w * 0.14f, h * 0.62f)
        path.lineTo(cx, h * 0.68f)
        path.lineTo(cx - w * 0.14f, h * 0.62f)
        path.close()
        drawPath(path, color = tint)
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

        drawLine(
            color = tint,
            start = Offset(w * 0.14f, h * 0.88f),
            end = Offset(w * 0.66f, h * 0.36f),
            strokeWidth = w * 0.09f,
            cap = StrokeCap.Round
        )
    }
}

// ==================== INTERNAL EAST ASIAN BATTLEFIELD HELPERS ====================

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

/**
 * Draws a traditional East Asian rectangular war banner with serrated/sawtooth outer border.
 */
private fun DrawScope.drawOrientalSerratedBanner(
    base: Offset,
    poleHeight: Float,
    flagWidth: Float,
    flagHeight: Float,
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
    // Spear-tip finial
    path.reset()
    path.moveTo(top.x, top.y - 4.dp.toPx())
    path.lineTo(top.x + 2.dp.toPx(), top.y + 1.dp.toPx())
    path.lineTo(top.x - 2.dp.toPx(), top.y + 1.dp.toPx())
    path.close()
    drawPath(path, color = trimColor)

    val wave = sin(waveRad) * 2.6.dp.toPx()
    val fTop = top.y + 2.dp.toPx()
    val fBot = fTop + flagHeight
    val fRight = top.x + flagWidth
    val teeth = 4
    val stepY = flagHeight / teeth

    // Rectangular banner body with serrated right edge
    path.reset()
    path.moveTo(top.x, fTop)
    path.lineTo(fRight, fTop + wave * 0.5f)
    for (t in 0 until teeth) {
        val yMid = fTop + stepY * (t + 0.5f)
        val yNext = fTop + stepY * (t + 1f)
        val wOff = sin(waveRad + t * 0.7f) * 2.2.dp.toPx()
        path.lineTo(fRight + 3.dp.toPx(), yMid + wOff)
        path.lineTo(fRight - 0.8.dp.toPx(), yNext + wOff * 0.8f)
    }
    path.lineTo(top.x, fBot)
    path.close()
    drawPath(path, color = flagColor)
    drawPath(path, color = trimColor.copy(alpha = 0.85f), style = Stroke(width = 1.dp.toPx(), join = StrokeJoin.Round))
}

/**
 * Draws an ancient East Asian sword (Jian) or curved saber (Dao) planted slantwise into rocky ground,
 * complete with bright steel blade glint, compact bronze oriental guard, wrapped hilt & fluttering red tassel.
 */
private fun DrawScope.drawPlantedOrientalBlade(
    groundPoint: Offset,
    length: Float,
    tiltDeg: Float,
    isCurvedDao: Boolean,
    waveRad: Float,
    bladeColor: Color,
    guardColor: Color,
    hiltColor: Color,
    tasselColor: Color,
    path: Path
) {
    rotate(degrees = tiltDeg, pivot = groundPoint) {
        val bladeH = length * 0.68f
        val hiltH = length * 0.30f
        val guardY = groundPoint.y - bladeH
        val pommelY = guardY - hiltH

        if (isCurvedDao) {
            // Curved East Asian saber (Trường Đao) plunging into rock
            path.reset()
            path.moveTo(groundPoint.x - 1.2.dp.toPx(), groundPoint.y + 1.dp.toPx())
            path.quadraticTo(
                groundPoint.x - 3.6.dp.toPx(),
                groundPoint.y - bladeH * 0.48f,
                groundPoint.x - 1.6.dp.toPx(),
                guardY
            )
            path.lineTo(groundPoint.x + 1.6.dp.toPx(), guardY)
            path.quadraticTo(
                groundPoint.x + 0.4.dp.toPx(),
                groundPoint.y - bladeH * 0.50f,
                groundPoint.x + 1.2.dp.toPx(),
                groundPoint.y + 1.dp.toPx()
            )
            path.close()
            drawPath(path, color = bladeColor)
            // Gleaming curved steel edge
            drawLine(
                color = Color.White.copy(alpha = 0.78f),
                start = Offset(groundPoint.x - 2.2.dp.toPx(), groundPoint.y - bladeH * 0.46f),
                end = Offset(groundPoint.x - 1.3.dp.toPx(), guardY + 2.dp.toPx()),
                strokeWidth = 1.dp.toPx(),
                cap = StrokeCap.Round
            )
        } else {
            // Straight double-edged East Asian Jian (Cổ Kiếm)
            path.reset()
            path.moveTo(groundPoint.x - 1.4.dp.toPx(), groundPoint.y + 1.dp.toPx())
            path.lineTo(groundPoint.x - 2.0.dp.toPx(), guardY)
            path.lineTo(groundPoint.x + 2.0.dp.toPx(), guardY)
            path.lineTo(groundPoint.x + 1.4.dp.toPx(), groundPoint.y + 1.dp.toPx())
            path.close()
            drawPath(path, color = bladeColor)
            // Central steel ridge gleam
            drawLine(
                color = Color.White.copy(alpha = 0.85f),
                start = Offset(groundPoint.x, groundPoint.y - 2.dp.toPx()),
                end = Offset(groundPoint.x, guardY + 1.dp.toPx()),
                strokeWidth = 0.9.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Compact bronze East Asian diamond/cloud guard (NOT a wide Western cross!)
        path.reset()
        path.moveTo(groundPoint.x, guardY - 2.4.dp.toPx())
        path.lineTo(groundPoint.x + 4.2.dp.toPx(), guardY)
        path.lineTo(groundPoint.x, guardY + 2.4.dp.toPx())
        path.lineTo(groundPoint.x - 4.2.dp.toPx(), guardY)
        path.close()
        drawPath(path, color = guardColor)

        // Wrapped hilt
        drawLine(
            color = hiltColor,
            start = Offset(groundPoint.x, guardY - 1.5.dp.toPx()),
            end = Offset(groundPoint.x, pommelY),
            strokeWidth = 2.4.dp.toPx(),
            cap = StrokeCap.Round
        )
        // Bronze pommel ring
        drawCircle(
            color = guardColor,
            radius = 2.2.dp.toPx(),
            center = Offset(groundPoint.x, pommelY - 0.8.dp.toPx()),
            style = Stroke(width = 1.3.dp.toPx())
        )

        // Fluttering red silk tassel hanging from pommel ring
        val tasselWave = sin(waveRad) * 3.8.dp.toPx()
        path.reset()
        path.moveTo(groundPoint.x, pommelY - 0.5.dp.toPx())
        path.quadraticTo(
            groundPoint.x + 6.dp.toPx() + tasselWave * 0.5f,
            pommelY + 3.dp.toPx(),
            groundPoint.x + 11.dp.toPx() + tasselWave,
            pommelY + 8.dp.toPx()
        )
        drawPath(
            path = path,
            color = tasselColor,
            style = Stroke(width = 2.0.dp.toPx(), cap = StrokeCap.Round)
        )
        path.reset()
        path.moveTo(groundPoint.x, pommelY - 0.5.dp.toPx())
        path.quadraticTo(
            groundPoint.x + 4.5.dp.toPx() + tasselWave * 0.4f,
            pommelY + 5.dp.toPx(),
            groundPoint.x + 8.dp.toPx() + tasselWave * 0.85f,
            pommelY + 11.dp.toPx()
        )
        drawPath(
            path = path,
            color = tasselColor.copy(alpha = 0.85f),
            style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

/**
 * Low-profile wide East Asian bronze war brazier (Đỉnh lửa chiến trận) seated on rock.
 * Completely eliminates any dark T-pole or cross-like silhouette when unlit.
 */
private fun DrawScope.drawOrientalFireBrazier(
    base: Offset,
    isLit: Boolean,
    scaleFactor: Float,
    flicker: Float,
    isDark: Boolean,
    bronzeDark: Color,
    bronzeTrim: Color,
    flameOuter: Color,
    flameMid: Color,
    flameCore: Color,
    path: Path
) {
    val halfW = 7.5.dp.toPx() * scaleFactor
    val bowlH = 5.5.dp.toPx() * scaleFactor

    // Wide flared cauldron basin
    path.reset()
    path.moveTo(base.x - halfW, base.y - bowlH)
    path.lineTo(base.x + halfW, base.y - bowlH)
    path.lineTo(base.x + halfW * 0.65f, base.y)
    path.lineTo(base.x - halfW * 0.65f, base.y)
    path.close()
    drawPath(path, color = bronzeDark)
    drawPath(path, color = bronzeTrim.copy(alpha = 0.85f), style = Stroke(width = 1.1.dp.toPx(), join = StrokeJoin.Round))

    // Rim accent bar
    drawLine(
        color = bronzeTrim,
        start = Offset(base.x - halfW - 1.dp.toPx() * scaleFactor, base.y - bowlH),
        end = Offset(base.x + halfW + 1.dp.toPx() * scaleFactor, base.y - bowlH),
        strokeWidth = 1.6.dp.toPx() * scaleFactor,
        cap = StrokeCap.Round
    )

    if (isLit) {
        val flameCenterY = base.y - bowlH - 5.dp.toPx() * scaleFactor
        val glowR = 20.dp.toPx() * scaleFactor * flicker
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    flameMid.copy(alpha = (if (isDark) 0.50f else 0.34f) * flicker),
                    flameOuter.copy(alpha = 0.15f * flicker),
                    Color.Transparent
                ),
                center = Offset(base.x, flameCenterY),
                radius = glowR
            ),
            radius = glowR,
            center = Offset(base.x, flameCenterY)
        )
        // Layered flickering flame tongue
        path.reset()
        path.moveTo(base.x - halfW * 0.65f, base.y - bowlH)
        path.quadraticTo(
            base.x - halfW * 0.55f,
            base.y - bowlH - 8.dp.toPx() * scaleFactor,
            base.x,
            base.y - bowlH - 14.dp.toPx() * scaleFactor * flicker
        )
        path.quadraticTo(
            base.x + halfW * 0.55f,
            base.y - bowlH - 8.dp.toPx() * scaleFactor,
            base.x + halfW * 0.65f,
            base.y - bowlH
        )
        path.close()
        drawPath(path, color = flameOuter)

        path.reset()
        path.moveTo(base.x - halfW * 0.38f, base.y - bowlH)
        path.quadraticTo(
            base.x,
            base.y - bowlH - 10.dp.toPx() * scaleFactor * flicker,
            base.x + halfW * 0.38f,
            base.y - bowlH
        )
        path.close()
        drawPath(path, color = flameMid)

        drawCircle(
            color = flameCore,
            radius = 2.2.dp.toPx() * scaleFactor,
            center = Offset(base.x, base.y - bowlH - 2.6.dp.toPx() * scaleFactor)
        )
    }
}

private fun DrawScope.drawTinyGoldenStar(
    center: Offset,
    radius: Float,
    color: Color
) {
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) radius else radius * 0.45f
        val a = (i * 36.0 - 90.0) * PI / 180.0
        val px = center.x + (cos(a) * r).toFloat()
        val py = center.y + (sin(a) * r).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path, color = color)
}

/**
 * Draws the centerpiece 100% East Asian Warrior across all 9 ranks (0..8):
 * 0 Dân Binh, 1 Bộ Binh, 2 Tiên Phong, 3 Hiệu Úy, 4 Tướng Quân,
 * 5 Đại Tướng, 6 Nguyên Soái, 7 Thân Vương, 8 Hoàng Đế.
 */
private fun DrawScope.drawEastAsianWarrior(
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
    crimsonBanner: Color,
    bronzeGold: Color,
    brightGold: Color,
    bladeSteel: Color,
    jadeColor: Color,
    flameOrange: Color,
    flameCore: Color,
    path: Path
) {
    val breatheY = sin(swayRad) * 1.0.dp.toPx()
    val windWave = sin(swayRad) * 5.dp.toPx()
    val windWave2 = sin(swayRad + 1.15f) * 6.dp.toPx()

    val hipY = footY - 26.dp.toPx() + breatheY * 0.4f
    val shoulderY = footY - 52.dp.toPx() + breatheY
    val headY = footY - 63.dp.toPx() + breatheY

    // ==================== 1. BEHIND-THE-BACK WAR BANNERS (STAGE 5: SINGLE, STAGE 6+: TWIN) ====================
    if (stageIndex >= 5) {
        // Primary right-leaning East Asian rectangular serrated war banner behind back
        drawBackOrientalBanner(
            poleStart = Offset(cx - 18.dp.toPx(), footY - 4.dp.toPx()),
            poleEnd = Offset(cx + 22.dp.toPx(), footY - 96.dp.toPx()),
            flagWidth = 30.dp.toPx(),
            flagHeight = 20.dp.toPx(),
            flipLeft = false,
            waveRad = swayRad,
            poleColor = armorDark,
            flagColor = if (stageIndex >= 8) crimsonPrimary else crimsonBanner,
            trimColor = if (stageIndex >= 7) brightGold else bronzeGold,
            path = path
        )
    }
    if (stageIndex >= 6) {
        // Second left-leaning war banner (Song Kỳ for Marshal, Prince & Emperor)
        drawBackOrientalBanner(
            poleStart = Offset(cx + 18.dp.toPx(), footY - 4.dp.toPx()),
            poleEnd = Offset(cx - 22.dp.toPx(), footY - 96.dp.toPx()),
            flagWidth = 28.dp.toPx(),
            flagHeight = 19.dp.toPx(),
            flipLeft = true,
            waveRad = swayRad + 1.3f,
            poleColor = armorDark,
            flagColor = if (stageIndex >= 8) crimsonPrimary else crimsonDeep,
            trimColor = if (stageIndex >= 7) brightGold else bronzeGold,
            path = path
        )
    }

    // ==================== 2. FLOWING RED CAPE (STAGE 2 SHORT, STAGE 4+ LONG IMPERIAL MANTLE) ====================
    if (stageIndex >= 2) {
        val isShortCape = stageIndex <= 3
        val capeReachX = when {
            stageIndex >= 8 -> 44.dp.toPx()
            stageIndex >= 6 -> 40.dp.toPx()
            stageIndex >= 4 -> 35.dp.toPx()
            else -> 25.dp.toPx()
        }
        val capeBottomY = if (isShortCape) footY - 18.dp.toPx() else footY - 2.dp.toPx()
        path.reset()
        path.moveTo(cx - 11.dp.toPx(), shoulderY + 1.dp.toPx())
        path.lineTo(cx + 11.dp.toPx(), shoulderY + 1.dp.toPx())
        path.cubicTo(
            cx + 15.dp.toPx() + windWave * 0.4f, hipY,
            cx + 9.dp.toPx() + windWave * 0.6f, capeBottomY - 6.dp.toPx(),
            cx + 5.dp.toPx() + windWave * 0.5f, capeBottomY
        )
        path.quadraticTo(
            cx - capeReachX * 0.55f + windWave,
            capeBottomY + 2.dp.toPx(),
            cx - capeReachX + windWave2,
            capeBottomY - 4.dp.toPx()
        )
        path.cubicTo(
            cx - capeReachX * 0.72f + windWave * 0.6f, hipY,
            cx - 18.dp.toPx(), shoulderY + 10.dp.toPx(),
            cx - 11.dp.toPx(), shoulderY + 1.dp.toPx()
        )
        path.close()
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = when {
                    stageIndex >= 8 -> listOf(crimsonPrimary, crimsonDeep)
                    stageIndex >= 6 -> listOf(crimsonDeep, Color(0xFF4E0B0E))
                    else -> listOf(crimsonPrimary, crimsonDeep)
                },
                startY = shoulderY,
                endY = capeBottomY
            )
        )
        if (stageIndex >= 4) {
            drawPath(
                path = path,
                color = (if (stageIndex >= 7) brightGold else bronzeGold).copy(alpha = 0.65f),
                style = Stroke(width = 1.3.dp.toPx(), join = StrokeJoin.Round)
            )
        }
    }

    // ==================== 3. STAGE 0 CAMPFIRE (DÂN BINH REKINDLING RESOLVE) ====================
    if (stageIndex == 0) {
        val fireX = cx - 27.dp.toPx()
        val fireY = footY - 1.dp.toPx()
        drawLine(
            color = Color(0xFF5D3A29),
            start = Offset(fireX - 9.dp.toPx(), fireY + 1.dp.toPx()),
            end = Offset(fireX + 9.dp.toPx(), fireY - 3.dp.toPx()),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF4A2C1F),
            start = Offset(fireX - 8.dp.toPx(), fireY - 3.dp.toPx()),
            end = Offset(fireX + 8.dp.toPx(), fireY + 1.dp.toPx()),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    flameOrange.copy(alpha = 0.44f * flicker),
                    crimsonPrimary.copy(alpha = 0.15f * flicker),
                    Color.Transparent
                ),
                center = Offset(fireX, fireY - 7.dp.toPx()),
                radius = 20.dp.toPx()
            ),
            radius = 20.dp.toPx(),
            center = Offset(fireX, fireY - 7.dp.toPx())
        )
        path.reset()
        path.moveTo(fireX - 5.5.dp.toPx(), fireY - 1.dp.toPx())
        path.quadraticTo(fireX - 6.dp.toPx(), fireY - 10.dp.toPx(), fireX, fireY - 16.dp.toPx() * flicker)
        path.quadraticTo(fireX + 6.dp.toPx(), fireY - 10.dp.toPx(), fireX + 5.5.dp.toPx(), fireY - 1.dp.toPx())
        path.close()
        drawPath(path, color = flameOrange)
        path.reset()
        path.moveTo(fireX - 3.dp.toPx(), fireY - 1.dp.toPx())
        path.quadraticTo(fireX, fireY - 10.dp.toPx() * flicker, fireX + 3.dp.toPx(), fireY - 1.dp.toPx())
        path.close()
        drawPath(path, color = flameCore)
    }

    // ==================== 4. LEGS, BOOTS & EAST ASIAN ROBE SKIRT (CHIẾN BÀO / LONG BÀO) ====================
    val legColor = when {
        stageIndex >= 8 -> crimsonDeep
        stageIndex >= 5 -> armorSteel
        else -> armorDark
    }
    drawLine(
        color = legColor,
        start = Offset(cx - 5.5.dp.toPx(), hipY),
        end = Offset(cx - 9.dp.toPx(), footY - 2.dp.toPx()),
        strokeWidth = 6.5.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = legColor,
        start = Offset(cx + 5.5.dp.toPx(), hipY),
        end = Offset(cx + 9.dp.toPx(), footY - 2.dp.toPx()),
        strokeWidth = 6.5.dp.toPx(),
        cap = StrokeCap.Round
    )

    // Layered East Asian armored skirt / battle robe tassets (Stage 2+)
    if (stageIndex >= 2) {
        val robeBottomY = if (stageIndex >= 6) footY - 4.dp.toPx() else footY - 10.dp.toPx()
        val robeFill = when {
            stageIndex >= 8 -> crimsonPrimary // Emperor Red-Gold Dragon Robe
            stageIndex == 7 -> crimsonDeep    // Royal Prince Dragon Robe
            stageIndex == 6 -> crimsonDeep    // Marshal Deep Crimson Battle Robe
            stageIndex == 5 -> bronzeGold     // Grand General Gilded Armor Skirt
            else -> armorSteel
        }
        val robeTrim = if (stageIndex >= 5) brightGold else bronzeGold
        path.reset()
        path.moveTo(cx - 9.dp.toPx(), hipY)
        path.lineTo(cx + 9.dp.toPx(), hipY)
        path.lineTo(cx + 14.dp.toPx(), robeBottomY)
        path.lineTo(cx + 3.dp.toPx(), robeBottomY)
        path.lineTo(cx, robeBottomY - 4.dp.toPx())
        path.lineTo(cx - 3.dp.toPx(), robeBottomY)
        path.lineTo(cx - 14.dp.toPx(), robeBottomY)
        path.close()
        drawPath(path, color = robeFill)
        drawPath(path, color = robeTrim.copy(alpha = 0.8f), style = Stroke(width = 1.2.dp.toPx(), join = StrokeJoin.Round))

        // Central embroidered front robe sash panel (vạt trước cổ trang)
        path.reset()
        path.moveTo(cx - 4.dp.toPx(), hipY + 1.dp.toPx())
        path.lineTo(cx + 4.dp.toPx(), hipY + 1.dp.toPx())
        path.lineTo(cx + 5.dp.toPx(), robeBottomY + 1.dp.toPx())
        path.lineTo(cx, robeBottomY + 3.5.dp.toPx())
        path.lineTo(cx - 5.dp.toPx(), robeBottomY + 1.dp.toPx())
        path.close()
        drawPath(path, color = if (stageIndex >= 8) brightGold else crimsonPrimary)
        if (stageIndex >= 7) {
            // Dragon-cloud gold weave dashes on central robe
            drawLine(
                color = if (stageIndex >= 8) crimsonPrimary else brightGold,
                start = Offset(cx - 2.dp.toPx(), hipY + 7.dp.toPx()),
                end = Offset(cx + 2.dp.toPx(), hipY + 11.dp.toPx()),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = if (stageIndex >= 8) crimsonPrimary else brightGold,
                start = Offset(cx + 2.dp.toPx(), hipY + 13.dp.toPx()),
                end = Offset(cx - 2.dp.toPx(), hipY + 17.dp.toPx()),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }

    // ==================== 5. TORSO: EAST ASIAN CROSSED COLLAR / LAMELLAR SCALE ARMOR / DRAGON ROBE ====================
    val chestHalfW = when {
        stageIndex >= 5 -> 13.5.dp.toPx()
        stageIndex >= 3 -> 12.2.dp.toPx()
        else -> 10.5.dp.toPx()
    }
    val waistHalfW = 8.5.dp.toPx()
    val torsoFill = when {
        stageIndex >= 8 -> crimsonPrimary // Emperor Dragon Robe
        stageIndex == 7 -> crimsonDeep    // Royal Prince Dragon-Scale Armor
        stageIndex == 6 -> crimsonDeep    // Marshal Crimson Battle Robe over Armor
        stageIndex == 5 -> bronzeGold     // Grand General Golden Lamellar
        stageIndex >= 2 -> armorSteel     // Vanguard / Captain / General Steel Lamellar
        else -> armorDark                 // Militia / Foot Soldier Cloth Tunic
    }
    path.reset()
    path.moveTo(cx - chestHalfW, shoulderY)
    path.lineTo(cx + chestHalfW, shoulderY)
    path.lineTo(cx + waistHalfW, hipY + 2.dp.toPx())
    path.lineTo(cx - waistHalfW, hipY + 2.dp.toPx())
    path.close()
    drawPath(path, color = torsoFill)

    // East Asian Collar & Scale-Lamellar Armor Texture (Giáp vảy cá / Giáp long lân)
    if (stageIndex <= 1) {
        // Crossed traditional collar (áo vạt chéo cổ trang)
        drawLine(
            color = if (stageIndex == 0) crimsonPrimary else bronzeGold,
            start = Offset(cx - 7.dp.toPx(), shoulderY + 1.dp.toPx()),
            end = Offset(cx + 6.dp.toPx(), hipY - 2.dp.toPx()),
            strokeWidth = 2.2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = armorHighlight,
            start = Offset(cx + 6.dp.toPx(), shoulderY + 1.dp.toPx()),
            end = Offset(cx - 2.dp.toPx(), shoulderY + 12.dp.toPx()),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )
    } else {
        val trimColor = when {
            stageIndex >= 7 -> brightGold
            stageIndex >= 4 -> bronzeGold
            else -> armorHighlight
        }
        drawPath(path, color = trimColor, style = Stroke(width = 1.4.dp.toPx(), join = StrokeJoin.Round))

        // Horizontal lamellar / fish-scale / dragon-scale armor bands across torso
        val scaleBandColor = when {
            stageIndex >= 8 -> brightGold.copy(alpha = 0.85f)
            stageIndex == 7 -> brightGold.copy(alpha = 0.72f)
            stageIndex == 5 -> Color(0xFF8C5312).copy(alpha = 0.65f)
            else -> armorDark.copy(alpha = 0.55f)
        }
        for (row in 1..3) {
            val ry = shoulderY + row * 6.dp.toPx()
            val halfSpan = chestHalfW - row * 1.4.dp.toPx()
            drawLine(
                color = scaleBandColor,
                start = Offset(cx - halfSpan, ry),
                end = Offset(cx + halfSpan, ry),
                strokeWidth = 1.2.dp.toPx()
            )
            // Small scale scallops for Dragon-scale / Fish-scale armor
            if (stageIndex >= 4) {
                for (col in -2..2) {
                    val sx = cx + col * 3.4.dp.toPx()
                    if (sx > cx - halfSpan + 1.dp.toPx() && sx < cx + halfSpan - 1.dp.toPx()) {
                        drawCircle(
                            color = trimColor.copy(alpha = 0.55f),
                            radius = 1.1.dp.toPx(),
                            center = Offset(sx, ry - 2.5.dp.toPx())
                        )
                    }
                }
            }
        }

        // Traditional East Asian round chest mirror plate (Hộ tâm kính) on General+
        if (stageIndex >= 4) {
            drawCircle(
                color = if (stageIndex >= 7) brightGold else bronzeGold,
                radius = 4.2.dp.toPx(),
                center = Offset(cx, shoulderY + 10.dp.toPx())
            )
            drawCircle(
                color = if (stageIndex >= 8) crimsonPrimary else flameCore.copy(alpha = 0.85f),
                radius = 2.0.dp.toPx(),
                center = Offset(cx, shoulderY + 10.dp.toPx())
            )
        }
    }

    // Ornate Waist Belt + Jade/Gold Buckle (Đai lưng ngọc/vàng)
    drawRoundRect(
        color = if (stageIndex >= 4) brightGold else bronzeGold,
        topLeft = Offset(cx - waistHalfW - 1.5.dp.toPx(), hipY - 2.dp.toPx()),
        size = Size((waistHalfW + 1.5.dp.toPx()) * 2f, 4.2.dp.toPx()),
        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
    )
    if (stageIndex >= 7) {
        drawCircle(color = jadeColor, radius = 2.2.dp.toPx(), center = Offset(cx, hipY))
    }

    // ==================== 6. EAST ASIAN TIERED LAMELLAR SHOULDER GUARDS (STAGE 3+) ====================
    if (stageIndex >= 3) {
        val guardFill = when {
            stageIndex >= 8 -> brightGold
            stageIndex == 7 -> crimsonDeep
            stageIndex == 5 -> brightGold
            else -> armorSteel
        }
        val guardBorder = if (stageIndex >= 5) brightGold else bronzeGold
        val flareW = if (stageIndex >= 6) 10.5.dp.toPx() else 8.5.dp.toPx()

        // Left curved lamellar shoulder guard (upswept oriental armor shoulder)
        path.reset()
        path.moveTo(cx - chestHalfW + 2.dp.toPx(), shoulderY - 1.dp.toPx())
        path.quadraticTo(cx - chestHalfW - flareW * 0.5f, shoulderY - 5.dp.toPx(), cx - chestHalfW - flareW, shoulderY + 2.dp.toPx())
        path.lineTo(cx - chestHalfW - flareW * 0.7f, shoulderY + 9.dp.toPx())
        path.lineTo(cx - chestHalfW + 1.dp.toPx(), shoulderY + 6.dp.toPx())
        path.close()
        drawPath(path, color = guardFill)
        drawPath(path, color = guardBorder, style = Stroke(width = 1.4.dp.toPx(), join = StrokeJoin.Round))

        // Right curved lamellar shoulder guard
        path.reset()
        path.moveTo(cx + chestHalfW - 2.dp.toPx(), shoulderY - 1.dp.toPx())
        path.quadraticTo(cx + chestHalfW + flareW * 0.5f, shoulderY - 5.dp.toPx(), cx + chestHalfW + flareW, shoulderY + 2.dp.toPx())
        path.lineTo(cx + chestHalfW + flareW * 0.7f, shoulderY + 9.dp.toPx())
        path.lineTo(cx + chestHalfW - 1.dp.toPx(), shoulderY + 6.dp.toPx())
        path.close()
        drawPath(path, color = guardFill)
        drawPath(path, color = guardBorder, style = Stroke(width = 1.4.dp.toPx(), join = StrokeJoin.Round))
    }

    // ==================== 7. LEFT ARM (EAST ASIAN MARTIAL STANCE — NO WESTERN SHIELD) ====================
    val leftHand = Offset(cx - 15.dp.toPx(), hipY - 2.dp.toPx())
    drawLine(
        color = torsoFill,
        start = Offset(cx - chestHalfW + 1.dp.toPx(), shoulderY + 4.dp.toPx()),
        end = leftHand,
        strokeWidth = 5.2.dp.toPx(),
        cap = StrokeCap.Round
    )
    // Flowing wide silk sleeve accent on Prince & Emperor (Stage 7+)
    if (stageIndex >= 7) {
        drawLine(
            color = brightGold,
            start = Offset(leftHand.x - 2.dp.toPx(), leftHand.y - 2.dp.toPx()),
            end = Offset(leftHand.x + 2.dp.toPx(), leftHand.y + 2.dp.toPx()),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // ==================== 8. RIGHT ARM & 100% EAST ASIAN WEAPON PROGRESSION ====================
    val rightHand = Offset(cx + 16.dp.toPx(), shoulderY + 14.dp.toPx())
    drawLine(
        color = torsoFill,
        start = Offset(cx + chestHalfW - 1.dp.toPx(), shoulderY + 4.dp.toPx()),
        end = rightHand,
        strokeWidth = 5.2.dp.toPx(),
        cap = StrokeCap.Round
    )

    when (stageIndex) {
        1 -> {
            // Stage 1 (Bộ Binh): Long East Asian Spear (Trường Thương) with red silk tassel
            rotate(degrees = 14f, pivot = rightHand) {
                val shaftTop = rightHand.y - 62.dp.toPx()
                val shaftBot = rightHand.y + 28.dp.toPx()
                drawLine(
                    color = Color(0xFF5D3A29),
                    start = Offset(rightHand.x, shaftBot),
                    end = Offset(rightHand.x, shaftTop + 14.dp.toPx()),
                    strokeWidth = 2.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
                // Red spear tassel right below blade
                drawLine(
                    color = crimsonPrimary,
                    start = Offset(rightHand.x, shaftTop + 15.dp.toPx()),
                    end = Offset(rightHand.x - 5.dp.toPx() + windWave * 0.4f, shaftTop + 25.dp.toPx()),
                    strokeWidth = 2.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = crimsonPrimary.copy(alpha = 0.85f),
                    start = Offset(rightHand.x, shaftTop + 15.dp.toPx()),
                    end = Offset(rightHand.x + 4.dp.toPx() + windWave * 0.3f, shaftTop + 24.dp.toPx()),
                    strokeWidth = 2.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                // Spearhead blade (with workout glow if active)
                if (isWorkoutDone) {
                    drawLine(
                        color = flameOrange.copy(alpha = 0.55f * pulse),
                        start = Offset(rightHand.x, shaftTop - 2.dp.toPx()),
                        end = Offset(rightHand.x, shaftTop + 16.dp.toPx()),
                        strokeWidth = 9.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                path.reset()
                path.moveTo(rightHand.x, shaftTop - 2.dp.toPx())
                path.lineTo(rightHand.x + 3.4.dp.toPx(), shaftTop + 10.dp.toPx())
                path.lineTo(rightHand.x, shaftTop + 15.dp.toPx())
                path.lineTo(rightHand.x - 3.4.dp.toPx(), shaftTop + 10.dp.toPx())
                path.close()
                drawPath(path, color = bladeSteel)
            }
        }
        4, 5 -> {
            // Stage 4 (Tướng Quân) & Stage 5 (Đại Tướng): Curved East Asian Great Saber / Guandao (Đại Đao)
            rotate(degrees = 16f, pivot = rightHand) {
                val shaftBot = rightHand.y + 18.dp.toPx()
                val bladeBaseY = rightHand.y - 18.dp.toPx()
                val bladeTipY = rightHand.y - 58.dp.toPx()

                // Pole / long handle
                drawLine(
                    color = armorDark,
                    start = Offset(rightHand.x, shaftBot),
                    end = Offset(rightHand.x, bladeBaseY),
                    strokeWidth = 3.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                // Bronze dragon-collar mount
                drawCircle(color = bronzeGold, radius = 3.4.dp.toPx(), center = Offset(rightHand.x, bladeBaseY))
                // Fluttering red tassel at collar
                drawLine(
                    color = crimsonPrimary,
                    start = Offset(rightHand.x, bladeBaseY + 2.dp.toPx()),
                    end = Offset(rightHand.x - 7.dp.toPx() + windWave * 0.45f, bladeBaseY + 13.dp.toPx()),
                    strokeWidth = 2.4.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Workout or Grand General golden blade glow
                if (isWorkoutDone || stageIndex >= 5) {
                    drawLine(
                        color = (if (isWorkoutDone) flameOrange else brightGold).copy(alpha = 0.42f * pulse),
                        start = Offset(rightHand.x + 2.dp.toPx(), bladeBaseY),
                        end = Offset(rightHand.x + 3.dp.toPx(), bladeTipY),
                        strokeWidth = 12.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Broad sweeping Guandao / Dadao blade
                path.reset()
                path.moveTo(rightHand.x - 2.dp.toPx(), bladeBaseY)
                path.lineTo(rightHand.x - 2.dp.toPx(), bladeTipY + 12.dp.toPx())
                path.quadraticTo(
                    rightHand.x + 1.dp.toPx(),
                    bladeTipY - 2.dp.toPx(),
                    rightHand.x + 7.5.dp.toPx(),
                    bladeTipY + 4.dp.toPx()
                )
                path.quadraticTo(
                    rightHand.x + 9.5.dp.toPx(),
                    (bladeTipY + bladeBaseY) * 0.5f,
                    rightHand.x + 3.dp.toPx(),
                    bladeBaseY
                )
                path.close()
                drawPath(
                    path = path,
                    brush = Brush.verticalGradient(
                        colors = if (stageIndex >= 5) listOf(Color.White, bladeSteel, brightGold.copy(alpha = 0.7f))
                        else listOf(Color.White, bladeSteel),
                        startY = bladeTipY,
                        endY = bladeBaseY
                    )
                )
            }
        }
        else -> {
            // East Asian Jian Straight Sword:
            // Stage 0 Đoản Kiếm, Stage 2–3 Trường Kiếm, Stage 6 Kiếm Khí Rực Lửa,
            // Stage 7 Trường Kiếm Phát Quang, Stage 8 Thiên Tử Kiếm
            val swordLen = when (stageIndex) {
                0 -> 26.dp.toPx()
                2 -> 40.dp.toPx()
                3 -> 45.dp.toPx()
                6 -> 52.dp.toPx()
                7 -> 56.dp.toPx()
                else -> 62.dp.toPx()
            }
            val swordHalfW = when {
                stageIndex >= 8 -> 3.4.dp.toPx()
                stageIndex >= 6 -> 3.0.dp.toPx()
                else -> 2.1.dp.toPx()
            }
            val swordAngle = when {
                stageIndex == 0 -> 26f
                stageIndex >= 8 -> 10f
                else -> 15f
            }

            rotate(degrees = swordAngle, pivot = rightHand) {
                // Sword Qi / Luminous Aura (Stage 6 Fiery Qi, Stage 7 Luminous, Stage 8 Heavenly Emperor, or Workout)
                val hasQi = isWorkoutDone || stageIndex >= 6
                if (hasQi) {
                    val qiColor = when {
                        stageIndex >= 8 -> brightGold
                        stageIndex == 7 -> flameCore
                        stageIndex == 6 -> crimsonPrimary
                        else -> flameOrange
                    }
                    val qiAlpha = when {
                        stageIndex >= 8 -> 0.62f * pulse
                        stageIndex == 7 -> 0.54f * pulse
                        isWorkoutDone -> 0.52f * pulse
                        else -> 0.44f * pulse
                    }
                    drawLine(
                        color = qiColor.copy(alpha = qiAlpha),
                        start = Offset(rightHand.x, rightHand.y - 4.dp.toPx()),
                        end = Offset(rightHand.x, rightHand.y - swordLen - 4.dp.toPx()),
                        strokeWidth = swordHalfW * 4.5f,
                        cap = StrokeCap.Round
                    )
                }

                // Sleek double-edged East Asian Jian blade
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
                            stageIndex >= 8 -> listOf(Color.White, flameCore, brightGold)
                            stageIndex == 7 -> listOf(Color.White, flameCore, bladeSteel)
                            stageIndex == 6 -> listOf(flameCore, flameOrange, crimsonPrimary)
                            isWorkoutDone -> listOf(flameCore, bladeSteel)
                            else -> listOf(Color.White, bladeSteel)
                        },
                        startY = rightHand.y - swordLen - 4.dp.toPx(),
                        endY = rightHand.y - 3.dp.toPx()
                    )
                )

                // Bright spine highlight
                drawLine(
                    color = Color.White.copy(alpha = if (hasQi) 0.92f else 0.7f),
                    start = Offset(rightHand.x, rightHand.y - 5.dp.toPx()),
                    end = Offset(rightHand.x, rightHand.y - swordLen + 2.dp.toPx()),
                    strokeWidth = 1.2.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Stage 8 Thiên Tử Kiếm: Radiant celestial rays from blade tip
                if (stageIndex >= 8) {
                    val tip = Offset(rightHand.x, rightHand.y - swordLen - 4.dp.toPx())
                    val rayLen = (if (isWorkoutDone) 12.dp.toPx() else 9.dp.toPx()) * pulse
                    for (r in 0 until 6) {
                        val a = (r * 60.0) * PI / 180.0
                        drawLine(
                            color = flameCore.copy(alpha = 0.85f * pulse),
                            start = tip,
                            end = Offset(
                                tip.x + (cos(a) * rayLen).toFloat(),
                                tip.y + (sin(a) * rayLen).toFloat()
                            ),
                            strokeWidth = 1.4.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                // Compact East Asian Cloud/Diamond Guard (Hộ thủ kiểu Á Đông — NOT a wide cross!)
                val guardColor = if (stageIndex >= 7) brightGold else bronzeGold
                path.reset()
                path.moveTo(rightHand.x, rightHand.y - 6.dp.toPx())
                path.lineTo(rightHand.x + 6.dp.toPx(), rightHand.y - 3.dp.toPx())
                path.lineTo(rightHand.x, rightHand.y)
                path.lineTo(rightHand.x - 6.dp.toPx(), rightHand.y - 3.dp.toPx())
                path.close()
                drawPath(path, color = guardColor)

                // Wrapped hilt & pommel with red silk sword tassel (Kiếm tuệ)
                drawLine(
                    color = armorDark,
                    start = Offset(rightHand.x, rightHand.y),
                    end = Offset(rightHand.x, rightHand.y + 7.dp.toPx()),
                    strokeWidth = 2.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = guardColor,
                    radius = 2.2.dp.toPx(),
                    center = Offset(rightHand.x, rightHand.y + 8.dp.toPx())
                )
                drawLine(
                    color = if (stageIndex >= 8) brightGold else crimsonPrimary,
                    start = Offset(rightHand.x, rightHand.y + 9.dp.toPx()),
                    end = Offset(rightHand.x - 5.dp.toPx() + windWave * 0.35f, rightHand.y + 18.dp.toPx()),
                    strokeWidth = 2.0.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }

    // ==================== 9. HEAD & 9-STAGE EAST ASIAN HEADGEAR ====================
    val headR = 8.0.dp.toPx()
    drawCircle(color = armorDark, radius = headR, center = Offset(cx, headY))

    when (stageIndex) {
        0 -> {
            // Dân Binh: Red headband + fluttering cloth ribbons
            drawLine(
                color = crimsonPrimary,
                start = Offset(cx - headR, headY - 2.5.dp.toPx()),
                end = Offset(cx + headR, headY - 2.5.dp.toPx()),
                strokeWidth = 3.2.dp.toPx(),
                cap = StrokeCap.Round
            )
            path.reset()
            path.moveTo(cx - headR + 1.dp.toPx(), headY - 2.5.dp.toPx())
            path.quadraticTo(
                cx - headR - 8.dp.toPx(), headY - 3.dp.toPx() + windWave * 0.35f,
                cx - headR - 14.dp.toPx(), headY + 2.dp.toPx() + windWave * 0.5f
            )
            drawPath(path, color = crimsonPrimary, style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))
        }
        1 -> {
            // Bộ Binh: Conical East Asian Iron Hat (Nón sắt phương Đông / Đẩu lạp sắt)
            path.reset()
            path.moveTo(cx, headY - headR - 7.dp.toPx())
            path.lineTo(cx + headR + 6.dp.toPx(), headY - 1.dp.toPx())
            path.lineTo(cx - headR - 6.dp.toPx(), headY - 1.dp.toPx())
            path.close()
            drawPath(path, color = armorSteel)
            drawPath(path, color = bronzeGold, style = Stroke(width = 1.4.dp.toPx(), join = StrokeJoin.Round))
            drawCircle(color = bronzeGold, radius = 1.8.dp.toPx(), center = Offset(cx, headY - headR - 7.dp.toPx()))
        }
        2 -> {
            // Tiên Phong: Sleek iron skullcap with red topknot band
            drawArc(
                color = armorSteel,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - headR - 1.5.dp.toPx(), headY - headR - 1.5.dp.toPx()),
                size = Size((headR + 1.5.dp.toPx()) * 2f, (headR + 1.5.dp.toPx()) * 2f)
            )
            drawLine(
                color = crimsonPrimary,
                start = Offset(cx - headR - 1.5.dp.toPx(), headY - 1.dp.toPx()),
                end = Offset(cx + headR + 1.5.dp.toPx(), headY - 1.dp.toPx()),
                strokeWidth = 2.2.dp.toPx()
            )
            // Short red plume
            drawLine(
                color = crimsonPrimary,
                start = Offset(cx, headY - headR - 2.dp.toPx()),
                end = Offset(cx - 8.dp.toPx() + windWave * 0.25f, headY - headR - 8.dp.toPx()),
                strokeWidth = 2.8.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        3, 4 -> {
            // Hiệu Úy (3) & Tướng Quân (4): East Asian War Helmet (Mũ trụ chỏm lông đỏ) with neck-flap silhouette
            drawOrientalWarHelm(
                cx = cx,
                headY = headY,
                headR = headR,
                helmColor = armorSteel,
                trimColor = bronzeGold,
                plumeColor = crimsonPrimary,
                windWave = windWave,
                hasSpire = stageIndex == 4,
                path = path
            )
        }
        5, 6 -> {
            // Đại Tướng (5) & Nguyên Soái (6): Gilded Gold War Helm with tall crimson crest + glowing eyes
            drawOrientalWarHelm(
                cx = cx,
                headY = headY,
                headR = headR,
                helmColor = if (stageIndex == 5) brightGold else bronzeGold,
                trimColor = brightGold,
                plumeColor = crimsonPrimary,
                windWave = windWave,
                hasSpire = true,
                path = path
            )
            drawLine(
                color = flameCore,
                start = Offset(cx - 4.2.dp.toPx(), headY + 0.5.dp.toPx()),
                end = Offset(cx - 1.2.dp.toPx(), headY + 0.5.dp.toPx()),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = flameCore,
                start = Offset(cx + 1.2.dp.toPx(), headY + 0.5.dp.toPx()),
                end = Offset(cx + 4.2.dp.toPx(), headY + 0.5.dp.toPx()),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        7 -> {
            // Thân Vương (Royal Prince): Ornate Golden Hairpin Crown (Kim Quan) + flowing crimson ribbons
            path.reset()
            path.moveTo(cx - 6.dp.toPx(), headY - headR + 1.dp.toPx())
            path.lineTo(cx - 7.5.dp.toPx(), headY - headR - 9.dp.toPx())
            path.lineTo(cx, headY - headR - 13.dp.toPx())
            path.lineTo(cx + 7.5.dp.toPx(), headY - headR - 9.dp.toPx())
            path.lineTo(cx + 6.dp.toPx(), headY - headR + 1.dp.toPx())
            path.close()
            drawPath(path, color = brightGold)
            // Horizontal golden hairpin (trâm cài) + jade centerpiece
            drawLine(
                color = brightGold,
                start = Offset(cx - 12.dp.toPx(), headY - headR - 5.dp.toPx()),
                end = Offset(cx + 12.dp.toPx(), headY - headR - 5.dp.toPx()),
                strokeWidth = 2.0.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(color = jadeColor, radius = 2.4.dp.toPx(), center = Offset(cx, headY - headR - 5.dp.toPx()))
            // Flowing royal red ribbons
            path.reset()
            path.moveTo(cx - 6.dp.toPx(), headY - headR)
            path.quadraticTo(cx - 14.dp.toPx(), headY - headR + 4.dp.toPx() + windWave * 0.35f, cx - 20.dp.toPx(), headY + 4.dp.toPx() + windWave * 0.5f)
            drawPath(path, color = crimsonPrimary, style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))
            // Luminous eyes
            drawLine(color = flameCore, start = Offset(cx - 4.5.dp.toPx(), headY), end = Offset(cx - 1.2.dp.toPx(), headY), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
            drawLine(color = flameCore, start = Offset(cx + 1.2.dp.toPx(), headY), end = Offset(cx + 4.5.dp.toPx(), headY), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
        }
        else -> {
            // Hoàng Đế (365+ Emperor): Imperial Ping-tian Crown (Mũ Bình Thiên) with hanging pearl/jade bead strands!
            val boardY = headY - headR - 7.dp.toPx()
            val boardHalfW = 14.dp.toPx()
            // Crown cap under board
            drawRoundRect(
                color = crimsonDeep,
                topLeft = Offset(cx - 7.dp.toPx(), boardY + 2.dp.toPx()),
                size = Size(14.dp.toPx(), 7.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
            // Flat imperial mortarboard top (Bình thiên)
            drawRoundRect(
                color = armorDark,
                topLeft = Offset(cx - boardHalfW, boardY - 2.dp.toPx()),
                size = Size(boardHalfW * 2f, 4.2.dp.toPx()),
                cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
            )
            drawLine(
                color = brightGold,
                start = Offset(cx - boardHalfW, boardY),
                end = Offset(cx + boardHalfW, boardY),
                strokeWidth = 2.2.dp.toPx(),
                cap = StrokeCap.Round
            )
            // Hanging Imperial Jade & Gold Bead Curtain (Chuỗi ngọc Miện lưu)
            val strandXs = floatArrayOf(-11f, -6.5f, -2.2f, 2.2f, 6.5f, 11f)
            for (sxOff in strandXs) {
                val sx = cx + sxOff.dp.toPx()
                drawLine(
                    color = brightGold.copy(alpha = 0.85f),
                    start = Offset(sx, boardY + 2.dp.toPx()),
                    end = Offset(sx, boardY + 11.dp.toPx()),
                    strokeWidth = 1.0.dp.toPx()
                )
                drawCircle(color = jadeColor, radius = 1.3.dp.toPx(), center = Offset(sx, boardY + 6.5.dp.toPx()))
                drawCircle(color = brightGold, radius = 1.4.dp.toPx(), center = Offset(sx, boardY + 11.dp.toPx()))
            }
            // Radiant Imperial eyes
            drawLine(color = Color.White, start = Offset(cx - 4.5.dp.toPx(), headY + 1.dp.toPx()), end = Offset(cx - 1.2.dp.toPx(), headY + 1.dp.toPx()), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
            drawLine(color = Color.White, start = Offset(cx + 1.2.dp.toPx(), headY + 1.dp.toPx()), end = Offset(cx + 4.5.dp.toPx(), headY + 1.dp.toPx()), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawOrientalWarHelm(
    cx: Float,
    headY: Float,
    headR: Float,
    helmColor: Color,
    trimColor: Color,
    plumeColor: Color,
    windWave: Float,
    hasSpire: Boolean,
    path: Path
) {
    // Domed East Asian helmet with flared neck/ear guards
    path.reset()
    path.moveTo(cx - headR - 3.dp.toPx(), headY + 4.dp.toPx())
    path.lineTo(cx - headR - 1.dp.toPx(), headY - 3.dp.toPx())
    path.quadraticTo(cx, headY - headR - 9.dp.toPx(), cx + headR + 1.dp.toPx(), headY - 3.dp.toPx())
    path.lineTo(cx + headR + 3.dp.toPx(), headY + 4.dp.toPx())
    path.lineTo(cx + headR - 1.dp.toPx(), headY + 2.dp.toPx())
    path.lineTo(cx + headR - 1.dp.toPx(), headY - 2.dp.toPx())
    path.lineTo(cx - headR + 1.dp.toPx(), headY - 2.dp.toPx())
    path.lineTo(cx - headR + 1.dp.toPx(), headY + 2.dp.toPx())
    path.close()
    drawPath(path, color = helmColor)
    drawPath(path, color = trimColor, style = Stroke(width = 1.3.dp.toPx(), join = StrokeJoin.Round))

    // Gold brow band
    drawLine(
        color = trimColor,
        start = Offset(cx - headR - 1.dp.toPx(), headY - 2.dp.toPx()),
        end = Offset(cx + headR + 1.dp.toPx(), headY - 2.dp.toPx()),
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round
    )

    // Helmet spire finial + flowing red horsehair tassel plume (Chỏm lông đỏ)
    val apexY = headY - headR - (if (hasSpire) 10.dp.toPx() else 6.dp.toPx())
    if (hasSpire) {
        drawLine(
            color = trimColor,
            start = Offset(cx, headY - headR - 3.dp.toPx()),
            end = Offset(cx, apexY),
            strokeWidth = 2.2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
    path.reset()
    path.moveTo(cx, apexY)
    path.quadraticTo(
        cx - 10.dp.toPx(), apexY - 6.dp.toPx() + windWave * 0.3f,
        cx - 18.dp.toPx(), apexY + 6.dp.toPx() + windWave * 0.5f
    )
    drawPath(path, color = plumeColor, style = Stroke(width = 3.8.dp.toPx(), cap = StrokeCap.Round))
    drawCircle(color = trimColor, radius = 2.dp.toPx(), center = Offset(cx, apexY))
}

private fun DrawScope.drawBackOrientalBanner(
    poleStart: Offset,
    poleEnd: Offset,
    flagWidth: Float,
    flagHeight: Float,
    flipLeft: Boolean,
    waveRad: Float,
    poleColor: Color,
    flagColor: Color,
    trimColor: Color,
    path: Path
) {
    drawLine(
        color = poleColor,
        start = poleStart,
        end = poleEnd,
        strokeWidth = 2.8.dp.toPx(),
        cap = StrokeCap.Round
    )
    // Spear finial tip
    path.reset()
    path.moveTo(poleEnd.x, poleEnd.y - 6.dp.toPx())
    path.lineTo(poleEnd.x + 2.5.dp.toPx(), poleEnd.y + 1.dp.toPx())
    path.lineTo(poleEnd.x - 2.5.dp.toPx(), poleEnd.y + 1.dp.toPx())
    path.close()
    drawPath(path, color = trimColor)

    val dir = if (flipLeft) -1f else 1f
    val topY = poleEnd.y + 3.dp.toPx()
    val botY = topY + flagHeight
    val edgeX = poleEnd.x + dir * flagWidth
    val wave = sin(waveRad) * 3.dp.toPx()
    val teeth = 4
    val stepY = flagHeight / teeth

    path.reset()
    path.moveTo(poleEnd.x, topY)
    path.lineTo(edgeX, topY + wave * 0.5f)
    for (t in 0 until teeth) {
        val yMid = topY + stepY * (t + 0.5f)
        val yNext = topY + stepY * (t + 1f)
        val wOff = sin(waveRad + t * 0.8f) * 2.5.dp.toPx()
        path.lineTo(edgeX + dir * 3.5.dp.toPx(), yMid + wOff)
        path.lineTo(edgeX - dir * 1.dp.toPx(), yNext + wOff * 0.8f)
    }
    path.lineTo(poleEnd.x, botY)
    path.close()
    drawPath(path, color = flagColor)
    drawPath(path, color = trimColor, style = Stroke(width = 1.3.dp.toPx(), join = StrokeJoin.Round))
}
