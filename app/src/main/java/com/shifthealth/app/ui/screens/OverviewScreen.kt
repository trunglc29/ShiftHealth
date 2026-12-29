package com.shifthealth.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.ui.ShiftHealthUiState
import com.shifthealth.app.ui.components.StepProgressRing
import com.shifthealth.app.ui.theme.AmberWarning
import com.shifthealth.app.ui.theme.IndigoSleep
import com.shifthealth.app.ui.theme.OutlineDark
import com.shifthealth.app.ui.theme.SkyPrimary
import com.shifthealth.app.ui.theme.SurfaceDark
import com.shifthealth.app.ui.theme.SurfaceElevated
import com.shifthealth.app.ui.theme.TextSecondary
import com.shifthealth.app.ui.theme.shiftColor
import com.shifthealth.app.util.TimeFormatters
import java.time.LocalDate
import java.util.Locale

@Composable
fun OverviewScreen(
    uiState: ShiftHealthUiState,
    onSelectShift: (LocalDate, ShiftType) -> Unit,
    onOpenSettingsPermissions: () -> Unit,
    onOpenStatistics: () -> Unit,
    modifier: Modifier = Modifier
) {
    val today = uiState.todayDate
    val tomorrow = today.plusDays(1)
    val estimatedKm = String.format(Locale.US, "%.2f", uiState.todaySteps * 0.00075)
    val estimatedKcal = (uiState.todaySteps * 0.04).toInt()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ShiftHealth",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Hôm nay, ${TimeFormatters.shortDayOfWeek(today)} ${TimeFormatters.formatDateFull(today)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                ShiftBadgePill(shift = uiState.todayShift)
            }
        }

        // Permission warning banner if any critical permission is missing
        if (!uiState.permissions.allCorePermissionsGranted) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = AmberWarning.copy(alpha = 0.12f)
                    ),
                    border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(16.dp)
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
                            tint = AmberWarning,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Chưa cấp đủ quyền chạy nền",
                                style = MaterialTheme.typography.titleSmall,
                                color = AmberWarning
                            )
                            Text(
                                text = "Cấp quyền cảm biến, báo thức & pin để chạy ổn định trên HyperOS.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        TextButton(onClick = onOpenSettingsPermissions) {
                            Text("Kiểm tra", color = AmberWarning)
                        }
                    }
                }
            }
        }

        // Step Progress Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = BorderStroke(1.dp, OutlineDark.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DirectionsWalk,
                            contentDescription = null,
                            tint = SkyPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Bước chân hôm nay",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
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
                        MiniMetric(label = "Quãng đường ước tính", value = "$estimatedKm km")
                        MiniMetric(label = "Tiêu hao ước tính", value = "$estimatedKcal kcal")
                    }

                    if (!uiState.permissions.hasStepCounterSensor) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Thiết bị này không có cảm biến đếm bước phần cứng.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberWarning
                        )
                    }
                }
            }
        }

        // Quick Shift Selector Card (Today & Tomorrow)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = BorderStroke(1.dp, OutlineDark.copy(alpha = 0.7f)),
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
                                text = "Lịch làm việc nhanh",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Surface(
                            color = SurfaceElevated,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (uiState.settings.autoRotateEnabled) "Tự xoay 3 ngày/ca" else "Chọn thủ công",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    ShiftQuickPickerRow(
                        title = "Hôm nay (${TimeFormatters.formatDateShort(today)})",
                        selectedShift = uiState.todayShift,
                        onSelect = { shift -> onSelectShift(today, shift) }
                    )

                    ShiftQuickPickerRow(
                        title = "Ngày mai (${TimeFormatters.formatDateShort(tomorrow)})",
                        selectedShift = uiState.tomorrowShift,
                        onSelect = { shift -> onSelectShift(tomorrow, shift) }
                    )
                }
            }
        }

        // Latest Sleep Card
        item {
            val latestSleep = uiState.latestSleep
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = BorderStroke(1.dp, OutlineDark.copy(alpha = 0.7f)),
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
                                tint = IndigoSleep,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Giấc ngủ gần nhất",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        TextButton(onClick = onOpenStatistics) {
                            Text("Chi tiết")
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
                                Text(
                                    text = TimeFormatters.formatDuration(latestSleep.durationMinutes),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = IndigoSleep
                                )
                                Text(
                                    text = "${TimeFormatters.formatTimeMillis(latestSleep.startTimeMillis)} - " +
                                        "${TimeFormatters.formatTimeMillis(latestSleep.endTimeMillis)} • " +
                                        TimeFormatters.formatDateMillis(latestSleep.endTimeMillis),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                            ShiftBadgePill(shift = shiftCtx)
                        }
                    } else {
                        Text(
                            text = "Chưa ghi nhận giấc ngủ nào. Khi bạn tắt màn hình từ " +
                                "${TimeFormatters.formatDuration(uiState.settings.sleepThresholdMinutes)} trở lên ngoài giờ làm việc, ứng dụng sẽ tự động ghi nhận.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Next Bedtime Reminder Card
        item {
            val nextBedtime = uiState.nextBedtime
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = BorderStroke(1.dp, OutlineDark.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(SkyPrimary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Alarm,
                            contentDescription = null,
                            tint = SkyPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Nhắc đi ngủ kế tiếp",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary
                        )
                        if (nextBedtime != null) {
                            Text(
                                text = TimeFormatters.formatRelativeDayLabel(nextBedtime.triggerAt, today),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${nextBedtime.reason} (${nextBedtime.shiftType.shortLabel})",
                                style = MaterialTheme.typography.bodySmall,
                                color = shiftColor(nextBedtime.shiftType)
                            )
                        } else {
                            Text(
                                text = "Đang tắt tất cả lịch nhắc",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextSecondary
                            )
                        }
                    }
                    FilledTonalButton(
                        onClick = onOpenSettingsPermissions,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Chỉnh giờ", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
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
            color = TextSecondary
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
                text = selectedShift.timeRange,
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
                                text = shift.shortLabel,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent.copy(alpha = 0.22f),
                        selectedLabelColor = accent,
                        containerColor = SurfaceElevated,
                        labelColor = TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = OutlineDark,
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
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Text(
            text = shift.fullLabel,
            style = MaterialTheme.typography.labelMedium,
            color = accent,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}
