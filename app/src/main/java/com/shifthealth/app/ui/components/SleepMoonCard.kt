package com.shifthealth.app.ui.components

import androidx.annotation.StringRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shifthealth.app.R
import com.shifthealth.app.data.local.SleepSessionEntity
import com.shifthealth.app.domain.DisciplineQuote
import com.shifthealth.app.domain.DisciplineQuoteRepository
import com.shifthealth.app.model.QuoteLanguageMode
import com.shifthealth.app.model.SleepStreakStats
import com.shifthealth.app.model.ThemeStyle
import com.shifthealth.app.ui.theme.LocalGardenColors
import com.shifthealth.app.util.AppLanguage
import com.shifthealth.app.util.TimeFormatters
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class MoonStageInfo(
    val level: Int,
    @StringRes val labelRes: Int
)

private fun moonStageForCount(count: Int): MoonStageInfo = when {
    count <= 2 -> MoonStageInfo(0, R.string.sleep_moon_stage_1)
    count <= 6 -> MoonStageInfo(1, R.string.sleep_moon_stage_2)
    count <= 13 -> MoonStageInfo(2, R.string.sleep_moon_stage_3)
    count <= 29 -> MoonStageInfo(3, R.string.sleep_moon_stage_4)
    else -> MoonStageInfo(4, R.string.sleep_moon_stage_5)
}

