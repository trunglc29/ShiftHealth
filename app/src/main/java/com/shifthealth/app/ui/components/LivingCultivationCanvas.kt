package com.shifthealth.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import com.shifthealth.app.ui.theme.LocalGardenColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 5-Layer RTOC Cultivation Scene ("Thanh Vân" Light / "Tinh Hà" Dark)
 * rendered purely via Jetpack Compose Canvas.
 *
 * Strictly honors RTOC "live this single life fully" aesthetics:
 * - Ethereal Tu Di Sơn cloud peaks & classical stone pavilion
 * - Mossy azure stone terrace with glowing Star-Constellation Array (Văn Trận Tinh Tú)
 * - 9 visual cultivator progression tiers (Martial/Heart Dao & 17 Immortal Dao realms)
 *   featuring Sword Qi -> Kiếm Ti -> Cương Cầu -> Twin/Triple Blades -> Udumbara Lotus (Hoa Ưu Đàm Ba La)
 * - ZERO regression wheels, alchemy furnaces, or horsetail whisks
 * - Daily goal feedback (sleep + home workout) illuminates the spirit-qi ring & 4 star runes
 * - Mind disturbance ("Tâm Ma Quấy Nhiễu") shows soft warning mist when streak reset or sleep poor
 * - Single lightweight InfiniteTransition only when [animationsEnabled] is true.
 */
