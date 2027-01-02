package com.shifthealth.app.ui.components

import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shifthealth.app.R
import com.shifthealth.app.domain.CultivationRealms
import com.shifthealth.app.domain.DisciplineMilestones
import com.shifthealth.app.model.CultivationTrackMode
import com.shifthealth.app.model.ThemeStyle
import com.shifthealth.app.ui.theme.LocalGardenColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class PlantGrowthStage(
    val stageIndex: Int,
    @StringRes val titleRes: Int,
    @StringRes val descRes: Int,
    val infiniteTierNumber: Int = 1,
    val extraStarCount: Int = 0
)

fun plantStageForDays(completeDays: Long): PlantGrowthStage {
    val tier = DisciplineMilestones.infiniteTierNumber(completeDays)
    val stars = DisciplineMilestones.infiniteExtraStars(completeDays)
    return when {
        completeDays <= 2L -> PlantGrowthStage(0, R.string.plant_stage_0_title, R.string.plant_stage_0_desc)
        completeDays <= 6L -> PlantGrowthStage(1, R.string.plant_stage_1_title, R.string.plant_stage_1_desc)
        completeDays <= 13L -> PlantGrowthStage(2, R.string.plant_stage_2_title, R.string.plant_stage_2_desc)
        completeDays <= 29L -> PlantGrowthStage(3, R.string.plant_stage_3_title, R.string.plant_stage_3_desc)
        completeDays <= 59L -> PlantGrowthStage(4, R.string.plant_stage_4_title, R.string.plant_stage_4_desc)
        completeDays <= 89L -> PlantGrowthStage(5, R.string.plant_stage_5_title, R.string.plant_stage_5_desc)
        completeDays <= 179L -> PlantGrowthStage(6, R.string.plant_stage_6_title, R.string.plant_stage_6_desc)
        completeDays <= 364L -> PlantGrowthStage(7, R.string.plant_stage_7_title, R.string.plant_stage_7_desc)
        else -> PlantGrowthStage(
            stageIndex = 8,
            titleRes = R.string.plant_stage_8_title,
            descRes = R.string.plant_stage_8_desc,
            infiniteTierNumber = tier,
            extraStarCount = stars
        )
    }
}

@Composable
fun formatStageDisplayTitle(stage: PlantGrowthStage, themeStyle: ThemeStyle): String {
    val base = stringResource(stage.titleRes)
    if (stage.infiniteTierNumber < 2) return base
    val tierFormatRes = when (themeStyle) {
        ThemeStyle.NATURE -> R.string.nature_infinite_tier_format
        ThemeStyle.WARRIOR, ThemeStyle.RTOC, ThemeStyle.CULTIVATION, ThemeStyle.FIRE -> R.string.warrior_infinite_tier_format
    }
    return stringResource(tierFormatRes, base, stage.infiniteTierNumber)
}

@Composable
fun formatStageDisplayTitle(stage: PlantGrowthStage, isWarrior: Boolean): String {
    return formatStageDisplayTitle(stage, if (isWarrior) ThemeStyle.WARRIOR else ThemeStyle.NATURE)
}

fun formatGoldenStarsSuffix(starCount: Int): String {
    if (starCount <= 0) return ""
    return if (starCount <= 5) {
        "\u2605".repeat(starCount)
    } else {
        "\u2605\u00D7$starCount"
    }
}