@Composable
fun HealingMoonCard(
    stats: SleepStreakStats,
    modifier: Modifier = Modifier
) {
    val gardenColors = LocalGardenColors.current
    val isDark = gardenColors.isDark
    val isResumed = rememberIsAppResumed()
    val effectiveProgress = maxOf(stats.currentStreak, stats.totalGoodSleeps)
    val stage = moonStageForCount(effectiveProgress)

    val glowPulse: Float
    val fireflyPhase: Float
    if (isResumed) {
        val infiniteTransition = rememberInfiniteTransition(label = "healing_moon_anim")
        val animGlow by infiniteTransition.animateFloat(
            initialValue = 0.72f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "moon_glow"
        )
        val animFirefly by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "moon_fireflies"
        )
        glowPulse = animGlow
        fireflyPhase = animFirefly
    } else {
        glowPulse = 0.90f
        fireflyPhase = 0.25f
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isDark && gardenColors.themeStyle == ThemeStyle.NATURE) Color(0xFF16241E) else gardenColors.softGreenSurface
        ),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.28f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(22.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HealingMoonIllustration(
                stageLevel = stage.level,
                isDark = isDark,
                themeStyle = gardenColors.themeStyle,
                glowPulse = glowPulse,
                fireflyPhase = fireflyPhase,
                modifier = Modifier
                    .size(74.dp)
                    .clip(RoundedCornerShape(16.dp))
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NightsStay,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.sleep_moon_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = stringResource(stage.labelRes),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.sleep_moon_streak, stats.currentStreak),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.sleep_moon_total_good, stats.totalGoodSleeps),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun HealingMoonIllustration(
    stageLevel: Int,
    isDark: Boolean,
    themeStyle: ThemeStyle = ThemeStyle.NATURE,
    glowPulse: Float,
    fireflyPhase: Float,
    modifier: Modifier = Modifier
) {
    val skyTop = when (themeStyle) {
        ThemeStyle.WARRIOR -> if (isDark) Color(0xFF2B1418) else Color(0xFF471A1F)
        ThemeStyle.RTOC -> if (isDark) Color(0xFF241E2A) else Color(0xFF2D4B3E)
        ThemeStyle.CULTIVATION -> if (isDark) Color(0xFF281D31) else Color(0xFF234034)
        ThemeStyle.FIRE -> if (isDark) Color(0xFF322436) else Color(0xFF6B282E)
        ThemeStyle.NATURE -> if (isDark) Color(0xFF1A2E24) else Color(0xFF234031)
    }
    val skyBottom = when (themeStyle) {
        ThemeStyle.WARRIOR -> if (isDark) Color(0xFF471A1F) else Color(0xFF63262C)
        ThemeStyle.RTOC -> if (isDark) Color(0xFF3C2D45) else Color(0xFF466E5D)
        ThemeStyle.CULTIVATION -> if (isDark) Color(0xFF3E293B) else Color(0xFF355C4C)
        ThemeStyle.FIRE -> if (isDark) Color(0xFF69384F) else Color(0xFF9C3E44)
        ThemeStyle.NATURE -> if (isDark) Color(0xFF253F31) else Color(0xFF365947)
    }
    val moonCore = when (themeStyle) {
        ThemeStyle.WARRIOR -> Color(0xFFFFE5D4)
        ThemeStyle.RTOC -> Color(0xFFF6F2E8)
        ThemeStyle.CULTIVATION -> Color(0xFFFFF4DC)
        ThemeStyle.FIRE -> Color(0xFFFFE6D6)
        ThemeStyle.NATURE -> Color(0xFFFFF5D6)
    }
    val moonWarm = when (themeStyle) {
        ThemeStyle.WARRIOR -> Color(0xFFE5A94C)
        ThemeStyle.RTOC -> Color(0xFFE0BA6E)
        ThemeStyle.CULTIVATION -> Color(0xFFD6A85C)
        ThemeStyle.FIRE -> Color(0xFFFFB35C)
        ThemeStyle.NATURE -> Color(0xFFE5BE67)
    }
    val haloGreen = when (themeStyle) {
        ThemeStyle.WARRIOR -> Color(0xFFE04844)
        ThemeStyle.RTOC -> Color(0xFF8CC4A3)
        ThemeStyle.CULTIVATION -> Color(0xFF66B58B)
        ThemeStyle.FIRE -> Color(0xFFFF7268)
        ThemeStyle.NATURE -> Color(0xFF72C496)
    }
    val haloPink = when (themeStyle) {
        ThemeStyle.WARRIOR -> Color(0xFFE5A94C)
        ThemeStyle.RTOC -> Color(0xFFE0857C)
        ThemeStyle.CULTIVATION -> Color(0xFFB984C4)
        ThemeStyle.FIRE -> Color(0xFFFF9BB0)
        ThemeStyle.NATURE -> Color(0xFFE598A8)
    }
    val fireflyColor = when (themeStyle) {
        ThemeStyle.WARRIOR -> Color(0xFFFFB74D)
        ThemeStyle.RTOC -> Color(0xFFF0D9A6)
        ThemeStyle.CULTIVATION -> Color(0xFFEBD08A)
        ThemeStyle.FIRE -> Color(0xFFFFCC88)
        ThemeStyle.NATURE -> Color(0xFFD7F9A9)
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val radius = minOf(w, h) * 0.27f

        // Night sky backdrop
        drawRect(
            brush = Brush.verticalGradient(listOf(skyTop, skyBottom))
        )

        // Subtle tiny stars
        drawCircle(Color.White.copy(alpha = 0.45f), radius = 1.4f, center = Offset(w * 0.16f, h * 0.22f))
        drawCircle(Color.White.copy(alpha = 0.35f), radius = 1.2f, center = Offset(w * 0.84f, h * 0.20f))
        drawCircle(Color.White.copy(alpha = 0.30f), radius = 1.1f, center = Offset(w * 0.22f, h * 0.78f))

        // Stage 3 & 4: Radiant green-pink halo
        if (stageLevel >= 3) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        haloPink.copy(alpha = 0.36f * glowPulse),
                        haloGreen.copy(alpha = 0.22f * glowPulse),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = radius * 2.15f
                ),
                radius = radius * 2.15f,
                center = Offset(cx, cy)
            )
        } else {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        moonWarm.copy(alpha = 0.24f * glowPulse),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = radius * 1.7f
                ),
                radius = radius * 1.7f,
                center = Offset(cx, cy)
            )
        }

        // Moon body
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(moonCore, moonWarm),
                center = Offset(cx - radius * 0.2f, cy - radius * 0.2f),
                radius = radius * 1.2f
            ),
            radius = radius,
            center = Offset(cx, cy)
        )

        // Crescent / Waxing shadow cutout for stages 0 & 1
        when (stageLevel) {
            0 -> {
                // Thin crescent
                drawCircle(
                    color = skyTop,
                    radius = radius * 0.96f,
                    center = Offset(cx + radius * 0.44f, cy - radius * 0.14f)
                )
            }
            1 -> {
                // Bright waxing moon
                drawCircle(
                    color = skyTop.copy(alpha = 0.94f),
                    radius = radius * 0.88f,
                    center = Offset(cx + radius * 0.76f, cy - radius * 0.18f)
                )
            }
        }

        // Stage 4 (30+): Night-blooming flower ("hoa quỳnh") gracefully blooming on lower rim
        if (stageLevel >= 4) {
            drawNightBlossom(
                center = Offset(cx + radius * 0.56f, cy + radius * 0.56f),
                petalSize = radius * 0.34f,
                petalColor = Color(0xFFFFE5EE),
                accentColor = haloPink,
                coreColor = Color(0xFFFFD86E)
            )
        }

        // Fireflies by stage
        val fireflyCount = when (stageLevel) {
            0 -> 0
            1 -> 2
            2 -> 4
            else -> 5
        }
        val baseAngles = listOf(0.4f, 2.3f, 3.8f, 5.2f, 1.3f)
        for (i in 0 until fireflyCount) {
            val angle = baseAngles[i] + fireflyPhase * (2f * PI.toFloat()) * (if (i % 2 == 0) 1f else -1f) * 0.12f
            val orbitR = radius * (1.38f + (i % 3) * 0.18f)
            val fx = cx + cos(angle) * orbitR
            val fy = cy + sin(angle) * orbitR * 0.85f
            val twinkle = 0.45f + 0.55f * ((sin((fireflyPhase * 2f * PI + i * 1.4).toDouble()).toFloat() + 1f) / 2f)
            drawCircle(
                color = fireflyColor.copy(alpha = 0.35f * twinkle),
                radius = 5.5f,
                center = Offset(fx, fy)
            )
            drawCircle(
                color = Color(0xFFFFFFDC).copy(alpha = 0.9f * twinkle),
                radius = 2.2f,
                center = Offset(fx, fy)
            )
        }
    }
}

