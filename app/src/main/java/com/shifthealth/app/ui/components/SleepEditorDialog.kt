package com.shifthealth.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.shifthealth.app.data.local.SleepSessionEntity
import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.ui.theme.RoseError
import com.shifthealth.app.ui.theme.TextSecondary
import com.shifthealth.app.util.TimeFormatters
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SleepEditorDialog(
    initialSession: SleepSessionEntity?,
    defaultShift: ShiftType,
    onDismiss: () -> Unit,
    onSave: (startMillis: Long, endMillis: Long, shift: ShiftType, note: String) -> Unit
) {
    val zone = remember { ZoneId.systemDefault() }
    val initialEndZdt = remember(initialSession) {
        if (initialSession != null) {
            Instant.ofEpochMilli(initialSession.endTimeMillis).atZone(zone)
        } else {
            Instant.now().atZone(zone)
        }
    }
    val initialStartZdt = remember(initialSession) {
        if (initialSession != null) {
            Instant.ofEpochMilli(initialSession.startTimeMillis).atZone(zone)
        } else {
            initialEndZdt.minusHours(6)
        }
    }

    var startDate by remember { mutableStateOf(initialStartZdt.toLocalDate()) }
    var startHour by remember { mutableIntStateOf(initialStartZdt.hour) }
    var startMinute by remember { mutableIntStateOf(initialStartZdt.minute) }

    var endDate by remember { mutableStateOf(initialEndZdt.toLocalDate()) }
    var endHour by remember { mutableIntStateOf(initialEndZdt.hour) }
    var endMinute by remember { mutableIntStateOf(initialEndZdt.minute) }

    var selectedShift by remember {
        mutableStateOf(
            if (initialSession != null) ShiftType.fromCode(initialSession.shiftContext) else defaultShift
        )
    }
    var note by remember { mutableStateOf(initialSession?.note ?: "") }

    var showStartDatePicker by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    val startMillis = startDate.atTime(LocalTime.of(startHour, startMinute))
        .atZone(zone).toInstant().toEpochMilli()
    val endMillis = endDate.atTime(LocalTime.of(endHour, endMinute))
        .atZone(zone).toInstant().toEpochMilli()
    val durationMinutes = ((endMillis - startMillis) / 60_000L).toInt()
    val isValid = durationMinutes in 15..(24 * 60)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialSession == null) "Thêm giấc ngủ thủ công" else "Chỉnh sửa giấc ngủ",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Thời điểm bắt đầu ngủ",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showStartDatePicker = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(TimeFormatters.formatDateFull(startDate))
                    }
                    OutlinedButton(
                        onClick = { showStartTimePicker = true },
                        modifier = Modifier.weight(0.8f)
                    ) {
                        Text(TimeFormatters.formatClock(startHour, startMinute))
                    }
                }

                Text(
                    text = "Thời điểm thức dậy",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showEndDatePicker = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(TimeFormatters.formatDateFull(endDate))
                    }
                    OutlinedButton(
                        onClick = { showEndTimePicker = true },
                        modifier = Modifier.weight(0.8f)
                    ) {
                        Text(TimeFormatters.formatClock(endHour, endMinute))
                    }
                }

                if (isValid) {
                    Text(
                        text = "Tổng thời gian ngủ: ${TimeFormatters.formatDuration(durationMinutes)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Text(
                        text = "Thời điểm thức dậy phải sau thời điểm bắt đầu (từ 15 phút đến 24 giờ).",
                        style = MaterialTheme.typography.bodySmall,
                        color = RoseError
                    )
                }

                Text(
                    text = "Ngữ cảnh ca làm",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ShiftType.entries.forEach { shift ->
                        FilterChip(
                            selected = selectedShift == shift,
                            onClick = { selectedShift = shift },
                            label = { Text(shift.shortLabel) }
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Ghi chú (tùy chọn)") },
                    placeholder = { Text("Ví dụ: Ngủ bù sau ca đêm") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = isValid,
                onClick = { onSave(startMillis, endMillis, selectedShift, note) }
            ) {
                Text("Lưu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )

    if (showStartDatePicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = startDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        startDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showStartDatePicker = false
                }) { Text("Chọn") }
            },
            dismissButton = {
                TextButton(onClick = { showStartDatePicker = false }) { Text("Hủy") }
            }
        ) {
            DatePicker(state = state)
        }
    }

    if (showEndDatePicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = endDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        endDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showEndDatePicker = false
                }) { Text("Chọn") }
            },
            dismissButton = {
                TextButton(onClick = { showEndDatePicker = false }) { Text("Hủy") }
            }
        ) {
            DatePicker(state = state)
        }
    }

    if (showStartTimePicker) {
        SimpleTimePickerDialog(
            title = "Chọn giờ bắt đầu ngủ",
            initialHour = startHour,
            initialMinute = startMinute,
            onDismiss = { showStartTimePicker = false },
            onConfirm = { h, m ->
                startHour = h
                startMinute = m
                showStartTimePicker = false
            }
        )
    }

    if (showEndTimePicker) {
        SimpleTimePickerDialog(
            title = "Chọn giờ thức dậy",
            initialHour = endHour,
            initialMinute = endMinute,
            onDismiss = { showEndTimePicker = false },
            onConfirm = { h, m ->
                endHour = h
                endMinute = m
                showEndTimePicker = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleTimePickerDialog(
    title: String,
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit
) {
    val state = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                TimePicker(state = state)
                Spacer(modifier = Modifier.height(4.dp))
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(state.hour, state.minute) }) {
                Text("Đồng ý")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}