@Composable
fun LivingCultivationCanvas(
    visualTier: Int,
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
    val isResumed = rememberIsAppResumed()
    val shouldAnimate = animationsEnabled && isResumed
    val safeTier = visualTier.coerceIn(0, 8)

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

    val slowPhase: Float
    val swayRad: Float
    if (shouldAnimate) {
        val transition = rememberInfiniteTransition(label = "living_cultivation_transition")
        val animatedSlow by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "cult_slow_phase"
        )
        val animatedSway by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "cult_sway_rad"
        )
        slowPhase = animatedSlow
        swayRad = animatedSway
    } else {
        slowPhase = 0.25f
        swayRad = 0.65f
    }

    val mountainPath = remember { Path() }
    val pavilionPath = remember { Path() }
    val figurePath = remember { Path() }

    // RTOC Dual Palette (ZERO blue/cyan): Thanh Vân Ngọc Giản (Light) vs Tử Khí Tu Di (Dark)
    val skyTop = if (isDark) Color(0xFF281D31) else Color(0xFFF7F1E1)
    val skyBottom = if (isDark) Color(0xFF3E293B) else Color(0xFFE8F2E8)

    val farPeakColor = if (isDark) Color(0xFF34243D) else Color(0xFFCDE0D3)
    val midPeakColor = if (isDark) Color(0xFF2A1D33) else Color(0xFFA7C8B7)
    val mistColor = if (isDark) Color(0xFF53395A) else Color(0xFFFAF6EC)

    val stoneTop = if (isDark) Color(0xFF3D2E48) else Color(0xFF6B8F7E)
    val stoneMid = if (isDark) Color(0xFF2E2238) else Color(0xFF507263)
    val stoneDeep = if (isDark) Color(0xFF211828) else Color(0xFF3A5649)
    val mossColor = if (isDark) Color(0xFF477A62) else Color(0xFF4E9876)

    val qiPrimary = if (isDark) Color(0xFF66B58B) else Color(0xFF2C7A5B)
    val qiGlow = if (isDark) Color(0xFF8CD6AE) else Color(0xFF5EC28E)
    val goldAccent = if (isDark) Color(0xFFD6A85C) else Color(0xFFC68B2C)
    val spiritViolet = if (isDark) Color(0xFFB984C4) else Color(0xFF8A568C)
    val robeMain = if (isDark) Color(0xFF3A2847) else Color(0xFF2B5B4A)
    val robeInner = if (isDark) Color(0xFFF2EDE6) else Color(0xFFFAF6EC)
    val bladeLight = if (isDark) Color(0xFFFFF4DC) else Color(0xFFF5FAF4)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pulse = 0.80f + 0.20f * sin(swayRad)

        // ============================================================
        // LAYER 1: CELESTIAL SKY (TINH HÀ STAR-RIVER OR THANH VÂN DAWN)
        // ============================================================
        drawRect(
            brush = Brush.verticalGradient(listOf(skyTop, skyBottom)),
            size = size
        )

        if (isDark) {
            // Diagonal Tử Khí Tu Di (Purple Mist & Gold Starlight) veil — ZERO blue/cyan
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFFB984C4).copy(alpha = 0.16f),
                        Color(0xFFD6A85C).copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    start = Offset(0f, h * 0.42f),
                    end = Offset(w, h * 0.08f)
                ),
                start = Offset(0f, h * 0.42f),
                end = Offset(w, h * 0.08f),
                strokeWidth = h * 0.22f
            )

            // Warm Golden-Jade Crescent Moon (Trăng Tử Khí Tu Di)
            val moonCenter = Offset(w * 0.80f, h * 0.21f)
            val moonR = (if (compact) 11.dp else 16.dp).toPx()
            val moonGlowAlpha = if (isLatestSleepGood) 0.42f else 0.28f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFEFC8).copy(alpha = moonGlowAlpha * pulse),
                        Color(0xFFD6A85C).copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = moonCenter,
                    radius = moonR * 3.2f
                ),
                radius = moonR * 3.2f,
                center = moonCenter
            )
            drawCircle(color = Color(0xFFFFF6DF), radius = moonR, center = moonCenter)
            drawCircle(
                color = skyTop.copy(alpha = 0.94f),
                radius = moonR * 0.84f,
                center = Offset(moonCenter.x + moonR * 0.44f, moonCenter.y - moonR * 0.16f)
            )

            // Twinkling warm gold-jade stars
            val starCoords = listOf(
                Triple(0.12f, 0.14f, 0.0f),
                Triple(0.24f, 0.24f, 1.1f),
                Triple(0.36f, 0.12f, 2.0f),
                Triple(0.49f, 0.20f, 0.7f),
                Triple(0.62f, 0.13f, 2.6f),
                Triple(0.71f, 0.27f, 1.7f),
                Triple(0.89f, 0.31f, 0.4f),
                Triple(0.18f, 0.36f, 2.9f)
            )
            for ((fx, fy, offset) in starCoords) {
                val tw = 0.42f + 0.58f * ((sin(swayRad + offset) + 1f) * 0.5f)
                val pos = Offset(w * fx, h * fy)
                drawCircle(color = Color(0xFFFBE7C0).copy(alpha = tw * 0.85f), radius = 1.4.dp.toPx(), center = pos)
            }
        } else {
            // Luminous Thanh Vân Ngọc Giản dawn sun + serene clouds
            val sunCenter = Offset(w * 0.80f, h * 0.20f)
            val sunR = (if (compact) 14.dp else 20.dp).toPx()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFF3D1).copy(alpha = if (isLatestSleepGood) 0.78f else 0.56f),
                        Color(0xFFDCF0E6).copy(alpha = 0.28f),
                        Color.Transparent
                    ),
                    center = sunCenter,
                    radius = sunR * 3.0f
                ),
                radius = sunR * 3.0f,
                center = sunCenter
            )
            drawCircle(color = Color(0xFFFFFAF0), radius = sunR * 0.72f, center = sunCenter)

            val cloud1X = ((w * 0.28f + slowPhase * w * 0.9f) % (w * 1.35f)) - w * 0.18f
            drawCultivationCloud(Offset(cloud1X, h * 0.20f), if (compact) 0.65f else 0.95f, Color.White.copy(alpha = 0.68f))
            if (!compact) {
                val cloud2X = ((w * 0.72f + slowPhase * w * 0.65f) % (w * 1.35f)) - w * 0.18f
                drawCultivationCloud(Offset(cloud2X, h * 0.30f), 0.78f, Color.White.copy(alpha = 0.55f))
            }
        }

        // ============================================================
        // LAYER 2: TU DI SƠN ETHEREAL PEAKS & CLASSICAL STONE PAVILION
        // ============================================================
        mountainPath.reset()
        mountainPath.moveTo(0f, h * 0.68f)
        mountainPath.lineTo(w * 0.12f, h * 0.44f)
        mountainPath.lineTo(w * 0.24f, h * 0.57f)
        mountainPath.lineTo(w * 0.39f, h * 0.38f)
        mountainPath.lineTo(w * 0.54f, h * 0.56f)
        mountainPath.lineTo(w * 0.72f, h * 0.41f)
        mountainPath.lineTo(w * 0.87f, h * 0.53f)
        mountainPath.lineTo(w, h * 0.46f)
        mountainPath.lineTo(w, h)
        mountainPath.lineTo(0f, h)
        mountainPath.close()
        drawPath(mountainPath, color = farPeakColor)

        // Valley mist band separating distant Tu Di Sơn peaks
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, mistColor.copy(alpha = if (isDark) 0.36f else 0.52f), Color.Transparent),
                startY = h * 0.46f,
                endY = h * 0.72f
            ),
            topLeft = Offset(0f, h * 0.46f),
            size = Size(w, h * 0.26f)
        )

        mountainPath.reset()
        mountainPath.moveTo(0f, h * 0.74f)
        mountainPath.lineTo(w * 0.17f, h * 0.59f)
        mountainPath.lineTo(w * 0.32f, h * 0.68f)
        mountainPath.lineTo(w * 0.50f, h * 0.64f)
        mountainPath.lineTo(w * 0.68f, h * 0.69f)
        mountainPath.lineTo(w * 0.84f, h * 0.56f)
        mountainPath.lineTo(w, h * 0.65f)
        mountainPath.lineTo(w, h)
        mountainPath.lineTo(0f, h)
        mountainPath.close()
        drawPath(mountainPath, color = midPeakColor)

        // Classical Stone Pavilion (Đình đá cổ trang) perched on the flank ridge
        if (!compact) {
            drawStonePavilion(
                baseCenter = Offset(w * 0.84f, h * 0.565f),
                scaleFactor = 1.0f,
                roofColor = if (isDark) Color(0xFF473554) else Color(0xFF3E695A),
                pillarColor = if (isDark) Color(0xFFD4C5DC) else Color(0xFFF2F5EE),
                accentGold = goldAccent,
                path = pavilionPath
            )
        } else {
            drawStonePavilion(
                baseCenter = Offset(w * 0.83f, h * 0.57f),
                scaleFactor = 0.68f,
                roofColor = if (isDark) Color(0xFF473554) else Color(0xFF3E695A),
                pillarColor = if (isDark) Color(0xFFD4C5DC) else Color(0xFFF2F5EE),
                accentGold = goldAccent,
                path = pavilionPath
            )
        }

        // ============================================================
        // LAYER 3: MOSSY AZURE STONE TERRACE & STAR-VEIN ARRAY
        // ============================================================
        val groundY = h * 0.78f
        mountainPath.reset()
        mountainPath.moveTo(0f, h * 0.80f)
        mountainPath.lineTo(w * 0.14f, h * 0.77f)
        mountainPath.lineTo(w * 0.30f, h * 0.785f)
        mountainPath.lineTo(w * 0.44f, h * 0.775f)
        mountainPath.lineTo(w * 0.56f, h * 0.775f)
        mountainPath.lineTo(w * 0.70f, h * 0.785f)
        mountainPath.lineTo(w * 0.86f, h * 0.77f)
        mountainPath.lineTo(w, h * 0.80f)
        mountainPath.lineTo(w, h)
        mountainPath.lineTo(0f, h)
        mountainPath.close()
        drawPath(
            path = mountainPath,
            brush = Brush.verticalGradient(
                colors = listOf(stoneTop, stoneMid, stoneDeep),
                startY = h * 0.76f,
                endY = h
            )
        )

        // Subtle jade moss touches on stone ledges
        drawLine(
            color = mossColor.copy(alpha = 0.65f),
            start = Offset(w * 0.14f, h * 0.772f),
            end = Offset(w * 0.28f, h * 0.784f),
            strokeWidth = 2.4.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = mossColor.copy(alpha = 0.65f),
            start = Offset(w * 0.72f, h * 0.784f),
            end = Offset(w * 0.86f, h * 0.772f),
            strokeWidth = 2.4.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Engraved Star-Constellation Array (Văn Trận Tinh Tú) on terrace
        val cx = w * 0.50f
        val arrayAlpha = (0.24f + vitalityRatio * 0.34f) * pulse
        val arrayRx = w * (if (compact) 0.30f else 0.24f)
        val arrayRy = h * 0.055f
        drawOval(
            color = qiGlow.copy(alpha = arrayAlpha),
            topLeft = Offset(cx - arrayRx, groundY - arrayRy * 0.3f),
            size = Size(arrayRx * 2f, arrayRy * 2f),
            style = Stroke(width = 1.4.dp.toPx())
        )
        drawOval(
            color = goldAccent.copy(alpha = arrayAlpha * 0.8f),
            topLeft = Offset(cx - arrayRx * 0.72f, groundY - arrayRy * 0.1f),
            size = Size(arrayRx * 1.44f, arrayRy * 1.45f),
            style = Stroke(width = 1.0.dp.toPx())
        )

        // 4 Star Runes around the stone terrace that illuminate with daily sleep + workout goals
        val runeOffsets = if (compact) {
            listOf(
                Offset(w * 0.16f, groundY + h * 0.04f),
                Offset(w * 0.84f, groundY + h * 0.04f),
                Offset(w * 0.27f, groundY + h * 0.10f),
                Offset(w * 0.73f, groundY + h * 0.10f)
            )
        } else {
            listOf(
                Offset(w * 0.16f, groundY + h * 0.03f),
                Offset(w * 0.84f, groundY + h * 0.03f),
                Offset(w * 0.29f, groundY + h * 0.09f),
                Offset(w * 0.71f, groundY + h * 0.09f)
            )
        }
        runeOffsets.forEachIndexed { idx, pos ->
            val lit = idx < litRunesCount
            val rColor = if (lit) goldAccent else stoneDeep.copy(alpha = 0.7f)
            if (lit) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(goldAccent.copy(alpha = 0.45f * pulse), Color.Transparent),
                        center = pos,
                        radius = 12.dp.toPx()
                    ),
                    radius = 12.dp.toPx(),
                    center = pos
                )
            }
            drawFourPointStar(
                center = pos,
                radius = (if (lit) 5.2.dp else 3.6.dp).toPx(),
                color = rColor.copy(alpha = if (lit) 0.95f else 0.45f),
                path = figurePath
            )
        }

        // Mind Disturbance ("Tâm Ma Quấy Nhiễu") soft mist warning around stone edge
        if (isMindDisturbed) {
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFD95F02).copy(alpha = 0.24f * pulse),
                        spiritViolet.copy(alpha = 0.16f * pulse),
                        Color.Transparent
                    ),
                    center = Offset(cx, groundY + h * 0.02f),
                    radius = w * 0.40f
                ),
                topLeft = Offset(cx - w * 0.36f, groundY - h * 0.06f),
                size = Size(w * 0.72f, h * 0.18f)
            )
        }

        // ============================================================
        // LAYER 4: RTOC CULTIVATOR & REALM PROGRESSION (TIERS 0..8)
        // ============================================================
        val figureScale = if (compact) {
            (minOf(w / 172.dp.toPx(), h / 168.dp.toPx())).coerceIn(0.68f, 0.94f)
        } else {
            (h / 215.dp.toPx()).coerceIn(0.88f, 1.15f)
        }

        scale(scale = figureScale, pivot = Offset(cx, groundY)) {
            val windWave = sin(swayRad) * 5.dp.toPx()
            val feetY = groundY + 1.dp.toPx()
            val waistY = feetY - 40.dp.toPx()
            val shoulderY = feetY - 72.dp.toPx()
            val headY = feetY - 87.dp.toPx()
            val headR = 9.5.dp.toPx()

            // Outer Spirit-Qi Ring (brightens with sleep + workout vitality)
            if (safeTier >= 2 || vitalityRatio >= 0.45f) {
                val auraR = (38f + safeTier * 4.5f).dp.toPx()
                val auraAlpha = (0.14f + vitalityRatio * 0.22f + safeTier * 0.02f).coerceAtMost(0.45f) * pulse
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            qiGlow.copy(alpha = auraAlpha),
                            spiritViolet.copy(alpha = auraAlpha * 0.45f),
                            Color.Transparent
                        ),
                        center = Offset(cx, shoulderY + 10.dp.toPx()),
                        radius = auraR
                    ),
                    radius = auraR,
                    center = Offset(cx, shoulderY + 10.dp.toPx())
                )
            }

            // Tier 7–8: Ethereal Udumbara Lotus (Hoa Ưu Đàm Ba La) behind cultivator
            if (safeTier >= 7) {
                drawUdumbaraLotusAura(
                    center = Offset(cx, shoulderY + 6.dp.toPx()),
                    radius = (if (safeTier >= 8) 46.dp else 38.dp).toPx(),
                    petalColor = if (isDark) Color(0xFFFFF4DC) else Color(0xFFFFFFFF),
                    goldRim = goldAccent,
                    pulse = pulse,
                    path = figurePath
                )
            }

            // Tier 5+: Hovering Spirit-Qi Swords behind shoulders (pure RTOC Sword Dao)
            if (safeTier >= 5) {
                val bladeCount = if (safeTier >= 6) 3 else 2
                val floatY = sin(swayRad) * 3.dp.toPx()
                val angles = if (bladeCount == 3) listOf(-24f, 0f, 24f) else listOf(-20f, 20f)
                val xOffsets = if (bladeCount == 3) listOf(-30f, 0f, 30f) else listOf(-26f, 26f)
                angles.forEachIndexed { idx, deg ->
                    val bx = cx + xOffsets[idx].dp.toPx()
                    val by = shoulderY - (if (deg == 0f) 20.dp else 8.dp).toPx() + floatY * (if (idx % 2 == 0) 1f else -1f)
                    drawFloatingSpiritSword(
                        center = Offset(bx, by),
                        length = (if (deg == 0f) 40.dp else 34.dp).toPx(),
                        angleDeg = deg,
                        bladeColor = bladeLight,
                        glowColor = if (safeTier >= 8) goldAccent else qiGlow,
                        hiltColor = goldAccent,
                        path = figurePath
                    )
                }
            }

            // Flowing Daoist-Scholar Robe Silhouette
            figurePath.reset()
            figurePath.moveTo(cx - 14.dp.toPx(), shoulderY)
            figurePath.lineTo(cx + 14.dp.toPx(), shoulderY)
            figurePath.quadraticTo(cx + 22.dp.toPx(), waistY + 8.dp.toPx(), cx + 26.dp.toPx() + windWave * 0.45f, feetY)
            figurePath.lineTo(cx - 24.dp.toPx() + windWave * 0.25f, feetY)
            figurePath.quadraticTo(cx - 20.dp.toPx(), waistY + 8.dp.toPx(), cx - 14.dp.toPx(), shoulderY)
            figurePath.close()
            drawPath(figurePath, color = robeMain)

            // Crossed inner collar lapel (V-lapel classical Dao robe)
            figurePath.reset()
            figurePath.moveTo(cx - 8.dp.toPx(), shoulderY)
            figurePath.lineTo(cx + 1.dp.toPx(), shoulderY + 18.dp.toPx())
            figurePath.lineTo(cx + 9.dp.toPx(), shoulderY)
            figurePath.close()
            drawPath(figurePath, color = robeInner.copy(alpha = 0.90f))

            // Flowing wide sleeves
            figurePath.reset()
            figurePath.moveTo(cx - 14.dp.toPx(), shoulderY + 2.dp.toPx())
            figurePath.quadraticTo(cx - 28.dp.toPx(), shoulderY + 18.dp.toPx(), cx - 24.dp.toPx() + windWave * 0.5f, waistY + 12.dp.toPx())
            figurePath.lineTo(cx - 12.dp.toPx(), waistY + 4.dp.toPx())
            figurePath.close()
            drawPath(figurePath, color = robeMain.copy(alpha = 0.92f))

            // Waist sash & fluttering ribbon
            drawRoundRect(
                color = if (safeTier >= 4) goldAccent else qiPrimary,
                topLeft = Offset(cx - 13.dp.toPx(), waistY - 2.dp.toPx()),
                size = Size(26.dp.toPx(), 5.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
            figurePath.reset()
            figurePath.moveTo(cx - 3.dp.toPx(), waistY + 3.dp.toPx())
            figurePath.quadraticTo(
                cx - 9.dp.toPx() + windWave * 0.4f,
                waistY + 20.dp.toPx(),
                cx - 12.dp.toPx() + windWave * 0.9f,
                feetY - 2.dp.toPx()
            )
            drawPath(
                figurePath,
                color = if (safeTier >= 4) goldAccent else qiGlow,
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
            )

            // Right hand holding classical East Asian Dao Sword (Kiếm)
            val swordBase = Offset(cx + 18.dp.toPx(), waistY + 2.dp.toPx())
            val swordTip = Offset(cx + 38.dp.toPx(), shoulderY - 14.dp.toPx())
            if (isWorkoutDoneToday || safeTier >= 2) {
                drawLine(
                    color = (if (safeTier >= 7) goldAccent else qiGlow).copy(alpha = 0.45f * pulse),
                    start = swordBase,
                    end = swordTip,
                    strokeWidth = 6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            drawLine(
                color = bladeLight,
                start = swordBase,
                end = swordTip,
                strokeWidth = 2.4.dp.toPx(),
                cap = StrokeCap.Round
            )
            // Hilt & guard
            drawLine(
                color = goldAccent,
                start = Offset(swordBase.x - 4.dp.toPx(), swordBase.y - 3.dp.toPx()),
                end = Offset(swordBase.x + 4.dp.toPx(), swordBase.y + 3.dp.toPx()),
                strokeWidth = 2.4.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Tier 2+: Sword Qi Arc (Kiếm Khí / Kiếm Ti)
            if (safeTier in 2..4) {
                drawArc(
                    color = qiGlow.copy(alpha = 0.72f * pulse),
                    startAngle = -75f,
                    sweepAngle = 115f,
                    useCenter = false,
                    topLeft = Offset(cx - 8.dp.toPx(), shoulderY - 24.dp.toPx()),
                    size = Size(54.dp.toPx(), 54.dp.toPx()),
                    style = Stroke(width = (if (safeTier >= 3) 2.2.dp else 1.5.dp).toPx(), cap = StrokeCap.Round)
                )
            }
            // Tier 4+: Condensed Qi Orb (Cương Cầu) hovering near left hand
            if (safeTier >= 4) {
                val orbCenter = Offset(cx - 24.dp.toPx(), shoulderY + 12.dp.toPx() + sin(swayRad) * 2.dp.toPx())
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, qiGlow.copy(alpha = 0.85f), Color.Transparent),
                        center = orbCenter,
                        radius = 10.dp.toPx()
                    ),
                    radius = 10.dp.toPx(),
                    center = orbCenter
                )
            }

            // Head & classical East Asian topknot + Jade Hairpin / Jade Crown
            drawCircle(
                color = if (isDark) Color(0xFFE8D8C8) else Color(0xFFF2DFCD),
                radius = headR,
                center = Offset(cx, headY)
            )
            // Hair cap & topknot
            drawArc(
                color = Color(0xFF1A1D24),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - headR - 0.5.dp.toPx(), headY - headR - 1.dp.toPx()),
                size = Size((headR + 0.5.dp.toPx()) * 2f, headR * 2f)
            )
            drawCircle(
                color = Color(0xFF1A1D24),
                radius = 4.2.dp.toPx(),
                center = Offset(cx, headY - headR - 2.5.dp.toPx())
            )
            // Hairpin / Crown
            if (safeTier >= 6) {
                // Jade & Gold Crown (Ngọc Quan)
                drawRoundRect(
                    color = goldAccent,
                    topLeft = Offset(cx - 6.dp.toPx(), headY - headR - 7.dp.toPx()),
                    size = Size(12.dp.toPx(), 6.dp.toPx()),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )
                drawCircle(
                    color = qiGlow,
                    radius = 2.dp.toPx(),
                    center = Offset(cx, headY - headR - 4.dp.toPx())
                )
            } else {
                drawLine(
                    color = if (safeTier >= 3) goldAccent else qiGlow,
                    start = Offset(cx - 9.dp.toPx(), headY - headR - 3.dp.toPx()),
                    end = Offset(cx + 9.dp.toPx(), headY - headR - 3.dp.toPx()),
                    strokeWidth = 1.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            // Flowing hair ribbon
            figurePath.reset()
            figurePath.moveTo(cx - 5.dp.toPx(), headY - headR + 1.dp.toPx())
            figurePath.quadraticTo(
                cx - 14.dp.toPx(),
                headY + 4.dp.toPx() + windWave * 0.4f,
                cx - 20.dp.toPx() + windWave * 0.7f,
                shoulderY + 8.dp.toPx()
            )
            drawPath(
                figurePath,
                color = if (safeTier >= 5) goldAccent else qiPrimary,
                style = Stroke(width = 2.0.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // ============================================================
        // LAYER 5: AMBIENT SPIRIT MOTES / STARLIGHT PARTICLES
        // ============================================================
        val moteCount = if (compact) 7 else 11
        for (i in 0 until moteCount) {
            val seed = (i * 0.137f) % 1f
            val progress = (slowPhase + seed) % 1f
            val mx = w * (0.10f + ((i * 0.083f + 0.07f) % 0.82f)) +
                sin(progress * 2.0 * PI + i).toFloat() * 10.dp.toPx()
            val my = h * (0.84f - progress * 0.72f)
            val alpha = when {
                progress < 0.18f -> progress / 0.18f
                progress > 0.82f -> (1f - progress) / 0.18f
                else -> 1f
            } * (if (isDark) 0.78f else 0.58f)
            val moteColor = when {
                i % 3 == 0 -> goldAccent
                i % 3 == 1 -> qiGlow
                else -> spiritViolet
            }
            drawCircle(
                color = moteColor.copy(alpha = alpha * 0.35f),
                radius = 5.dp.toPx(),
                center = Offset(mx, my)
            )
            drawCircle(
                color = Color.White.copy(alpha = alpha * 0.9f),
                radius = 1.6.dp.toPx(),
                center = Offset(mx, my)
            )
        }
    }
}

private fun DrawScope.drawCultivationCloud(
    center: Offset,
    scale: Float,
    color: Color
) {
    val r = 12.dp.toPx() * scale
    drawCircle(color = color, radius = r, center = center)
    drawCircle(color = color, radius = r * 0.78f, center = Offset(center.x - r * 1.15f, center.y + r * 0.18f))
    drawCircle(color = color, radius = r * 0.82f, center = Offset(center.x + r * 1.15f, center.y + r * 0.15f))
    drawRoundRect(
        color = color,
        topLeft = Offset(center.x - r * 1.75f, center.y + r * 0.1f),
        size = Size(r * 3.5f, r * 0.88f),
        cornerRadius = CornerRadius(r * 0.44f, r * 0.44f)
    )
}

private fun DrawScope.drawStonePavilion(
    baseCenter: Offset,
    scaleFactor: Float,
    roofColor: Color,
    pillarColor: Color,
    accentGold: Color,
    path: Path
) {
    val s = scaleFactor * 1.dp.toPx()
    val baseY = baseCenter.y
    val cx = baseCenter.x

    // Stone plinth
    drawRect(
        color = roofColor.copy(alpha = 0.85f),
        topLeft = Offset(cx - 14f * s, baseY - 3f * s),
        size = Size(28f * s, 4f * s)
    )
    // Two slender stone pillars
    drawLine(
        color = pillarColor,
        start = Offset(cx - 8f * s, baseY - 3f * s),
        end = Offset(cx - 8f * s, baseY - 14f * s),
        strokeWidth = 2.0f * s
    )
    drawLine(
        color = pillarColor,
        start = Offset(cx + 8f * s, baseY - 3f * s),
        end = Offset(cx + 8f * s, baseY - 14f * s),
        strokeWidth = 2.0f * s
    )
    // Upturned curved pavilion roof
    path.reset()
    path.moveTo(cx - 18f * s, baseY - 14f * s)
    path.quadraticTo(cx - 8f * s, baseY - 17f * s, cx, baseY - 23f * s)
    path.quadraticTo(cx + 8f * s, baseY - 17f * s, cx + 18f * s, baseY - 14f * s)
    path.lineTo(cx + 12f * s, baseY - 12.5f * s)
    path.lineTo(cx - 12f * s, baseY - 12.5f * s)
    path.close()
    drawPath(path, color = roofColor)
    // Tiny gold finial bead
    drawCircle(color = accentGold, radius = 1.6f * s, center = Offset(cx, baseY - 24f * s))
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

private fun DrawScope.drawFloatingSpiritSword(
    center: Offset,
    length: Float,
    angleDeg: Float,
    bladeColor: Color,
    glowColor: Color,
    hiltColor: Color,
    path: Path
) {
    rotate(degrees = angleDeg, pivot = center) {
        val half = length * 0.5f
        val top = Offset(center.x, center.y - half)
        val bot = Offset(center.x, center.y + half * 0.65f)
        drawLine(
            color = glowColor.copy(alpha = 0.42f),
            start = top,
            end = bot,
            strokeWidth = 5.dp.toPx(),
            cap = StrokeCap.Round
        )
        path.reset()
        path.moveTo(top.x, top.y - 3.dp.toPx())
        path.lineTo(top.x + 2.dp.toPx(), top.y + 5.dp.toPx())
        path.lineTo(bot.x + 1.5.dp.toPx(), bot.y)
        path.lineTo(bot.x - 1.5.dp.toPx(), bot.y)
        path.lineTo(top.x - 2.dp.toPx(), top.y + 5.dp.toPx())
        path.close()
        drawPath(path, color = bladeColor)
        drawLine(
            color = hiltColor,
            start = Offset(bot.x - 4.5.dp.toPx(), bot.y),
            end = Offset(bot.x + 4.5.dp.toPx(), bot.y),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = hiltColor,
            start = bot,
            end = Offset(bot.x, bot.y + 6.dp.toPx()),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawUdumbaraLotusAura(
    center: Offset,
    radius: Float,
    petalColor: Color,
    goldRim: Color,
    pulse: Float,
    path: Path
) {
    val petalCount = 8
    for (i in 0 until petalCount) {
        val deg = i * 45f
        rotate(degrees = deg, pivot = center) {
            path.reset()
            path.moveTo(center.x, center.y - radius * 0.25f)
            path.quadraticTo(
                center.x - radius * 0.22f,
                center.y - radius * 0.70f,
                center.x,
                center.y - radius
            )
            path.quadraticTo(
                center.x + radius * 0.22f,
                center.y - radius * 0.70f,
                center.x,
                center.y - radius * 0.25f
            )
            path.close()
            drawPath(path, color = petalColor.copy(alpha = 0.20f * pulse))
            drawPath(path, color = goldRim.copy(alpha = 0.48f * pulse), style = Stroke(width = 1.dp.toPx()))
        }
    }
    drawCircle(
        color = goldRim.copy(alpha = 0.42f * pulse),
        radius = radius * 0.72f,
        center = center,
        style = Stroke(width = 1.2.dp.toPx())
    )
}

/**
 * Vector Jade Seal & Star-Constellation Icon (Ngọc Ấn / Tinh Tú)
 * for Top Bar Theme Switcher & Bottom Navigation Bar in CULTIVATION mode.
 */
@Composable
fun CultivationJadeSealIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val r = minOf(w, h) * 0.43f

        // Octagonal Jade Seal frame
        val oct = Path().apply {
            for (i in 0 until 8) {
                val angle = (i * 45.0 - 22.5) * PI / 180.0
                val x = cx + (cos(angle) * r).toFloat()
                val y = cy + (sin(angle) * r).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        drawPath(
            path = oct,
            color = tint,
            style = Stroke(width = (r * 0.19f).coerceAtLeast(1.5f), join = StrokeJoin.Round)
        )

        // Crisp 4-point Constellation Star inside
        val starPath = Path()
        drawFourPointStar(
            center = Offset(cx, cy),
            radius = r * 0.58f,
            color = tint,
            path = starPath
        )
    }
}

/**
 * Brand accent next to ShiftHealth title on Home Top Bar in CULTIVATION mode.
 */
@Composable
fun OverviewCultivationAccent(
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val gold = LocalGardenColors.current.gold
    val tertiary = MaterialTheme.colorScheme.tertiary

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
        // Jade peak silhouette
        val peak = Path().apply {
            moveTo(w * 0.16f, h * 0.74f)
            lineTo(w * 0.42f, h * 0.38f)
            lineTo(w * 0.58f, h * 0.56f)
            lineTo(w * 0.72f, h * 0.44f)
            lineTo(w * 0.86f, h * 0.74f)
            close()
        }
        drawPath(peak, color = primary)

        // Golden star crest above peak
        val starPath = Path()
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
 * Subtle mountain-cloud & star-rune watermark (alpha 0.075f) for Top Quote Card in CULTIVATION mode.
 */
@Composable
fun QuoteCultivationWatermark(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = 1.6.dp.toPx()
        val wmColor = color.copy(alpha = 0.075f)

        val peakPath = Path().apply {
            moveTo(w * 0.12f, h * 0.88f)
            lineTo(w * 0.42f, h * 0.44f)
            lineTo(w * 0.64f, h * 0.66f)
            lineTo(w * 0.82f, h * 0.38f)
            lineTo(w * 0.96f, h * 0.88f)
        }
        drawPath(
            path = peakPath,
            color = wmColor,
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        val cloudPath = Path().apply {
            moveTo(w * 0.18f, h * 0.72f)
            quadraticTo(w * 0.40f, h * 0.62f, w * 0.62f, h * 0.72f)
            quadraticTo(w * 0.76f, h * 0.78f, w * 0.90f, h * 0.70f)
        }
        drawPath(
            path = cloudPath,
            color = wmColor,
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )

        val starPath = Path()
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