private fun DrawScope.drawNightBlossom(
    center: Offset,
    petalSize: Float,
    petalColor: Color,
    accentColor: Color,
    coreColor: Color
) {
    val petalCount = 5
    for (i in 0 until petalCount) {
        val angleRad = (i * 2.0 * PI / petalCount) - PI / 2.0
        val px = center.x + (cos(angleRad) * petalSize * 0.72).toFloat()
        val py = center.y + (sin(angleRad) * petalSize * 0.72).toFloat()
        drawCircle(
            color = if (i % 2 == 0) petalColor else accentColor.copy(alpha = 0.92f),
            radius = petalSize * 0.52f,
            center = Offset(px, py)
        )
    }
    val leafPath = Path().apply {
        moveTo(center.x - petalSize * 0.9f, center.y + petalSize * 0.3f)
        quadraticTo(
            center.x - petalSize * 1.5f,
            center.y + petalSize * 0.95f,
            center.x - petalSize * 0.45f,
            center.y + petalSize * 0.85f
        )
        close()
    }
    drawPath(leafPath, color = Color(0xFF7DD39A))
    drawCircle(color = coreColor, radius = petalSize * 0.34f, center = center)
}

@Composable
fun SleepMilestoneBadgesCard(
    stats: SleepStreakStats,
    modifier: Modifier = Modifier
) {
    val badges = listOf(
        Triple(R.string.sleep_badge_3, stats.totalGoodSleeps >= 3 || stats.bestStreak >= 3, "3"),
        Triple(R.string.sleep_badge_7, stats.bestStreak >= 7, "7"),
        Triple(R.string.sleep_badge_14, stats.totalGoodSleeps >= 14 || stats.bestStreak >= 14, "14"),
        Triple(R.string.sleep_badge_30, stats.totalGoodSleeps >= 30 || stats.bestStreak >= 30, "30")
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.sleep_badges_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                badges.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { (labelRes, unlocked, targetNum) ->
                            val containerColor = if (unlocked) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            }
                            val contentColor = if (unlocked) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Surface(
                                color = containerColor,
                                border = BorderStroke(
                                    1.dp,
                                    if (unlocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (unlocked) Icons.Rounded.AutoAwesome else Icons.Rounded.Bedtime,
                                        contentDescription = null,
                                        tint = if (unlocked) MaterialTheme.colorScheme.primary else contentColor.copy(alpha = 0.6f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = stringResource(labelRes),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = contentColor,
                                        fontWeight = if (unlocked) FontWeight.SemiBold else FontWeight.Normal,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PendingRestSessionsCard(
    pendingSessions: List<SleepSessionEntity>,
    onConfirm: (SleepSessionEntity) -> Unit,
    onDismiss: (SleepSessionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    if (pendingSessions.isEmpty()) return
    val context = LocalContext.current

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.sleep_pending_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(R.string.sleep_pending_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
            )

            pendingSessions.forEachIndexed { idx, session ->
                if (idx > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${TimeFormatters.formatTimeMillis(session.startTimeMillis)} - " +
                                "${TimeFormatters.formatTimeMillis(session.endTimeMillis)} • " +
                                TimeFormatters.formatDateMillis(session.endTimeMillis),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = TimeFormatters.formatDuration(context, session.durationMinutes),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { onConfirm(session) },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.sleep_pending_confirm), style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { onDismiss(session) },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.sleep_pending_dismiss), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuoteDetailDialog(
    quote: DisciplineQuote,
    appLanguage: AppLanguage,
    quoteLanguageMode: QuoteLanguageMode,
    isFavorite: Boolean,
    onToggleFavorite: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val effectiveLang = DisciplineQuoteRepository.resolveEffectiveLanguage(
        mode = quoteLanguageMode,
        appLanguage = appLanguage
    )
    val showTranslation = effectiveLang != appLanguage

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.quote_detail_dialog_title),
                    style = MaterialTheme.typography.titleLarge
                )
                IconButton(onClick = { onToggleFavorite(quote.id) }) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = stringResource(
                            if (isFavorite) R.string.quote_favorite_remove else R.string.quote_favorite_add
                        ),
                        tint = if (isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "\u201C${quote.text(effectiveLang)}\u201D",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "\u2014 ${quote.source(effectiveLang)}",
                    style = MaterialTheme.typography.labelMedium,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.primary
                )

                if (showTranslation) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    Text(
                        text = quote.text(appLanguage),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "\u2014 ${quote.source(appLanguage)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (effectiveLang != AppLanguage.ZH) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    Text(
                        text = quote.textZh,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.quote_detail_close))
            }
        }
    )
}