@Composable
fun DisciplineGardenCard(
    completeDays: Long,
    weeklyWorkoutsDone: Int = 0,
    weeklyWorkoutGoal: Int = 4,
    goodSleepStreak: Int = 0,
    totalGoodSleeps: Int = 0,
    totalWorkoutsDone: Int = 0,
    bestHistoricalCompleteDays: Long = 0L,
    isWorkoutDoneToday: Boolean = false,
    isLatestSleepGood: Boolean = false,
    isMindDisturbed: Boolean = false,
    cultivationTrackMode: CultivationTrackMode = CultivationTrackMode.MARTIAL_HEART,
    onSelectCultivationTrack: (CultivationTrackMode) -> Unit = {},
    animationsEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val gardenColors = LocalGardenColors.current
    val isDark = gardenColors.isDark
    val themeStyle = gardenColors.themeStyle

    val martialRealm = CultivationRealms.martialRealmForDays(completeDays)
    val healthPoints = CultivationRealms.computeHealthCultivationPoints(
        currentCompleteDays = completeDays,
        totalGoodSleeps = totalGoodSleeps,
        totalWorkoutsDone = totalWorkoutsDone,
        bestHistoricalCompleteDays = bestHistoricalCompleteDays
    )
    val immortalRealm = CultivationRealms.immortalRealmForPoints(healthPoints)

    val stageTitle: String
    val stageDesc: String
    val starsText: String
    val cultVisualTier: Int
    when (themeStyle) {
        ThemeStyle.RTOC, ThemeStyle.CULTIVATION -> {
            if (cultivationTrackMode == CultivationTrackMode.IMMORTAL_DAO) {
                val base = stringResource(immortalRealm.nameRes)
                val withQiStar = if (immortalRealm.qiStarLevel != null) {
                    stringResource(R.string.rtoc_qi_star_format, base, immortalRealm.qiStarLevel)
                } else {
                    base
                }
                stageTitle = if (immortalRealm.infiniteTierNumber >= 2) {
                    stringResource(R.string.warrior_infinite_tier_format, withQiStar, immortalRealm.infiniteTierNumber)
                } else {
                    withQiStar
                }
                stageDesc = stringResource(
                    R.string.rtoc_immortal_desc_format,
                    stringResource(immortalRealm.groupRes),
                    immortalRealm.currentPoints,
                    immortalRealm.nextTargetPoints
                )
                starsText = formatGoldenStarsSuffix(immortalRealm.extraStarCount)
                cultVisualTier = immortalRealm.visualTier
            } else {
                val base = stringResource(martialRealm.nameRes)
                stageTitle = if (martialRealm.infiniteTierNumber >= 2) {
                    stringResource(R.string.warrior_infinite_tier_format, base, martialRealm.infiniteTierNumber)
                } else {
                    base
                }
                stageDesc = "${stringResource(martialRealm.groupRes)} • ${stringResource(martialRealm.subNoteRes)}"
                starsText = formatGoldenStarsSuffix(martialRealm.extraStarCount)
                cultVisualTier = martialRealm.visualTier
            }
        }
        ThemeStyle.WARRIOR -> {
            val stage = warriorStageForDays(completeDays)
            stageTitle = formatStageDisplayTitle(stage, ThemeStyle.WARRIOR)
            stageDesc = stringResource(stage.descRes)
            starsText = formatGoldenStarsSuffix(stage.extraStarCount)
            cultVisualTier = stage.stageIndex
        }
        ThemeStyle.FIRE -> {
            val stage = fireStageForDays(completeDays)
            stageTitle = formatStageDisplayTitle(stage, ThemeStyle.FIRE)
            stageDesc = stringResource(stage.descRes)
            starsText = formatGoldenStarsSuffix(stage.extraStarCount)
            cultVisualTier = stage.stageIndex
        }
        ThemeStyle.NATURE -> {
            val stage = plantStageForDays(completeDays)
            stageTitle = formatStageDisplayTitle(stage, ThemeStyle.NATURE)
            stageDesc = stringResource(stage.descRes)
            starsText = formatGoldenStarsSuffix(stage.extraStarCount)
            cultVisualTier = stage.stageIndex
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(24.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = stageTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        if (starsText.isNotEmpty()) {
                            Text(
                                text = starsText,
                                style = MaterialTheme.typography.labelMedium,
                                color = gardenColors.gold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = stageDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = if (isDark) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    val tagRes = when (themeStyle) {
                        ThemeStyle.RTOC -> if (isDark) R.string.theme_rtoc_dark else R.string.theme_rtoc_light
                        ThemeStyle.CULTIVATION -> if (isDark) R.string.theme_cultivation_night_tag else R.string.theme_cultivation_day_tag
                        ThemeStyle.WARRIOR -> if (isDark) R.string.theme_warrior_night_tag else R.string.theme_warrior_day_tag
                        ThemeStyle.FIRE -> if (isDark) R.string.theme_fire_night_tag else R.string.theme_fire_day_tag
                        ThemeStyle.NATURE -> if (isDark) R.string.theme_garden_night_tag else R.string.theme_garden_day_tag
                    }
                    Text(
                        text = stringResource(tagRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDark) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            if (themeStyle.isAnyCultivation) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val martialSelected = cultivationTrackMode == CultivationTrackMode.MARTIAL_HEART
                    val immortalSelected = cultivationTrackMode == CultivationTrackMode.IMMORTAL_DAO
                    Surface(
                        color = if (martialSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (martialSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectCultivationTrack(CultivationTrackMode.MARTIAL_HEART) }
                    ) {
                        Text(
                            text = stringResource(R.string.rtoc_track_martial),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (martialSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (martialSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        color = if (immortalSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (immortalSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectCultivationTrack(CultivationTrackMode.IMMORTAL_DAO) }
                    ) {
                        Text(
                            text = stringResource(R.string.rtoc_track_immortal),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (immortalSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (immortalSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            if (themeStyle.isAnyCultivation && isMindDisturbed) {
                Surface(
                    color = gardenColors.warning.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, gardenColors.warning.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = gardenColors.warning,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.rtoc_heart_demon_warning),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = gardenColors.warning
                        )
                    }
                }
            }

            Crossfade(
                targetState = themeStyle,
                animationSpec = tween(durationMillis = 360),
                label = "discipline_scene_crossfade"
            ) { style ->
                when (style) {
                    ThemeStyle.WARRIOR -> LivingWarriorCanvas(
                        completeDays = completeDays,
                        weeklyWorkoutsDone = weeklyWorkoutsDone,
                        weeklyWorkoutGoal = weeklyWorkoutGoal,
                        goodSleepStreak = goodSleepStreak,
                        isWorkoutDoneToday = isWorkoutDoneToday,
                        isLatestSleepGood = isLatestSleepGood,
                        animationsEnabled = animationsEnabled,
                        compact = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    ThemeStyle.RTOC, ThemeStyle.CULTIVATION -> LivingCultivationCanvas(
                        visualTier = cultVisualTier,
                        isInkWash = (style == ThemeStyle.RTOC),
                        weeklyWorkoutsDone = weeklyWorkoutsDone,
                        weeklyWorkoutGoal = weeklyWorkoutGoal,
                        goodSleepStreak = goodSleepStreak,
                        isWorkoutDoneToday = isWorkoutDoneToday,
                        isLatestSleepGood = isLatestSleepGood,
                        isMindDisturbed = isMindDisturbed,
                        animationsEnabled = animationsEnabled,
                        compact = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    ThemeStyle.FIRE -> LivingFireCanvas(
                        completeDays = completeDays,
                        weeklyWorkoutsDone = weeklyWorkoutsDone,
                        weeklyWorkoutGoal = weeklyWorkoutGoal,
                        goodSleepStreak = goodSleepStreak,
                        isWorkoutDoneToday = isWorkoutDoneToday,
                        isLatestSleepGood = isLatestSleepGood,
                        animationsEnabled = animationsEnabled,
                        compact = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    ThemeStyle.NATURE -> LivingGardenCanvas(
                        completeDays = completeDays,
                        weeklyWorkoutsDone = weeklyWorkoutsDone,
                        weeklyWorkoutGoal = weeklyWorkoutGoal,
                        goodSleepStreak = goodSleepStreak,
                        isWorkoutDoneToday = isWorkoutDoneToday,
                        isLatestSleepGood = isLatestSleepGood,
                        animationsEnabled = animationsEnabled,
                        compact = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                }
            }
        }
    }
}

@Composable
fun GardenPlantCanvas(
    completeDays: Long,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val gardenColors = LocalGardenColors.current
    val isDark = gardenColors.isDark
    val stage = plantStageForDays(completeDays)

    val infiniteTransition = rememberInfiniteTransition(label = "garden_anim")
    val swayDegrees by infiniteTransition.animateFloat(
        initialValue = -2.6f,
        targetValue = 2.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "leaf_sway"
    )
    val ambientPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_particles"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    val skyTop = if (isDark) Color(0xFF121E18) else Color(0xFFE7F6EC)
    val skyBottom = if (isDark) Color(0xFF1D2E25) else Color(0xFFFFF5F8)
    val groundColor = if (isDark) Color(0xFF23382C) else Color(0xFFD8F0DF)
    val stemColor = if (isDark) Color(0xFF66BA84) else Color(0xFF3E945B)
    val leafLight = if (isDark) Color(0xFF83D9A0) else Color(0xFF56B874)
    val leafDeep = if (isDark) Color(0xFF4CA36B) else Color(0xFF348850)
    val flowerPink = if (isDark) Color(0xFFF4ADC0) else Color(0xFFEF93AD)
    val flowerCenter = if (isDark) Color(0xFFFFE082) else Color(0xFFFFD56B)
    val coralBerry = if (isDark) Color(0xFFF09090) else Color(0xFFE57373)
    val potBody = if (isDark) Color(0xFFD68488) else Color(0xFFEC8F96)
    val potRim = if (isDark) Color(0xFFE39BA0) else Color(0xFFF4A8AE)
    val potFace = if (isDark) Color(0xFF421C22) else Color(0xFF5A252D)
    val potBlush = if (isDark) Color(0xFFF2B3BE) else Color(0xFFFFCCD5)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val centerX = w * 0.5f

        // Sky gradient background
        drawRect(
            brush = Brush.verticalGradient(listOf(skyTop, skyBottom)),
            size = size
        )

        // Soft horizon hill
        drawOval(
            color = groundColor,
            topLeft = Offset(-w * 0.15f, h * 0.78f),
            size = Size(w * 1.3f, h * 0.45f)
        )

        // Stage 5 (90+ days) soft golden-mint halo behind the tree
        if (stage.stageIndex >= 5) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isDark) Color(0xFF83D9A0) else Color(0xFFFFD6E4)).copy(alpha = 0.28f * glowPulse),
                        Color.Transparent
                    ),
                    center = Offset(centerX, h * 0.42f),
                    radius = h * 0.46f
                ),
                radius = h * 0.46f,
                center = Offset(centerX, h * 0.42f)
            )
        }

        // Ambient sky elements: Dark Mode = Moon + Fireflies, Light Mode = Sun glow + Drifting Pink Petals
        if (isDark) {
            drawCrescentMoon(
                center = Offset(w * 0.82f, h * 0.20f),
                radius = (if (compact) 12.dp else 18.dp).toPx(),
                moonColor = Color(0xFFFFE7A3).copy(alpha = 0.92f),
                cutoutColor = skyTop
            )
            drawFireflies(
                w = w,
                h = h,
                phase = ambientPhase,
                pulse = glowPulse
            )
        } else {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFE6A8).copy(alpha = 0.45f * glowPulse),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.84f, h * 0.19f),
                    radius = (if (compact) 24.dp else 36.dp).toPx()
                ),
                radius = (if (compact) 24.dp else 36.dp).toPx(),
                center = Offset(w * 0.84f, h * 0.19f)
            )
            drawDriftingPetals(
                w = w,
                h = h,
                phase = ambientPhase,
                petalColor = flowerPink
            )
        }

        val potTopY = h * 0.67f
        val potBottomY = h * 0.89f
        val pivot = Offset(centerX, potTopY + 4.dp.toPx())
        // Fit the full plant + cute pot harmoniously inside compact hero containers
        val plantScale = if (compact) {
            (minOf(w / 180.dp.toPx(), h / 192.dp.toPx())).coerceIn(0.66f, 0.92f)
        } else {
            1f
        }

        scale(scale = plantScale, pivot = Offset(centerX, potBottomY)) {
            // Draw plant growth stage with gentle sway
            rotate(degrees = swayDegrees, pivot = pivot) {
                when (stage.stageIndex) {
                    0 -> drawStage0Sprout(
                        cx = centerX,
                        baseY = potTopY + 3.dp.toPx(),
                        stemColor = stemColor,
                        leafLight = leafLight,
                        leafDeep = leafDeep
                    )
                    1 -> drawStage1Shoot(
                        cx = centerX,
                        baseY = potTopY + 3.dp.toPx(),
                        stemColor = stemColor,
                        leafLight = leafLight,
                        leafDeep = leafDeep,
                        budColor = flowerPink
                    )
                    2 -> drawStage2BloomingSapling(
                        cx = centerX,
                        baseY = potTopY + 3.dp.toPx(),
                        stemColor = stemColor,
                        leafLight = leafLight,
                        leafDeep = leafDeep,
                        flowerPink = flowerPink,
                        flowerCenter = flowerCenter
                    )
                    3 -> drawStage3FullCanopy(
                        cx = centerX,
                        baseY = potTopY + 3.dp.toPx(),
                        stemColor = stemColor,
                        leafLight = leafLight,
                        leafDeep = leafDeep,
                        flowerPink = flowerPink,
                        flowerCenter = flowerCenter,
                        coralBerry = coralBerry
                    )
                    4 -> drawStage4MiniGarden(
                        cx = centerX,
                        baseY = potTopY + 3.dp.toPx(),
                        stemColor = stemColor,
                        leafLight = leafLight,
                        leafDeep = leafDeep,
                        flowerPink = flowerPink,
                        flowerCenter = flowerCenter,
                        coralBerry = coralBerry
                    )
                    else -> drawStage5GreatTree(
                        cx = centerX,
                        baseY = potTopY + 3.dp.toPx(),
                        stemColor = stemColor,
                        leafLight = leafLight,
                        leafDeep = leafDeep,
                        flowerPink = flowerPink,
                        flowerCenter = flowerCenter,
                        coralBerry = coralBerry
                    )
                }
            }

            // Draw cute smiling pot on top of stem base
            drawCutePot(
                cx = centerX,
                topY = potTopY,
                bottomY = potBottomY,
                potBody = potBody,
                potRim = potRim,
                faceColor = potFace,
                blushColor = potBlush
            )
        }
    }
}

@Composable
fun OverviewBotanicalAccent(
    modifier: Modifier = Modifier
) {
    val isDark = LocalGardenColors.current.isDark
    val leafMain = MaterialTheme.colorScheme.primary
    val leafSoft = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
    val blossom = MaterialTheme.colorScheme.secondary
    val centerDot = if (isDark) Color(0xFFFFE082) else Color(0xFFFFD56B)

    Canvas(modifier = modifier.size(46.dp)) {
        val w = size.width
        val h = size.height
        // Two gentle curved leaves
        drawLeaf(
            pivot = Offset(w * 0.45f, h * 0.78f),
            length = w * 0.46f,
            width = w * 0.24f,
            angleDeg = -48f,
            color = leafMain
        )
        drawLeaf(
            pivot = Offset(w * 0.50f, h * 0.80f),
            length = w * 0.40f,
            width = w * 0.22f,
            angleDeg = 28f,
            color = leafSoft
        )
        // Little pastel pink blossom
        drawCuteFlower(
            center = Offset(w * 0.56f, h * 0.36f),
            petalRadius = w * 0.14f,
            petalColor = blossom,
            centerColor = centerDot
        )
    }
}

@Composable
fun CalmLotusBreathingCanvas(
    animatedScale: Float,
    completed: Boolean,
    modifier: Modifier = Modifier
) {
    val themeStyle = LocalGardenColors.current.themeStyle
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary

    Canvas(modifier = modifier) {
        val maxR = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        when (themeStyle) {
            ThemeStyle.WARRIOR -> {
                // Fiery crimson & bronze-gold breathing rings for Warrior Calm Mode
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primary.copy(alpha = 0.22f),
                            tertiary.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = maxR
                    ),
                    radius = maxR,
                    center = center
                )

                drawCircle(
                    color = secondary.copy(alpha = 0.28f),
                    radius = maxR * (0.72f + animatedScale * 0.24f),
                    center = center,
                    style = Stroke(width = 3.dp.toPx())
                )
                drawCircle(
                    color = primary.copy(alpha = 0.16f),
                    radius = maxR * (0.64f + animatedScale * 0.22f),
                    center = center
                )

                val flameCount = 8
                val ringDist = maxR * 0.36f * animatedScale
                val flameR = maxR * 0.26f * animatedScale
                for (i in 0 until flameCount) {
                    val angleRad = (i * 45.0) * PI / 180.0
                    val px = center.x + (cos(angleRad) * ringDist).toFloat()
                    val py = center.y + (sin(angleRad) * ringDist).toFloat()
                    val lobeColor = when {
                        completed -> secondary.copy(alpha = 0.44f)
                        i % 2 == 0 -> primary.copy(alpha = 0.42f)
                        else -> secondary.copy(alpha = 0.38f)
                    }
                    drawCircle(
                        color = lobeColor,
                        radius = flameR,
                        center = Offset(px, py)
                    )
                }

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            (if (completed) secondary else tertiary).copy(alpha = 0.72f),
                            primary.copy(alpha = 0.36f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = maxR * 0.56f * animatedScale
                    ),
                    radius = maxR * 0.52f * animatedScale,
                    center = center
                )
                drawCircle(
                    color = secondary.copy(alpha = 0.65f),
                    radius = maxR * 0.48f * animatedScale,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
            ThemeStyle.RTOC, ThemeStyle.CULTIVATION -> {
                // RTOC Star-Constellation & Jade-Gold Qi Ring (Vòng Tinh Văn 4-7-8)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primary.copy(alpha = 0.22f),
                            tertiary.copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = maxR
                    ),
                    radius = maxR,
                    center = center
                )
                val outerR = maxR * (0.70f + animatedScale * 0.24f)
                drawCircle(
                    color = secondary.copy(alpha = 0.42f),
                    radius = outerR,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )
                val octPath = Path().apply {
                    val octR = maxR * (0.58f + animatedScale * 0.22f)
                    for (i in 0 until 8) {
                        val ang = (i * 45.0 - 22.5) * PI / 180.0
                        val px = center.x + (cos(ang) * octR).toFloat()
                        val py = center.y + (sin(ang) * octR).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(
                    path = octPath,
                    color = primary.copy(alpha = 0.52f),
                    style = Stroke(width = 1.8.dp.toPx())
                )
                // 6 rhythmic starlight orbs orbiting gently
                val nodeDist = maxR * 0.46f * animatedScale
                for (i in 0 until 6) {
                    val ang = (i * 60.0) * PI / 180.0
                    val px = center.x + (cos(ang) * nodeDist).toFloat()
                    val py = center.y + (sin(ang) * nodeDist).toFloat()
                    drawCircle(
                        color = (if (i % 2 == 0) primary else secondary).copy(alpha = 0.45f),
                        radius = maxR * 0.18f * animatedScale,
                        center = Offset(px, py)
                    )
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            (if (completed) secondary else primary).copy(alpha = 0.68f),
                            tertiary.copy(alpha = 0.28f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = maxR * 0.52f * animatedScale
                    ),
                    radius = maxR * 0.48f * animatedScale,
                    center = center
                )
            }
            ThemeStyle.FIRE -> {
                // Warm Coral-Rose & Peach-Amber Flame-Lotus Breathing Halo
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            tertiary.copy(alpha = 0.24f),
                            secondary.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = maxR
                    ),
                    radius = maxR,
                    center = center
                )
                drawCircle(
                    color = secondary.copy(alpha = 0.34f),
                    radius = maxR * (0.72f + animatedScale * 0.22f),
                    center = center,
                    style = Stroke(width = 2.4.dp.toPx())
                )
                val petalDist = maxR * 0.34f * animatedScale
                val petalR = maxR * 0.24f * animatedScale
                for (i in 0 until 6) {
                    val angleRad = (i * 60.0 - 90.0) * PI / 180.0
                    val px = center.x + (cos(angleRad) * petalDist).toFloat()
                    val py = center.y + (sin(angleRad) * petalDist).toFloat()
                    val lobeColor = when {
                        completed -> tertiary.copy(alpha = 0.46f)
                        i % 2 == 0 -> primary.copy(alpha = 0.38f)
                        else -> secondary.copy(alpha = 0.38f)
                    }
                    drawCircle(
                        color = lobeColor,
                        radius = petalR,
                        center = Offset(px, py)
                    )
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFE5CC).copy(alpha = 0.80f),
                            tertiary.copy(alpha = 0.52f),
                            primary.copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = maxR * 0.54f * animatedScale
                    ),
                    radius = maxR * 0.50f * animatedScale,
                    center = center
                )
            }
            ThemeStyle.NATURE -> {
                // Original Nature Mode: Soft pastel lotus breathing rings
                drawCircle(
                    color = primary.copy(alpha = 0.10f),
                    radius = maxR,
                    center = center
                )
                drawCircle(
                    color = secondary.copy(alpha = 0.14f),
                    radius = maxR * (0.72f + animatedScale * 0.24f),
                    center = center
                )

                val petalCount = 6
                val petalDist = maxR * 0.34f * animatedScale
                val petalRadius = maxR * 0.34f * animatedScale
                for (i in 0 until petalCount) {
                    val angleRad = (i * 60.0) * PI / 180.0
                    val px = center.x + (cos(angleRad) * petalDist).toFloat()
                    val py = center.y + (sin(angleRad) * petalDist).toFloat()
                    val petalColor = when {
                        completed -> primary.copy(alpha = 0.40f)
                        i % 2 == 0 -> primary.copy(alpha = 0.38f)
                        else -> secondary.copy(alpha = 0.42f)
                    }
                    drawCircle(
                        color = petalColor,
                        radius = petalRadius,
                        center = Offset(px, py)
                    )
                }

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            (if (completed) primary else secondary).copy(alpha = 0.65f),
                            (if (completed) primary else tertiary).copy(alpha = 0.25f)
                        ),
                        center = center,
                        radius = maxR * 0.50f * animatedScale
                    ),
                    radius = maxR * 0.48f * animatedScale,
                    center = center
                )
            }
        }
    }
}

