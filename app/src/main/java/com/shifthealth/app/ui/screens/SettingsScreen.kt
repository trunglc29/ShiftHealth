package com.shifthealth.app.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.shifthealth.app.model.BedtimeConfig
import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.ui.ShiftHealthUiState
import com.shifthealth.app.ui.components.SimpleTimePickerDialog
import com.shifthealth.app.ui.theme.AmberWarning
import com.shifthealth.app.ui.theme.EmeraldSuccess
import com.shifthealth.app.ui.theme.IndigoSleep
import com.shifthealth.app.ui.theme.OutlineDark
import com.shifthealth.app.ui.theme.SkyPrimary
import com.shifthealth.app.ui.theme.SurfaceDark
import com.shifthealth.app.ui.theme.SurfaceElevated
import com.shifthealth.app.ui.theme.TextSecondary
import com.shifthealth.app.ui.theme.shiftColor
import com.shifthealth.app.util.PermissionHelper
import com.shifthealth.app.util.TimeFormatters
import java.time.LocalDate
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: ShiftHealthUiState,
    onUpdateStepGoal: (Int) -> Unit,
    onUpdateSleepThreshold: (Int) -> Unit,
    onUpdateAutoRotation: (enabled: Boolean, anchorDate: LocalDate, anchorShift: ShiftType) -> Unit,
    onUpdateBedtime: (ShiftType, BedtimeConfig) -> Unit,
    onPermissionsChanged: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings = uiState.settings
    val permissions = uiState.permissions

    var stepSliderValue by remember(settings.stepGoal) {
        mutableFloatStateOf(settings.stepGoal.toFloat())
    }
    var editingBedtimeShift by remember { mutableStateOf<ShiftType?>(null) }

    val activityPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onPermissionsChanged()
        if (!granted) {
            PermissionHelper.openAppDetailsSettings(context)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onPermissionsChanged()
        if (!granted) {
            PermissionHelper.openNotificationSettings(context)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Cài đặt",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // 1. Step Goal Card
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                tint = SkyPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text("Mục tiêu bước chân / ngày", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "${TimeFormatters.formatNumber(stepSliderValue.roundToInt())} bước",
                            style = MaterialTheme.typography.titleSmall,
                            color = SkyPrimary
                        )
                    }

                    Slider(
                        value = stepSliderValue,
                        onValueChange = { raw ->
                            stepSliderValue = ((raw / 500f).roundToInt() * 500f).coerceIn(2000f, 20000f)
                        },
                        onValueChangeFinished = {
                            onUpdateStepGoal(stepSliderValue.roundToInt())
                        },
                        valueRange = 2000f..20000f,
                        steps = 35
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(6000, 8000, 10000, 12000).forEach { preset ->
                            FilterChip(
                                selected = settings.stepGoal == preset,
                                onClick = {
                                    stepSliderValue = preset.toFloat()
                                    onUpdateStepGoal(preset)
                                },
                                label = { Text("${preset / 1000}k") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 2. Sleep Threshold Card
        item {
            val thresholdOptions = listOf(120, 150, 180, 210, 240, 270, 300)
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = BorderStroke(1.dp, OutlineDark.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        Text("Ngưỡng nhận diện giấc ngủ", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "Tắt màn hình liên tục tối thiểu bao lâu (ngoài giờ ca làm việc) sẽ được tính là một giấc ngủ:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        thresholdOptions.forEach { mins ->
                            FilterChip(
                                selected = settings.sleepThresholdMinutes == mins,
                                onClick = { onUpdateSleepThreshold(mins) },
                                label = { Text(TimeFormatters.formatDuration(mins)) }
                            )
                        }
                    }
                }
            }
        }

        // 3. Auto Shift Rotation Card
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Autorenew,
                                contentDescription = null,
                                tint = SkyPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text("Tự động xoay vòng ca", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Xoay 3 ngày/ca (k1 → k2 → k3)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        Switch(
                            checked = settings.autoRotateEnabled,
                            onCheckedChange = { enabled ->
                                val baseShift = if (uiState.todayShift == ShiftType.OFF) {
                                    ShiftType.K1
                                } else {
                                    uiState.todayShift
                                }
                                onUpdateAutoRotation(enabled, uiState.todayDate, baseShift)
                            }
                        )
                    }

                    if (settings.autoRotateEnabled) {
                        Text(
                            text = "Bắt đầu chu kỳ 3 ngày từ hôm nay với ca:",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ShiftType.rotatingOrder.forEach { shift ->
                                val accent = shiftColor(shift)
                                val selected = settings.rotationAnchorShift == shift
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        onUpdateAutoRotation(true, uiState.todayDate, shift)
                                    },
                                    label = { Text(shift.fullLabel) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = accent.copy(alpha = 0.2f),
                                        selectedLabelColor = accent
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Preview next 7 days
                        Text(
                            text = "Dự kiến 7 ngày tới (vẫn có thể đổi tay ngày Nghỉ ở Tổng quan):",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            uiState.upcoming7DayShifts.forEach { (date, shift) ->
                                val accent = shiftColor(shift)
                                Surface(
                                    color = SurfaceElevated,
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = TimeFormatters.shortDayOfWeek(date),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = shift.shortLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = accent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Bedtime Reminders Per Shift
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Alarm,
                            contentDescription = null,
                            tint = SkyPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text("Giờ nhắc đi ngủ theo từng ca", style = MaterialTheme.typography.titleMedium)
                    }

                    ShiftType.entries.forEachIndexed { index, shift ->
                        val config = settings.bedtimeFor(shift)
                        if (index > 0) {
                            HorizontalDivider(color = OutlineDark.copy(alpha = 0.45f))
                        }
                        BedtimeShiftRow(
                            shift = shift,
                            config = config,
                            onToggle = { enabled ->
                                onUpdateBedtime(shift, config.copy(enabled = enabled))
                            },
                            onClickTime = { editingBedtimeShift = shift }
                        )
                    }
                }
            }
        }

        // 5. Permission Checklist & Xiaomi/HyperOS Optimization Guide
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = if (permissions.allCorePermissionsGranted) EmeraldSuccess else AmberWarning,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text("Kiểm tra quyền hoạt động", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Bắt buộc để đếm bước & nhắc ngủ chuẩn xác trên Android 14 / HyperOS",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    PermissionStatusRow(
                        title = "Hoạt động thể chất",
                        subtitle = "Đọc cảm biến đếm bước chân phần cứng (không dùng GPS)",
                        granted = permissions.activityRecognitionGranted,
                        onFix = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                activityPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                            } else {
                                PermissionHelper.openAppDetailsSettings(context)
                            }
                        }
                    )

                    HorizontalDivider(color = OutlineDark.copy(alpha = 0.4f))

                    PermissionStatusRow(
                        title = "Quyền Thông báo",
                        subtitle = "Hiển thị thanh bước chân cố định & chuông nhắc đi ngủ",
                        granted = permissions.postNotificationsGranted,
                        onFix = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                PermissionHelper.openNotificationSettings(context)
                            }
                        }
                    )

                    HorizontalDivider(color = OutlineDark.copy(alpha = 0.4f))

                    PermissionStatusRow(
                        title = "Báo thức chính xác",
                        subtitle = "Nhắc đi ngủ đúng phút kể cả khi máy ở chế độ ngủ sâu (Doze)",
                        granted = permissions.exactAlarmGranted,
                        onFix = { PermissionHelper.openExactAlarmSettings(context) }
                    )

                    HorizontalDivider(color = OutlineDark.copy(alpha = 0.4f))

                    PermissionStatusRow(
                        title = "Bỏ tối ưu hóa pin",
                        subtitle = "Ngăn hệ thống đóng dịch vụ đếm bước và nhận diện giấc ngủ",
                        granted = permissions.ignoringBatteryOptimizations,
                        onFix = { PermissionHelper.openBatteryOptimizationSettings(context) }
                    )

                    // HyperOS / Xiaomi dedicated reminder box
                    Surface(
                        color = SkyPrimary.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, SkyPrimary.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BatteryChargingFull,
                                    contentDescription = null,
                                    tint = SkyPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Thiết lập riêng cho Xiaomi / Redmi (HyperOS)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SkyPrimary
                                )
                            }

                            Text(
                                text = "• Tự khởi chạy (Autostart): Bật cho ShiftHealth để ứng dụng tự khôi phục số bước và lịch nhắc sau khi khởi động lại máy.\n" +
                                    "• Khóa đa nhiệm: Mở màn hình Ứng dụng gần đây → nhấn giữ thẻ ShiftHealth → chọn biểu tượng Ổ khóa để HyperOS không dọn khỏi bộ nhớ.\n" +
                                    "• Tiết kiệm pin HyperOS: Vào Thông tin ứng dụng → Tiết kiệm pin → chọn \"Không hạn chế\".",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = { PermissionHelper.openXiaomiAutostartSettings(context) },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Text("Mở Tự khởi chạy", style = MaterialTheme.typography.labelMedium)
                                }
                                OutlinedButton(
                                    onClick = { PermissionHelper.openAppDetailsSettings(context) },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Text("Thông tin ứng dụng", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }

    editingBedtimeShift?.let { shift ->
        val current = settings.bedtimeFor(shift)
        SimpleTimePickerDialog(
            title = "Giờ nhắc ngủ • ${shift.fullLabel}",
            initialHour = current.hour,
            initialMinute = current.minute,
            onDismiss = { editingBedtimeShift = null },
            onConfirm = { h, m ->
                onUpdateBedtime(shift, current.copy(hour = h, minute = m))
                editingBedtimeShift = null
            }
        )
    }
}

