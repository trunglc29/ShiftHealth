package com.shifthealth.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.shifthealth.app.R
import com.shifthealth.app.data.local.SleepSessionEntity
import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.ui.ShiftHealthUiState
import com.shifthealth.app.ui.components.BarChartEntry
import com.shifthealth.app.ui.components.HealingMoonCard
import com.shifthealth.app.ui.components.PendingRestSessionsCard
import com.shifthealth.app.ui.components.SleepEditorDialog
import com.shifthealth.app.ui.components.SleepMilestoneBadgesCard
import com.shifthealth.app.ui.components.WeeklyBarChart
import com.shifthealth.app.ui.theme.LocalGardenColors
import com.shifthealth.app.util.TimeFormatters
import java.util.Locale

@Composable
fun StatisticsScreen(
    uiState: ShiftHealthUiState,
    onSaveSleepSession: (existingId: Long?, startMillis: Long, endMillis: Long, shift: ShiftType, note: String) -> Unit,
    onDeleteSleepSession: (SleepSessionEntity) -> Unit,
    onConfirmPendingSleep: (SleepSessionEntity) -> Unit,
    onDismissPendingSleep: (SleepSessionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val gardenColors = LocalGardenColors.current
    var showAddDialog by remember { mutableStateOf(false) }
    var editingSession by remember { mutableStateOf<SleepSessionEntity?>(null) }
    var deletingSession by remember { mutableStateOf<SleepSessionEntity?>(null) }

    val hourUnit = stringResource(R.string.unit_hour_short)

    val stepEntries = uiState.last7DaySteps.map { stat ->
        val shortText = when {
            stat.steps <= 0 -> "0"
            stat.steps >= 1000 -> String.format(Locale.US, "%.1fk", stat.steps / 1000f)
            else -> stat.steps.toString()
        }
        BarChartEntry(
            label = TimeFormatters.shortDayOfWeek(context, stat.date),
            value = stat.steps.toFloat(),
            valueText = shortText,
            highlight = stat.date == uiState.todayDate
        )
    }

    val sleepEntries = uiState.last7DaySleep.map { stat ->
        val hours = stat.totalMinutes / 60f
        val text = if (stat.totalMinutes <= 0) "0$hourUnit" else "${String.format(Locale.US, "%.1f", hours)}$hourUnit"
        BarChartEntry(
            label = TimeFormatters.shortDayOfWeek(context, stat.date),
            value = hours,
            valueText = text,
            highlight = stat.date == uiState.todayDate
        )
    }

    val avgSteps = if (uiState.last7DaySteps.isNotEmpty()) {
        uiState.last7DaySteps.sumOf { it.steps } / uiState.last7DaySteps.size
    } else 0
    val daysMetGoal = uiState.last7DaySteps.count { it.steps >= it.goal && it.goal > 0 }

    val nonZeroSleepDays = uiState.last7DaySleep.filter { it.totalMinutes > 0 }
    val avgSleepMinutes = if (nonZeroSleepDays.isNotEmpty()) {
        nonZeroSleepDays.sumOf { it.totalMinutes } / nonZeroSleepDays.size
    } else 0

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.stats_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = RoundedCornerShape(20.dp)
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
                                imageVector = Icons.Rounded.DirectionsWalk,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.stats_steps_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = stringResource(R.string.stats_steps_avg, TimeFormatters.formatNumber(avgSteps)),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    WeeklyBarChart(
                        entries = stepEntries,
                        targetValue = uiState.settings.stepGoal.toFloat(),
                        barColor = MaterialTheme.colorScheme.primary,
                        targetLabel = stringResource(
                            R.string.stats_steps_target_label,
                            TimeFormatters.formatNumber(uiState.settings.stepGoal)
                        )
                    )

                    Text(
                        text = stringResource(R.string.stats_steps_days_met, daysMetGoal),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (daysMetGoal >= 4) gardenColors.success else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = RoundedCornerShape(20.dp)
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
                                imageVector = Icons.Rounded.Bedtime,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.stats_sleep_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = if (avgSleepMinutes > 0) {
                                stringResource(
                                    R.string.stats_sleep_avg,
                                    TimeFormatters.formatDuration(context, avgSleepMinutes)
                                )
                            } else {
                                stringResource(R.string.stats_no_data)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    WeeklyBarChart(
                        entries = sleepEntries,
                        targetValue = 7f,
                        barColor = MaterialTheme.colorScheme.secondary,
                        targetLabel = stringResource(R.string.stats_sleep_target_label),
                        reachedColor = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item {
            HealingMoonCard(stats = uiState.sleepStreakStats)
        }

        item {
            SleepMilestoneBadgesCard(stats = uiState.sleepStreakStats)
        }

        if (uiState.pendingRestSessions.isNotEmpty()) {
            item {
                PendingRestSessionsCard(
                    pendingSessions = uiState.pendingRestSessions,
                    onConfirm = onConfirmPendingSleep,
                    onDismiss = onDismissPendingSleep
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.stats_sleep_history_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.stats_sleep_history_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledTonalButton(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.stats_add_manual))
                }
            }
        }

        if (uiState.sleepHistory.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.stats_no_sleep_sessions_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(
                                R.string.stats_no_sleep_sessions_body,
                                TimeFormatters.formatDuration(context, uiState.settings.sleepThresholdMinutes)
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(
                items = uiState.sleepHistory,
                key = { it.id }
            ) { session ->
                SleepSessionItemCard(
                    session = session,
                    onEdit = { editingSession = session },
                    onDelete = { deletingSession = session }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }

    if (showAddDialog) {
        SleepEditorDialog(
            initialSession = null,
            defaultShift = uiState.todayShift,
            onDismiss = { showAddDialog = false },
            onSave = { startMillis, endMillis, shift, note ->
                onSaveSleepSession(null, startMillis, endMillis, shift, note)
                showAddDialog = false
            }
        )
    }

    editingSession?.let { target ->
        SleepEditorDialog(
            initialSession = target,
            defaultShift = ShiftType.fromCode(target.shiftContext),
            onDismiss = { editingSession = null },
            onSave = { startMillis, endMillis, shift, note ->
                onSaveSleepSession(target.id, startMillis, endMillis, shift, note)
                editingSession = null
            }
        )
    }

    deletingSession?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingSession = null },
            title = { Text(stringResource(R.string.stats_delete_sleep_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.stats_delete_sleep_body,
                        TimeFormatters.formatTimeMillis(target.startTimeMillis),
                        TimeFormatters.formatTimeMillis(target.endTimeMillis),
                        TimeFormatters.formatDuration(context, target.durationMinutes)
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteSleepSession(target)
                    deletingSession = null
                }) {
                    Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.tertiary)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingSession = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun SleepSessionItemCard(
    session: SleepSessionEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val shift = ShiftType.fromCode(session.shiftContext)
    val startDate = TimeFormatters.formatDateMillis(session.startTimeMillis)
    val endDate = TimeFormatters.formatDateMillis(session.endTimeMillis)
    val dateDisplay = if (startDate == endDate) endDate else "$startDate → $endDate"

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = TimeFormatters.formatDuration(context, session.durationMinutes),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = stringResource(
                                if (session.isManual) R.string.stats_source_manual
                                else R.string.stats_source_auto
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    ShiftBadgePill(shift = shift)
                    if (session.isGoodSleep) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.sleep_good_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "${TimeFormatters.formatTimeMillis(session.startTimeMillis)} - " +
                        "${TimeFormatters.formatTimeMillis(session.endTimeMillis)} • $dateDisplay",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (session.note.isNotBlank()) {
                    Text(
                        text = session.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = stringResource(R.string.action_edit),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.action_delete),
                    tint = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}
