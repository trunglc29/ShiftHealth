package com.shifthealth.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shifthealth.app.R
import com.shifthealth.app.domain.CompanionAllies
import com.shifthealth.app.domain.CompanionAlly
import com.shifthealth.app.domain.CompanionAllyId
import com.shifthealth.app.model.ThemeStyle
import com.shifthealth.app.ui.theme.LocalGardenColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Compact 1-line active companion badge + short reminder shown on Overview.
 * 100% static vector emblem (zero animation overhead).
 */
@Composable
fun ActiveCompanionStrip(
    bestOrCurrentDays: Long,
    hasGoodK3Sleep: Boolean,
    modifier: Modifier = Modifier
) {
    val gardenColors = LocalGardenColors.current
    val style = gardenColors.themeStyle
    val ally = CompanionAllies.activeLeadAlly(bestOrCurrentDays, hasGoodK3Sleep)
    val unlockedCount = CompanionAllies.all.count { it.isUnlocked(bestOrCurrentDays, hasGoodK3Sleep) }

    Surface(
        color = gardenColors.softGreenSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CompanionStaticBadge(
                allyId = ally.id,
                themeStyle = style,
                unlocked = true,
                modifier = Modifier.size(34.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(ally.nameResFor(style)),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "$unlockedCount/6",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
                Text(
                    text = stringResource(ally.noteResFor(style)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Full 6 Companion Allies Showcase Card (2x3 static grid) for DisciplineScreen.
 */
@Composable
fun CompanionAlliesCard(
    bestOrCurrentDays: Long,
    hasGoodK3Sleep: Boolean,
    modifier: Modifier = Modifier
) {
    val gardenColors = LocalGardenColors.current
    val style = gardenColors.themeStyle
    val unlockedCount = CompanionAllies.all.count { it.isUnlocked(bestOrCurrentDays, hasGoodK3Sleep) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.allies_card_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.allies_card_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "$unlockedCount / 6",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            CompanionAllies.all.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { ally ->
                        val unlocked = ally.isUnlocked(bestOrCurrentDays, hasGoodK3Sleep)
                        CompanionAllyTile(
                            ally = ally,
                            themeStyle = style,
                            unlocked = unlocked,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompanionAllyTile(
    ally: CompanionAlly,
    themeStyle: ThemeStyle,
    unlocked: Boolean,
    modifier: Modifier = Modifier
) {
    val containerColor = if (unlocked) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    }
    val borderColor = if (unlocked) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.outline
    }

    Surface(
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompanionStaticBadge(
                    allyId = ally.id,
                    themeStyle = themeStyle,
                    unlocked = unlocked,
                    modifier = Modifier.size(30.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(ally.nameResFor(themeStyle)),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (!unlocked) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(10.dp)
                            )
                        }
                        Text(
                            text = stringResource(ally.unlockRuleRes),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Text(
                text = stringResource(ally.noteResFor(themeStyle)),
                style = MaterialTheme.typography.labelSmall.copy(lineHeight = 14.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )
        }
    }
}

/**
 * 100% static vector emblem badge tailored per ally & per skin.
 */
@Composable
fun CompanionStaticBadge(
    allyId: CompanionAllyId,
    themeStyle: ThemeStyle,
    unlocked: Boolean,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    val fgColor = if (unlocked) primary else muted.copy(alpha = 0.55f)
    val accentColor = if (unlocked) secondary else muted.copy(alpha = 0.40f)
    val bgColor = if (unlocked) {
        when (themeStyle) {
            ThemeStyle.RTOC, ThemeStyle.CULTIVATION -> tertiary.copy(alpha = 0.18f)
            ThemeStyle.WARRIOR -> primary.copy(alpha = 0.18f)
            ThemeStyle.FIRE -> tertiary.copy(alpha = 0.20f)
            ThemeStyle.NATURE -> primary.copy(alpha = 0.16f)
        }
    } else {
        muted.copy(alpha = 0.10f)
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val r = minOf(w, h) * 0.46f

        // Base medallion frame
        if (themeStyle == ThemeStyle.CULTIVATION) {
            val oct = Path().apply {
                for (i in 0 until 8) {
                    val ang = (i * 45.0 - 22.5) * PI / 180.0
                    val x = cx + (cos(ang) * r).toFloat()
                    val y = cy + (sin(ang) * r).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            drawPath(oct, color = bgColor)
            drawPath(oct, color = fgColor.copy(alpha = 0.65f), style = Stroke(width = 1.3.dp.toPx()))
        } else {
            drawCircle(color = bgColor, radius = r, center = Offset(cx, cy))
            drawCircle(
                color = fgColor.copy(alpha = 0.60f),
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = 1.3.dp.toPx())
            )
        }

        // Distinct geometric static glyph for each of the 6 allies
        when (allyId) {
            CompanionAllyId.STARTER -> {
                // Fox ears / Vanguard spearhead / Kim Vĩnh Huân emerald diamond seal
                val p = Path().apply {
                    moveTo(cx, cy - r * 0.52f)
                    lineTo(cx + r * 0.42f, cy + r * 0.34f)
                    lineTo(cx, cy + r * 0.16f)
                    lineTo(cx - r * 0.42f, cy + r * 0.34f)
                    close()
                }
                drawPath(p, color = fgColor)
                drawCircle(color = accentColor, radius = r * 0.14f, center = Offset(cx, cy - r * 0.08f))
            }
            CompanionAllyId.DAY_7 -> {
                // Acorn / Scroll / Thanh Môn Lệnh jade tablet
                val p = Path().apply {
                    moveTo(cx - r * 0.32f, cy - r * 0.42f)
                    lineTo(cx + r * 0.32f, cy - r * 0.42f)
                    lineTo(cx + r * 0.32f, cy + r * 0.42f)
                    lineTo(cx - r * 0.32f, cy + r * 0.42f)
                    close()
                }
                drawPath(p, color = fgColor, style = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Round))
                drawLine(accentColor, Offset(cx - r * 0.16f, cy - r * 0.14f), Offset(cx + r * 0.16f, cy - r * 0.14f), 1.6.dp.toPx(), StrokeCap.Round)
                drawLine(accentColor, Offset(cx - r * 0.16f, cy + r * 0.12f), Offset(cx + r * 0.16f, cy + r * 0.12f), 1.6.dp.toPx(), StrokeCap.Round)
            }
            CompanionAllyId.DAY_14_OR_K3 -> {
                // Night Owl / Watch Captain / Bắc Hướng Hoa crescent & flower
                drawCircle(color = fgColor, radius = r * 0.40f, center = Offset(cx - r * 0.06f, cy))
                drawCircle(color = accentColor, radius = r * 0.22f, center = Offset(cx + r * 0.20f, cy - r * 0.16f))
            }
            CompanionAllyId.DAY_30 -> {
                // Songbird / Scout Wing / Kim Nghiên swift arc
                val p = Path().apply {
                    moveTo(cx - r * 0.46f, cy + r * 0.18f)
                    quadraticTo(cx, cy - r * 0.50f, cx + r * 0.46f, cy - r * 0.08f)
                    quadraticTo(cx + r * 0.06f, cy + r * 0.12f, cx - r * 0.46f, cy + r * 0.18f)
                    close()
                }
                drawPath(p, color = fgColor)
                drawCircle(color = accentColor, radius = r * 0.13f, center = Offset(cx + r * 0.18f, cy - r * 0.18f))
            }
            CompanionAllyId.DAY_60 -> {
                // Hedgehog quill / Strategist fan / Ngô Huyền Thạch star-hex
                val inner = r * 0.20f
                val outer = r * 0.52f
                val star = Path().apply {
                    for (i in 0 until 6) {
                        val a1 = (i * 60.0 - 90.0) * PI / 180.0
                        val a2 = (i * 60.0 - 60.0) * PI / 180.0
                        val ox = cx + (cos(a1) * outer).toFloat()
                        val oy = cy + (sin(a1) * outer).toFloat()
                        val ix = cx + (cos(a2) * inner).toFloat()
                        val iy = cy + (sin(a2) * inner).toFloat()
                        if (i == 0) moveTo(ox, oy) else lineTo(ox, oy)
                        lineTo(ix, iy)
                    }
                    close()
                }
                drawPath(star, color = fgColor)
                drawCircle(color = accentColor, radius = r * 0.14f, center = Offset(cx, cy))
            }
            CompanionAllyId.DAY_90 -> {
                // Ancient Stag antlers / Grand Protector Crown / Toàn Minh Huân Celestial Crown
                val crown = Path().apply {
                    moveTo(cx - r * 0.44f, cy + r * 0.30f)
                    lineTo(cx - r * 0.44f, cy - r * 0.22f)
                    lineTo(cx - r * 0.16f, cy + r * 0.04f)
                    lineTo(cx, cy - r * 0.46f)
                    lineTo(cx + r * 0.16f, cy + r * 0.04f)
                    lineTo(cx + r * 0.44f, cy - r * 0.22f)
                    lineTo(cx + r * 0.44f, cy + r * 0.30f)
                    close()
                }
                drawPath(crown, color = accentColor)
                drawCircle(color = fgColor, radius = r * 0.14f, center = Offset(cx, cy + r * 0.10f))
            }
        }
    }
}