@Composable
private fun BedtimeShiftRow(
    shift: ShiftType,
    config: BedtimeConfig,
    onToggle: (Boolean) -> Unit,
    onClickTime: () -> Unit
) {
    val accent = shiftColor(shift)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = shift.fullLabel,
                style = MaterialTheme.typography.titleSmall,
                color = accent
            )
            Text(
                text = shift.bedtimeDescription,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
        OutlinedButton(
            onClick = onClickTime,
            enabled = config.enabled,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = TimeFormatters.formatClock(config.hour, config.minute),
                style = MaterialTheme.typography.titleSmall
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = config.enabled,
            onCheckedChange = onToggle
        )
    }
}

@Composable
private fun PermissionStatusRow(
    title: String,
    subtitle: String,
    granted: Boolean,
    onFix: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
            contentDescription = null,
            tint = if (granted) EmeraldSuccess else AmberWarning,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall
                )
                Surface(
                    color = (if (granted) EmeraldSuccess else AmberWarning).copy(alpha = 0.16f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (granted) "Đã cấp" else "Chưa cấp",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (granted) EmeraldSuccess else AmberWarning,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
        if (!granted) {
            TextButton(onClick = onFix) {
                Text("Cấp ngay", color = SkyPrimary)
            }
        } else {
            TextButton(onClick = onFix) {
                Text("Mở", color = TextSecondary)
            }
        }
    }
}
