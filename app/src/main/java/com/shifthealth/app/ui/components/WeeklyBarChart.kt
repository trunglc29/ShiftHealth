package com.shifthealth.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.shifthealth.app.R
import com.shifthealth.app.ui.theme.LocalGardenColors

data class BarChartEntry(
    val label: String,
    val value: Float,
    val valueText: String,
    val highlight: Boolean = false
)

@Composable
fun WeeklyBarChart(
    entries: List<BarChartEntry>,
    targetValue: Float,
    barColor: Color,
    targetLabel: String,
    modifier: Modifier = Modifier,
    reachedColor: Color = LocalGardenColors.current.success
) {
    if (entries.isEmpty()) return

    val maxData = entries.maxOfOrNull { it.value } ?: 0f
    val maxScale = maxOf(maxData, targetValue * 1.15f, 1f)
    val outlineColor = MaterialTheme.colorScheme.outline
    val textMuted = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            entries.forEach { entry ->
                Text(
                    text = entry.valueText,
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    fontWeight = if (entry.highlight || entry.value >= targetValue) FontWeight.Bold else FontWeight.Medium,
                    color = if (entry.value >= targetValue && entry.value > 0f) reachedColor else textMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            val count = entries.size
            val slotWidth = size.width / count.toFloat()
            val barWidth = (slotWidth * 0.48f).coerceIn(14f, 44f)
            val corner = CornerRadius(12f, 12f)

            if (targetValue > 0f) {
                val targetRatio = (targetValue / maxScale).coerceIn(0f, 1f)
                val targetY = size.height * (1f - targetRatio)
                drawLine(
                    color = outlineColor,
                    start = Offset(0f, targetY),
                    end = Offset(size.width, targetY),
                    strokeWidth = 2.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                )
            }

            drawLine(
                color = outlineColor.copy(alpha = 0.7f),
                start = Offset(0f, size.height),
                end = Offset(size.width, size.height),
                strokeWidth = 2f
            )

            entries.forEachIndexed { index, entry ->
                val ratio = (entry.value / maxScale).coerceIn(0f, 1f)
                val barHeight = (size.height * ratio).coerceAtLeast(if (entry.value > 0f) 8f else 4f)
                val left = index * slotWidth + (slotWidth - barWidth) / 2f
                val top = size.height - barHeight

                val fill = when {
                    entry.value <= 0f -> outlineColor.copy(alpha = 0.55f)
                    entry.value >= targetValue -> reachedColor
                    entry.highlight -> barColor
                    else -> barColor.copy(alpha = 0.78f)
                }

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(fill, fill.copy(alpha = 0.62f)),
                        startY = top,
                        endY = size.height
                    ),
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = corner
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            entries.forEach { entry ->
                Text(
                    text = entry.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (entry.highlight) MaterialTheme.colorScheme.primary else textMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.stats_dashed_line_note, targetLabel),
                style = MaterialTheme.typography.labelSmall,
                color = textMuted
            )
        }
    }
}
