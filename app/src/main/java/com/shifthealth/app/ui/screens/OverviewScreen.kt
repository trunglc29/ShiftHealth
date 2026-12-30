package com.shifthealth.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.shifthealth.app.R
import com.shifthealth.app.data.local.SleepSessionEntity
import com.shifthealth.app.domain.BedtimeScheduler
import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.ui.ShiftHealthUiState
import com.shifthealth.app.ui.components.HealingMoonCard
import com.shifthealth.app.ui.components.OverviewBotanicalAccent
import com.shifthealth.app.ui.components.PendingRestSessionsCard
import com.shifthealth.app.ui.components.StepProgressRing
import com.shifthealth.app.ui.theme.LocalGardenColors
import com.shifthealth.app.ui.theme.shiftColor
import com.shifthealth.app.util.TimeFormatters
import java.time.LocalDate
import java.util.Locale

@Composable
fun OverviewScreen(
    uiState: ShiftHealthUiState,
    isDarkTheme: Boolean,
    onQuickToggleTheme: () -> Unit,
    onSelectShift: (LocalDate, ShiftType) -> Unit,
    onOpenSettingsPermissions: () -> Unit,
    onOpenStatistics: () -> Unit,
    onSkipNextBedtime: () -> Unit,
    onUpdateTodaySteps: (Int) -> Unit,
    onConfirmPendingSleep: (SleepSessionEntity) -> Unit,
    onDismissPendingSleep: (SleepSessionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val gardenColors = LocalGardenColors.current
    val today = uiState.todayDate
    val tomorrow = today.plusDays(1)
    val estimatedKm = String.format(Locale.US, "%.2f", uiState.todaySteps * 0.00075)
    val estimatedKcal = (uiState.todaySteps * 0.04).toInt()
    var showEditStepsDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Botanical Welcome Header + 1-Tap Light/Dark Toggle
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = gardenColors.softGreenSurface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        OverviewBotanicalAccent()
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(
                                    R.string.overview_today_header,
                                    TimeFormatters.shortDayOfWeek(context, today),
                                    TimeFormatters.formatDateFull(today)
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ShiftBadgePill(shift = uiState.todayShift)
                        FilledTonalIconButton(
                            onClick = onQuickToggleTheme,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = stringResource(R.string.theme_quick_toggle_desc),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        if (!uiState.permissions.allCorePermissionsGranted) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.overview_perm_banner_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = stringResource(R.string.overview_perm_banner_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        TextButton(onClick = onOpenSettingsPermissions) {
                            Text(
                                stringResource(R.string.action_check),
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { showEditStepsDialog = true }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DirectionsWalk,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.overview_steps_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = { showEditStepsDialog = true },
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = stringResource(R.string.steps_edit_content_desc),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    StepProgressRing(
                        steps = uiState.todaySteps,
                        goal = uiState.settings.stepGoal
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        MiniMetric(
                            label = stringResource(R.string.overview_est_distance),
                            value = "$estimatedKm km"
                        )
                        MiniMetric(
                            label = stringResource(R.string.overview_est_calories),
                            value = "$estimatedKcal kcal"
                        )
                    }

                    if (!uiState.permissions.hasStepCounterSensor) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.overview_no_step_sensor),
                            style = MaterialTheme.typography.bodySmall,
                            color = gardenColors.warning
                        )
                    }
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
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = shiftColor(uiState.todayShift),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.overview_quick_shift_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(
                            color = gardenColors.softGreenSurface,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = stringResource(
                                    if (uiState.settings.autoRotateEnabled) R.string.overview_mode_auto
                                    else R.string.overview_mode_manual
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    ShiftQuickPickerRow(
                        title = stringResource(R.string.overview_shift_today, TimeFormatters.formatDateShort(today)),
                        selectedShift = uiState.todayShift,
                        onSelect = { shift -> onSelectShift(today, shift) }
                    )

                    ShiftQuickPickerRow(
                        title = stringResource(R.string.overview_shift_tomorrow, TimeFormatters.formatDateShort(tomorrow)),
                        selectedShift = uiState.tomorrowShift,
                        onSelect = { shift -> onSelectShift(tomorrow, shift) }
                    )
                }
            }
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
            val latestSleep = uiState.latestSleep
            Card(
                colors = CardDefaults.cardColors(containerColor = gardenColors.softPinkSurface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                text = stringResource(R.string.overview_latest_sleep_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        TextButton(onClick = onOpenStatistics) {
                            Text(stringResource(R.string.action_detail))
                        }
                    }

                    if (latestSleep != null) {
                        val shiftCtx = ShiftType.fromCode(latestSleep.shiftContext)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = TimeFormatters.formatDuration(context, latestSleep.durationMinutes),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    if (latestSleep.isGoodSleep) {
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
                                    text = "${TimeFormatters.formatTimeMillis(latestSleep.startTimeMillis)} - " +
                                        "${TimeFormatters.formatTimeMillis(latestSleep.endTimeMillis)} • " +
                                        TimeFormatters.formatDateMillis(latestSleep.endTimeMillis),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            ShiftBadgePill(shift = shiftCtx)
                        }
                    } else {
                        Text(
                            text = stringResource(
                                R.string.overview_no_sleep_yet,
                                TimeFormatters.formatDuration(context, uiState.settings.sleepThresholdMinutes)
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            HealingMoonCard(stats = uiState.sleepStreakStats)
        }

        item {
            val nextBedtime = uiState.nextBedtime
            val skipUntil = uiState.settings.skipNextBedtimeReminderUntil
            val isCurrentlySkipped = skipUntil > System.currentTimeMillis()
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
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Alarm,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.overview_next_bedtime_title),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (nextBedtime != null) {
                                Text(
                                    text = TimeFormatters.formatRelativeDayLabel(context, nextBedtime.triggerAt, today),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                val reasonLabel = when (nextBedtime.reason) {
                                    BedtimeScheduler.REASON_BUFFER_K3 -> stringResource(R.string.bedtime_reason_buffer_k3)
                                    BedtimeScheduler.REASON_TIGHT_K2_K1 -> stringResource(R.string.bedtime_reason_tight_k2_k1)
                                    else -> "${stringResource(nextBedtime.shiftType.bedtimeDescRes)} (${stringResource(nextBedtime.shiftType.shortLabelRes)})"
                                }
                                Text(
                                    text = reasonLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = shiftColor(nextBedtime.shiftType)
                                )
                            } else {
                                Text(
                                    text = stringResource(R.string.overview_all_reminders_off),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (isCurrentlySkipped) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.bedtime_skipped_until_badge,
                                    TimeFormatters.formatTimeMillis(skipUntil)
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onSkipNextBedtime,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsOff,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.bedtime_sleep_now_btn),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        FilledTonalButton(
                            onClick = onOpenSettingsPermissions,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                stringResource(R.string.overview_adjust_time),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }

    if (showEditStepsDialog) {
        EditTodayStepsDialog(
            currentSteps = uiState.todaySteps,
            onDismiss = { showEditStepsDialog = false },
            onSave = { newSteps ->
                onUpdateTodaySteps(newSteps)
                showEditStepsDialog = false
            }
        )
    }
}

@Composable
private fun EditTodayStepsDialog(
    currentSteps: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var inputText by remember(currentSteps) { mutableStateOf(currentSteps.toString()) }
    val parsed = inputText.trim().toIntOrNull()
    val isValid = parsed != null && parsed in 0..200_000

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.steps_edit_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.steps_edit_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { raw ->
                        if (raw.length <= 6 && raw.all { it.isDigit() }) {
                            inputText = raw
                        }
                    },
                    label = { Text(stringResource(R.string.steps_edit_field_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (!isValid && inputText.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.steps_edit_invalid),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
                OutlinedButton(
                    onClick = { inputText = "0" },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.steps_edit_reset_zero))
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = isValid,
                onClick = { parsed?.let { onSave(it) } }
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun MiniMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ShiftQuickPickerRow(
    title: String,
    selectedShift: ShiftType,
    onSelect: (ShiftType) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(selectedShift.timeRangeRes),
                style = MaterialTheme.typography.labelMedium,
                color = shiftColor(selectedShift)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ShiftType.entries.forEach { shift ->
                val isSelected = shift == selectedShift
                val accent = shiftColor(shift)
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(shift) },
                    label = {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(shift.shortLabelRes),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent.copy(alpha = 0.18f),
                        selectedLabelColor = accent,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = MaterialTheme.colorScheme.outline,
                        selectedBorderColor = accent,
                        selectedBorderWidth = 1.dp
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun ShiftBadgePill(
    shift: ShiftType,
    modifier: Modifier = Modifier
) {
    val accent = shiftColor(shift)
    Surface(
        color = accent.copy(alpha = 0.15f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Text(
            text = stringResource(shift.fullLabelRes),
            style = MaterialTheme.typography.labelMedium,
            color = accent,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}
