package com.shifthealth.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shifthealth.app.R
import com.shifthealth.app.ui.theme.LocalGardenColors
import com.shifthealth.app.util.TimeFormatters

@Composable
fun StepProgressRing(
    steps: Int,
    goal: Int,
    modifier: Modifier = Modifier,
    ringSize: Dp = 200.dp,
    strokeWidth: Dp = 16.dp
) {
    val safeGoal = goal.coerceAtLeast(1)
    val rawFraction = (steps.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = rawFraction,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "step_progress"
    )
    val percent = ((steps.toFloat() / safeGoal.toFloat()) * 100f).toInt().coerceAtLeast(0)
    val goalReached = steps >= safeGoal

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)
    val successColor = LocalGardenColors.current.success

    Box(
        modifier = modifier.size(ringSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(ringSize)) {
            val strokePx = strokeWidth.toPx()
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            val topLeft = Offset(strokePx / 2f, strokePx / 2f)

            drawArc(
                color = trackColor,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Soft botanical green -> pastel pink gradient
            val activeBrush = if (goalReached) {
                Brush.sweepGradient(listOf(primary, successColor, secondary, primary))
            } else {
                Brush.sweepGradient(listOf(primary, secondary, primary))
            }

            if (animatedFraction > 0.005f) {
                drawArc(
                    brush = activeBrush,
                    startAngle = 135f,
                    sweepAngle = 270f * animatedFraction,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = TimeFormatters.formatNumber(steps),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.overview_steps_of_goal, TimeFormatters.formatNumber(safeGoal)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (goalReached) {
                    stringResource(R.string.overview_steps_completed, percent)
                } else {
                    stringResource(R.string.overview_steps_percent, percent)
                },
                style = MaterialTheme.typography.labelMedium,
                color = if (goalReached) successColor else primary
            )
        }
    }
}