private fun DrawScope.drawCutePot(
    cx: Float,
    topY: Float,
    bottomY: Float,
    potBody: Color,
    potRim: Color,
    faceColor: Color,
    blushColor: Color
) {
    val topHalfW = 30.dp.toPx()
    val bottomHalfW = 22.dp.toPx()
    val rimH = 10.dp.toPx()

    // Pot trapezoid body
    val bodyPath = Path().apply {
        moveTo(cx - topHalfW + 3.dp.toPx(), topY + rimH - 2.dp.toPx())
        lineTo(cx + topHalfW - 3.dp.toPx(), topY + rimH - 2.dp.toPx())
        lineTo(cx + bottomHalfW, bottomY)
        lineTo(cx - bottomHalfW, bottomY)
        close()
    }
    drawPath(bodyPath, color = potBody)

    // Rounded rim
    drawRoundRect(
        color = potRim,
        topLeft = Offset(cx - topHalfW - 2.dp.toPx(), topY),
        size = Size((topHalfW + 2.dp.toPx()) * 2f, rimH),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
    )

    // Cute smiling face on pot
    val faceY = topY + (bottomY - topY) * 0.56f
    val eyeOffsetX = 8.5.dp.toPx()
    drawCircle(color = faceColor, radius = 2.1.dp.toPx(), center = Offset(cx - eyeOffsetX, faceY))
    drawCircle(color = faceColor, radius = 2.1.dp.toPx(), center = Offset(cx + eyeOffsetX, faceY))

    // Rosy cheeks
    drawOval(
        color = blushColor.copy(alpha = 0.72f),
        topLeft = Offset(cx - eyeOffsetX - 6.dp.toPx(), faceY + 2.dp.toPx()),
        size = Size(6.dp.toPx(), 3.6.dp.toPx())
    )
    drawOval(
        color = blushColor.copy(alpha = 0.72f),
        topLeft = Offset(cx + eyeOffsetX, faceY + 2.dp.toPx()),
        size = Size(6.dp.toPx(), 3.6.dp.toPx())
    )

    // Tiny gentle smile
    drawArc(
        color = faceColor,
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(cx - 4.5.dp.toPx(), faceY + 1.dp.toPx()),
        size = Size(9.dp.toPx(), 6.dp.toPx()),
        style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawLeaf(
    pivot: Offset,
    length: Float,
    width: Float,
    angleDeg: Float,
    color: Color
) {
    rotate(degrees = angleDeg, pivot = pivot) {
        val path = Path().apply {
            moveTo(pivot.x, pivot.y)
            quadraticTo(
                pivot.x - width * 0.75f,
                pivot.y - length * 0.55f,
                pivot.x,
                pivot.y - length
            )
            quadraticTo(
                pivot.x + width * 0.75f,
                pivot.y - length * 0.55f,
                pivot.x,
                pivot.y
            )
            close()
        }
        drawPath(path, color = color)
    }
}

private fun DrawScope.drawCuteFlower(
    center: Offset,
    petalRadius: Float,
    petalColor: Color,
    centerColor: Color
) {
    val dist = petalRadius * 0.92f
    for (i in 0 until 5) {
        val angle = (i * 72.0 - 90.0) * PI / 180.0
        val px = center.x + (cos(angle) * dist).toFloat()
        val py = center.y + (sin(angle) * dist).toFloat()
        drawCircle(color = petalColor, radius = petalRadius, center = Offset(px, py))
    }
    drawCircle(color = centerColor, radius = petalRadius * 0.72f, center = center)
}

private fun DrawScope.drawStage0Sprout(
    cx: Float,
    baseY: Float,
    stemColor: Color,
    leafLight: Color,
    leafDeep: Color
) {
    val topY = baseY - 26.dp.toPx()
    drawLine(
        color = stemColor,
        start = Offset(cx, baseY),
        end = Offset(cx, topY),
        strokeWidth = 3.5.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLeaf(Offset(cx, topY + 2.dp.toPx()), 22.dp.toPx(), 13.dp.toPx(), -46f, leafLight)
    drawLeaf(Offset(cx, topY + 2.dp.toPx()), 20.dp.toPx(), 12.dp.toPx(), 44f, leafDeep)
}

private fun DrawScope.drawStage1Shoot(
    cx: Float,
    baseY: Float,
    stemColor: Color,
    leafLight: Color,
    leafDeep: Color,
    budColor: Color
) {
    val topY = baseY - 54.dp.toPx()
    drawLine(
        color = stemColor,
        start = Offset(cx, baseY),
        end = Offset(cx, topY),
        strokeWidth = 4.5.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLeaf(Offset(cx, baseY - 18.dp.toPx()), 24.dp.toPx(), 14.dp.toPx(), -52f, leafDeep)
    drawLeaf(Offset(cx, baseY - 26.dp.toPx()), 24.dp.toPx(), 14.dp.toPx(), 48f, leafLight)
    drawLeaf(Offset(cx, baseY - 40.dp.toPx()), 20.dp.toPx(), 12.dp.toPx(), -38f, leafLight)
    // Cute pink flower bud at tip
    drawOval(
        color = budColor,
        topLeft = Offset(cx - 6.dp.toPx(), topY - 13.dp.toPx()),
        size = Size(12.dp.toPx(), 15.dp.toPx())
    )
}

private fun DrawScope.drawStage2BloomingSapling(
    cx: Float,
    baseY: Float,
    stemColor: Color,
    leafLight: Color,
    leafDeep: Color,
    flowerPink: Color,
    flowerCenter: Color
) {
    val topY = baseY - 74.dp.toPx()
    drawLine(
        color = stemColor,
        start = Offset(cx, baseY),
        end = Offset(cx, topY),
        strokeWidth = 5.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = stemColor,
        start = Offset(cx, baseY - 34.dp.toPx()),
        end = Offset(cx - 24.dp.toPx(), baseY - 58.dp.toPx()),
        strokeWidth = 3.5.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = stemColor,
        start = Offset(cx, baseY - 40.dp.toPx()),
        end = Offset(cx + 24.dp.toPx(), baseY - 62.dp.toPx()),
        strokeWidth = 3.5.dp.toPx(),
        cap = StrokeCap.Round
    )

    drawLeaf(Offset(cx, baseY - 22.dp.toPx()), 24.dp.toPx(), 14.dp.toPx(), -56f, leafDeep)
    drawLeaf(Offset(cx, baseY - 26.dp.toPx()), 24.dp.toPx(), 14.dp.toPx(), 54f, leafLight)
    drawLeaf(Offset(cx - 20.dp.toPx(), baseY - 54.dp.toPx()), 22.dp.toPx(), 14.dp.toPx(), -42f, leafLight)
    drawLeaf(Offset(cx + 20.dp.toPx(), baseY - 58.dp.toPx()), 22.dp.toPx(), 14.dp.toPx(), 42f, leafDeep)
    drawLeaf(Offset(cx, topY + 6.dp.toPx()), 24.dp.toPx(), 15.dp.toPx(), -14f, leafLight)

    // 3 blooming pastel pink flowers
    drawCuteFlower(Offset(cx, topY - 4.dp.toPx()), 5.5.dp.toPx(), flowerPink, flowerCenter)
    drawCuteFlower(Offset(cx - 25.dp.toPx(), baseY - 60.dp.toPx()), 4.8.dp.toPx(), flowerPink, flowerCenter)
    drawCuteFlower(Offset(cx + 25.dp.toPx(), baseY - 64.dp.toPx()), 4.8.dp.toPx(), flowerPink, flowerCenter)
}

private fun DrawScope.drawStage3FullCanopy(
    cx: Float,
    baseY: Float,
    stemColor: Color,
    leafLight: Color,
    leafDeep: Color,
    flowerPink: Color,
    flowerCenter: Color,
    coralBerry: Color
) {
    // Trunk
    drawLine(
        color = stemColor,
        start = Offset(cx, baseY),
        end = Offset(cx, baseY - 56.dp.toPx()),
        strokeWidth = 8.dp.toPx(),
        cap = StrokeCap.Round
    )
    val canopyCenterY = baseY - 72.dp.toPx()
    // Layered soft round foliage clouds
    drawCircle(color = leafDeep, radius = 32.dp.toPx(), center = Offset(cx - 22.dp.toPx(), canopyCenterY + 8.dp.toPx()))
    drawCircle(color = leafDeep, radius = 32.dp.toPx(), center = Offset(cx + 22.dp.toPx(), canopyCenterY + 8.dp.toPx()))
    drawCircle(color = leafLight, radius = 36.dp.toPx(), center = Offset(cx, canopyCenterY - 4.dp.toPx()))
    drawCircle(color = leafLight.copy(alpha = 0.85f), radius = 24.dp.toPx(), center = Offset(cx - 18.dp.toPx(), canopyCenterY - 12.dp.toPx()))
    drawCircle(color = leafLight.copy(alpha = 0.85f), radius = 24.dp.toPx(), center = Offset(cx + 18.dp.toPx(), canopyCenterY - 10.dp.toPx()))

    // Blossoms & coral buds
    drawCuteFlower(Offset(cx - 20.dp.toPx(), canopyCenterY - 6.dp.toPx()), 5.dp.toPx(), flowerPink, flowerCenter)
    drawCuteFlower(Offset(cx + 18.dp.toPx(), canopyCenterY - 12.dp.toPx()), 5.2.dp.toPx(), flowerPink, flowerCenter)
    drawCuteFlower(Offset(cx + 2.dp.toPx(), canopyCenterY + 12.dp.toPx()), 4.8.dp.toPx(), flowerPink, flowerCenter)
    drawCuteFlower(Offset(cx - 4.dp.toPx(), canopyCenterY - 24.dp.toPx()), 4.6.dp.toPx(), flowerPink, flowerCenter)

    drawCircle(color = coralBerry, radius = 3.8.dp.toPx(), center = Offset(cx - 32.dp.toPx(), canopyCenterY + 12.dp.toPx()))
    drawCircle(color = coralBerry, radius = 3.8.dp.toPx(), center = Offset(cx + 30.dp.toPx(), canopyCenterY + 10.dp.toPx()))
    drawCircle(color = coralBerry, radius = 3.4.dp.toPx(), center = Offset(cx + 14.dp.toPx(), canopyCenterY + 2.dp.toPx()))
}

private fun DrawScope.drawStage4MiniGarden(
    cx: Float,
    baseY: Float,
    stemColor: Color,
    leafLight: Color,
    leafDeep: Color,
    flowerPink: Color,
    flowerCenter: Color,
    coralBerry: Color
) {
    // Side mini shrubs sprouting from pot edges
    drawLeaf(Offset(cx - 20.dp.toPx(), baseY), 26.dp.toPx(), 15.dp.toPx(), -58f, leafDeep)
    drawLeaf(Offset(cx + 20.dp.toPx(), baseY), 26.dp.toPx(), 15.dp.toPx(), 58f, leafDeep)

    // Main trunk & twin side branches
    drawLine(
        color = stemColor,
        start = Offset(cx, baseY),
        end = Offset(cx, baseY - 62.dp.toPx()),
        strokeWidth = 9.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = stemColor,
        start = Offset(cx, baseY - 36.dp.toPx()),
        end = Offset(cx - 40.dp.toPx(), baseY - 62.dp.toPx()),
        strokeWidth = 5.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = stemColor,
        start = Offset(cx, baseY - 38.dp.toPx()),
        end = Offset(cx + 40.dp.toPx(), baseY - 64.dp.toPx()),
        strokeWidth = 5.dp.toPx(),
        cap = StrokeCap.Round
    )

    val topY = baseY - 78.dp.toPx()
    drawCircle(color = leafDeep, radius = 30.dp.toPx(), center = Offset(cx - 38.dp.toPx(), topY + 18.dp.toPx()))
    drawCircle(color = leafDeep, radius = 30.dp.toPx(), center = Offset(cx + 38.dp.toPx(), topY + 18.dp.toPx()))
    drawCircle(color = leafLight, radius = 38.dp.toPx(), center = Offset(cx, topY))
    drawCircle(color = leafLight, radius = 26.dp.toPx(), center = Offset(cx - 28.dp.toPx(), topY + 8.dp.toPx()))
    drawCircle(color = leafLight, radius = 26.dp.toPx(), center = Offset(cx + 28.dp.toPx(), topY + 8.dp.toPx()))

    // Rich blossoms & berries
    drawCuteFlower(Offset(cx - 36.dp.toPx(), topY + 12.dp.toPx()), 5.dp.toPx(), flowerPink, flowerCenter)
    drawCuteFlower(Offset(cx + 36.dp.toPx(), topY + 10.dp.toPx()), 5.dp.toPx(), flowerPink, flowerCenter)
    drawCuteFlower(Offset(cx - 12.dp.toPx(), topY - 14.dp.toPx()), 5.4.dp.toPx(), flowerPink, flowerCenter)
    drawCuteFlower(Offset(cx + 16.dp.toPx(), topY - 10.dp.toPx()), 5.2.dp.toPx(), flowerPink, flowerCenter)
    drawCuteFlower(Offset(cx, topY + 14.dp.toPx()), 5.dp.toPx(), flowerPink, flowerCenter)

    drawCircle(color = coralBerry, radius = 4.dp.toPx(), center = Offset(cx - 24.dp.toPx(), topY + 24.dp.toPx()))
    drawCircle(color = coralBerry, radius = 4.dp.toPx(), center = Offset(cx + 22.dp.toPx(), topY + 22.dp.toPx()))
    drawCircle(color = coralBerry, radius = 3.8.dp.toPx(), center = Offset(cx + 2.dp.toPx(), topY - 26.dp.toPx()))
}

private fun DrawScope.drawStage5GreatTree(
    cx: Float,
    baseY: Float,
    stemColor: Color,
    leafLight: Color,
    leafDeep: Color,
    flowerPink: Color,
    flowerCenter: Color,
    coralBerry: Color
) {
    // Companion bamboo/garden stalks flanking the grand tree
    drawLine(
        color = leafDeep,
        start = Offset(cx - 56.dp.toPx(), baseY + 12.dp.toPx()),
        end = Offset(cx - 52.dp.toPx(), baseY - 56.dp.toPx()),
        strokeWidth = 4.5.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLeaf(Offset(cx - 53.dp.toPx(), baseY - 38.dp.toPx()), 22.dp.toPx(), 12.dp.toPx(), -48f, leafLight)
    drawLeaf(Offset(cx - 52.dp.toPx(), baseY - 54.dp.toPx()), 20.dp.toPx(), 11.dp.toPx(), 32f, leafLight)

    drawLine(
        color = leafDeep,
        start = Offset(cx + 56.dp.toPx(), baseY + 12.dp.toPx()),
        end = Offset(cx + 52.dp.toPx(), baseY - 56.dp.toPx()),
        strokeWidth = 4.5.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLeaf(Offset(cx + 53.dp.toPx(), baseY - 38.dp.toPx()), 22.dp.toPx(), 12.dp.toPx(), 48f, leafLight)
    drawLeaf(Offset(cx + 52.dp.toPx(), baseY - 54.dp.toPx()), 20.dp.toPx(), 11.dp.toPx(), -32f, leafLight)

    // Grand flourishing tree
    drawStage4MiniGarden(
        cx = cx,
        baseY = baseY,
        stemColor = stemColor,
        leafLight = leafLight,
        leafDeep = leafDeep,
        flowerPink = flowerPink,
        flowerCenter = flowerCenter,
        coralBerry = coralBerry
    )

    // Crown flower at apex
    drawCuteFlower(
        center = Offset(cx, baseY - 108.dp.toPx()),
        petalRadius = 6.2.dp.toPx(),
        petalColor = flowerPink,
        centerColor = flowerCenter
    )
}

private fun DrawScope.drawCrescentMoon(
    center: Offset,
    radius: Float,
    moonColor: Color,
    cutoutColor: Color
) {
    drawCircle(color = moonColor, radius = radius, center = center)
    drawCircle(
        color = cutoutColor,
        radius = radius * 0.86f,
        center = Offset(center.x + radius * 0.42f, center.y - radius * 0.16f)
    )
}

private fun DrawScope.drawFireflies(
    w: Float,
    h: Float,
    phase: Float,
    pulse: Float
) {
    val points = listOf(
        Triple(0.16f, 0.28f, 0f),
        Triple(0.28f, 0.56f, 0.22f),
        Triple(0.72f, 0.46f, 0.48f),
        Triple(0.84f, 0.64f, 0.65f),
        Triple(0.36f, 0.22f, 0.80f),
        Triple(0.64f, 0.26f, 0.35f)
    )
    points.forEachIndexed { idx, (fx, fy, offset) ->
        val angle = (phase + offset) * 2.0 * PI
        val dx = (cos(angle) * 8.dp.toPx()).toFloat()
        val dy = (sin(angle * 1.5) * 6.dp.toPx()).toFloat()
        val pos = Offset(w * fx + dx, h * fy + dy)
        val dotColor = if (idx % 2 == 0) Color(0xFFFFE58F) else Color(0xFF9BF2BA)
        val alpha = (0.35f + 0.55f * ((sin(angle) + 1.0) / 2.0).toFloat()) * pulse

        drawCircle(color = dotColor.copy(alpha = alpha * 0.35f), radius = 7.dp.toPx(), center = pos)
        drawCircle(color = dotColor.copy(alpha = alpha), radius = 2.6.dp.toPx(), center = pos)
    }
}

private fun DrawScope.drawDriftingPetals(
    w: Float,
    h: Float,
    phase: Float,
    petalColor: Color
) {
    val seeds = listOf(
        Pair(0.14f, 0.0f),
        Pair(0.32f, 0.35f),
        Pair(0.66f, 0.18f),
        Pair(0.82f, 0.58f),
        Pair(0.50f, 0.78f)
    )
    seeds.forEachIndexed { index, (baseX, startOffset) ->
        val progress = (phase + startOffset) % 1f
        val x = w * baseX + (sin(progress * 2.0 * PI + index) * 14.dp.toPx()).toFloat()
        val y = h * (0.06f + progress * 0.80f)
        val alpha = when {
            progress < 0.15f -> progress / 0.15f
            progress > 0.85f -> (1f - progress) / 0.15f
            else -> 0.85f
        }
        rotate(degrees = progress * 160f + index * 30f, pivot = Offset(x, y)) {
            drawOval(
                color = petalColor.copy(alpha = alpha * 0.75f),
                topLeft = Offset(x - 4.5.dp.toPx(), y - 2.6.dp.toPx()),
                size = Size(9.dp.toPx(), 5.2.dp.toPx())
            )
        }
    }
}
