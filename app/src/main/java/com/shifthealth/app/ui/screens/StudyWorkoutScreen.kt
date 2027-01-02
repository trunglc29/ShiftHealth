package com.shifthealth.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shifthealth.app.R
import com.shifthealth.app.domain.DailyChecklistTask
import com.shifthealth.app.domain.GistSyncResult
import com.shifthealth.app.domain.IeltsRoadmapEngine
import com.shifthealth.app.model.ShortcutCategory
import com.shifthealth.app.model.ShortcutItem
import com.shifthealth.app.model.ShortcutType
import com.shifthealth.app.ui.ShiftHealthUiState
import com.shifthealth.app.ui.theme.LocalGardenColors
import com.shifthealth.app.ui.theme.shiftColor
import com.shifthealth.app.util.ShortcutLaunchOutcome
import com.shifthealth.app.util.ShortcutLauncher
import java.time.LocalDate
import java.util.UUID

@Composable
fun StudyWorkoutScreen(
    uiState: ShiftHealthUiState,
    onUpdateRoadmapStage: (Int) -> Unit,
    onUpdateDayTypeOverride: (String?) -> Unit,
    onToggleRoadmapMilestone: (String) -> Unit,
    onToggleDailyTask: (LocalDate, String, ShortcutCategory) -> Unit,
    onUpsertShortcut: (ShortcutItem) -> Unit,
    onDeleteShortcut: (String) -> Unit,
    onMoveShortcut: (String, Boolean) -> Unit,
    onSyncGistNow: ((Result<GistSyncResult>) -> Unit) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val gardenColors = LocalGardenColors.current
    val settings = uiState.settings
    val today = uiState.todayDate
    val todayIso = today.toString()

    var selectedArea by remember { mutableStateOf(ShortcutCategory.ENGLISH) }
    var isSyncing by remember { mutableStateOf(false) }

    // Shortcut editor / PDF re-pick dialog states
    var editingShortcut by remember { mutableStateOf<ShortcutItem?>(null) }
    var isCreatingNew by remember { mutableStateOf(false) }
    var missingPdfShortcut by remember { mutableStateOf<ShortcutItem?>(null) }
    var pdfPickTarget by remember { mutableStateOf<ShortcutItem?>(null) }
    var copyPdfSafeOnPick by remember { mutableStateOf(true) }

    val shortcuts = remember(settings.shortcuts) {
        if (settings.shortcuts.isEmpty()) IeltsRoadmapEngine.defaultShortcuts() else settings.shortcuts
    }
    val englishShortcuts = remember(shortcuts) {
        shortcuts.filter { it.category == ShortcutCategory.ENGLISH }.sortedBy { it.sortOrder }
    }
    val workoutShortcuts = remember(shortcuts) {
        shortcuts.filter { it.category == ShortcutCategory.WORKOUT }.sortedBy { it.sortOrder }
    }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        val target = pdfPickTarget
        pdfPickTarget = null
        if (uri != null && target != null) {
            ShortcutLauncher.takePersistablePdfPermission(context, uri)
            val safeCopyPath = if (copyPdfSafeOnPick) {
                ShortcutLauncher.copyPdfToInternalSafeStorage(context, uri, target.id).orEmpty()
            } else {
                ""
            }
            val updated = target.copy(
                type = ShortcutType.LOCAL_PDF,
                targetValue = uri.toString(),
                copiedInternalPath = safeCopyPath
            )
            onUpsertShortcut(updated)
            if (editingShortcut?.id == target.id) {
                editingShortcut = updated
            }
            onShowMessage(context.getString(R.string.shortcut_pdf_saved_msg))
        }
    }

    fun launchShortcutItem(item: ShortcutItem) {
        when (val outcome = ShortcutLauncher.openShortcut(context, item)) {
            ShortcutLaunchOutcome.Launched -> Unit
            is ShortcutLaunchOutcome.PdfMissingOrRevoked -> {
                missingPdfShortcut = outcome.item
            }
            is ShortcutLaunchOutcome.AppNotInstalled -> {
                onShowMessage(context.getString(R.string.shortcut_app_not_installed, item.title))
                isCreatingNew = false
                editingShortcut = item
            }
            is ShortcutLaunchOutcome.Failed -> {
                onShowMessage(outcome.message)
            }
        }
    }

    fun launchById(shortcutId: String) {
        val found = shortcuts.firstOrNull { it.id == shortcutId }
        if (found != null) {
            launchShortcutItem(found)
        } else {
            onShowMessage(context.getString(R.string.shortcut_not_found_msg))
        }
    }

    val roadmap = settings.roadmap
    val activeStageDef = IeltsRoadmapEngine.stages.firstOrNull { it.stage == roadmap.currentStage }
        ?: IeltsRoadmapEngine.stages.first()
    val englishPlan = remember(today, uiState.todayShift, uiState.yesterdayShift, roadmap.currentStage, roadmap.dayTypeOverride) {
        IeltsRoadmapEngine.buildEnglishDailyPlan(
            date = today,
            todayShift = uiState.todayShift,
            yesterdayShift = uiState.yesterdayShift,
            stage = roadmap.currentStage,
            dayTypeOverride = roadmap.dayTypeOverride
        )
    }
    val workoutTasks = remember(uiState.todayShift) {
        IeltsRoadmapEngine.buildWorkoutDailyTasks(uiState.todayShift)
    }

    val todayLog = settings.dailyLogs[todayIso]
    val englishDoneIds = todayLog?.englishDoneIds ?: emptySet()
    val workoutDoneIds = todayLog?.workoutDoneIds ?: emptySet()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + Shift Badge + Event-Driven Gist Sync Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.study_screen_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    val shiftAccent = shiftColor(uiState.todayShift)
                    Text(
                        text = "${stringResource(uiState.todayShift.fullLabelRes)} (${stringResource(uiState.todayShift.timeRangeRes)})",
                        style = MaterialTheme.typography.labelMedium,
                        color = shiftAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (settings.gistSync.isConfigured) {
                    FilledTonalButton(
                        enabled = !isSyncing,
                        onClick = {
                            isSyncing = true
                            onSyncGistNow { res ->
                                isSyncing = false
                                res.onSuccess { info ->
                                    onShowMessage(
                                        context.getString(R.string.gist_sync_success_short, info.mergedDaysCount)
                                    )
                                }.onFailure { err ->
                                    onShowMessage(err.localizedMessage ?: "Sync error")
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(stringResource(R.string.gist_sync_btn_short), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Strict Area Separator: ENGLISH vs WORKOUT
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val engSelected = selectedArea == ShortcutCategory.ENGLISH
                    val woSelected = selectedArea == ShortcutCategory.WORKOUT
                    Surface(
                        color = if (engSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedArea = ShortcutCategory.ENGLISH }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = null,
                                tint = if (engSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.study_area_english),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (engSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        color = if (woSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedArea = ShortcutCategory.WORKOUT }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FitnessCenter,
                                contentDescription = null,
                                tint = if (woSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.study_area_workout),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (woSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        if (selectedArea == ShortcutCategory.ENGLISH) {
            // ==================== AREA 1A: PURE IELTS 6.5 (3-STAGE ROADMAP) ====================
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(20.dp)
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
                                Text(
                                    text = stringResource(R.string.ielts_roadmap_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = stringResource(R.string.ielts_roadmap_target_sub),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "${activeStageDef.levelRange} · ${activeStageDef.weeksRange}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // 3 Stage Selector Chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IeltsRoadmapEngine.stages.forEach { st ->
                                val isCurrent = roadmap.currentStage == st.stage
                                FilterChip(
                                    selected = isCurrent,
                                    onClick = { onUpdateRoadmapStage(st.stage) },
                                    label = {
                                        Text(
                                            text = stringResource(R.string.ielts_stage_chip, st.stage),
                                            maxLines = 1
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Surface(
                            color = gardenColors.softGreenSurface,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = activeStageDef.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = activeStageDef.focusSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        val stageDoneCount = activeStageDef.milestones.count { it.id in roadmap.checkedMilestones }
                        val stageProgress = if (activeStageDef.milestones.isNotEmpty()) {
                            stageDoneCount.toFloat() / activeStageDef.milestones.size.toFloat()
                        } else 0f

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.ielts_graduation_criteria_title),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$stageDoneCount/${activeStageDef.milestones.size}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (stageDoneCount == activeStageDef.milestones.size) gardenColors.success else MaterialTheme.colorScheme.primary
                            )
                        }

                        LinearProgressIndicator(
                            progress = { stageProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = if (stageDoneCount == activeStageDef.milestones.size) gardenColors.success else MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primaryContainer
                        )

                        activeStageDef.milestones.forEach { m ->
                            val checked = m.id in roadmap.checkedMilestones
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onToggleRoadmapMilestone(m.id) }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { onToggleRoadmapMilestone(m.id) }
                                )
                                Text(
                                    text = m.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                    textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // ==================== AREA 1B: TODAY'S ENGLISH CHECKLIST ====================
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (englishPlan.isSleepProtectionMode) gardenColors.warning.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                    ),
                    shape = RoundedCornerShape(20.dp)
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
                                Text(
                                    text = stringResource(R.string.english_today_checklist_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = englishPlan.windowHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (englishPlan.isSleepProtectionMode) gardenColors.warning else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Surface(
                                color = if (englishPlan.isSleepProtectionMode) gardenColors.warning.copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (englishPlan.isSleepProtectionMode) {
                                        Icon(
                                            imageVector = Icons.Rounded.NightsStay,
                                            contentDescription = null,
                                            tint = gardenColors.warning,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                    Text(
                                        text = englishPlan.totalDurationLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (englishPlan.isSleepProtectionMode) gardenColors.warning else MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }

                        // Quick Day A <-> Day B toggle (for K1 / K2 shifts)
                        if (!englishPlan.isSleepProtectionMode) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (englishPlan.effectiveDayType == "A") {
                                        stringResource(R.string.english_day_a_label)
                                    } else {
                                        stringResource(R.string.english_day_b_label)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = {
                                        val next = if (englishPlan.effectiveDayType == "A") "B" else "A"
                                        onUpdateDayTypeOverride(next)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.english_swap_day_ab), style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                        englishPlan.tasks.forEach { task ->
                            val isDone = task.id in englishDoneIds
                            ChecklistTaskRow(
                                task = task,
                                checked = isDone,
                                onToggle = { onToggleDailyTask(today, task.id, ShortcutCategory.ENGLISH) },
                                onOpenPrimary = { launchById(task.primaryShortcutId) },
                                onOpenSecondary = task.secondaryShortcutId?.let { secId -> { launchById(secId) } },
                                primaryLabel = shortcuts.firstOrNull { it.id == task.primaryShortcutId }?.title ?: "Mở",
                                secondaryLabel = task.secondaryShortcutId?.let { secId ->
                                    shortcuts.firstOrNull { it.id == secId }?.title
                                }
                            )
                        }
                    }
                }
            }

            // ==================== AREA 1C: ENGLISH SHORTCUTS & PDF LIBRARY ====================
            item {
                ShortcutLibrarySectionCard(
                    title = stringResource(R.string.shortcuts_english_library_title),
                    subtitle = stringResource(R.string.shortcuts_english_library_sub),
                    addButtonLabel = stringResource(R.string.shortcuts_add_english_btn),
                    items = englishShortcuts,
                    onOpen = { launchShortcutItem(it) },
                    onEdit = {
                        isCreatingNew = false
                        editingShortcut = it
                    },
                    onMoveUp = { onMoveShortcut(it.id, true) },
                    onMoveDown = { onMoveShortcut(it.id, false) },
                    onDelete = { onDeleteShortcut(it.id) },
                    onAddNew = {
                        isCreatingNew = true
                        editingShortcut = ShortcutItem(
                            id = "eng-${UUID.randomUUID().toString().take(8)}",
                            category = ShortcutCategory.ENGLISH,
                            title = "",
                            type = ShortcutType.LOCAL_PDF,
                            targetValue = "",
                            sortOrder = englishShortcuts.size
                        )
                    }
                )
            }
        } else {
            // ==================== AREA 2A: WORKOUT CHECKLIST (SEPARATE) ====================
            item {
                val weeklyGoal = settings.workoutWeeklyGoal.coerceAtLeast(1)
                val weekProgress = (uiState.weeklyWorkoutsDone.toFloat() / weeklyGoal.toFloat()).coerceIn(0f, 1f)
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(20.dp)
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
                                Text(
                                    text = stringResource(R.string.workout_area_today_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = stringResource(uiState.todayRecommendedWorkout.titleRes),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = if (uiState.isWorkoutDoneToday) gardenColors.success.copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.workout_week_progress_pill,
                                        uiState.weeklyWorkoutsDone,
                                        weeklyGoal
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (uiState.isWorkoutDoneToday) gardenColors.success else MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { weekProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = gardenColors.success,
                            trackColor = MaterialTheme.colorScheme.primaryContainer
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                        workoutTasks.forEach { task ->
                            val isDone = task.id in workoutDoneIds
                            ChecklistTaskRow(
                                task = task,
                                checked = isDone,
                                onToggle = { onToggleDailyTask(today, task.id, ShortcutCategory.WORKOUT) },
                                onOpenPrimary = { launchById(task.primaryShortcutId) },
                                onOpenSecondary = null,
                                primaryLabel = shortcuts.firstOrNull { it.id == task.primaryShortcutId }?.title ?: "Mở PDF",
                                secondaryLabel = null
                            )
                        }
                    }
                }
            }

            // ==================== AREA 2B: WORKOUT SHORTCUTS & PDF LIBRARY ====================
            item {
                ShortcutLibrarySectionCard(
                    title = stringResource(R.string.shortcuts_workout_library_title),
                    subtitle = stringResource(R.string.shortcuts_workout_library_sub),
                    addButtonLabel = stringResource(R.string.shortcuts_add_workout_btn),
                    items = workoutShortcuts,
                    onOpen = { launchShortcutItem(it) },
                    onEdit = {
                        isCreatingNew = false
                        editingShortcut = it
                    },
                    onMoveUp = { onMoveShortcut(it.id, true) },
                    onMoveDown = { onMoveShortcut(it.id, false) },
                    onDelete = { onDeleteShortcut(it.id) },
                    onAddNew = {
                        isCreatingNew = true
                        editingShortcut = ShortcutItem(
                            id = "wo-${UUID.randomUUID().toString().take(8)}",
                            category = ShortcutCategory.WORKOUT,
                            title = "",
                            type = ShortcutType.LOCAL_PDF,
                            targetValue = "",
                            sortOrder = workoutShortcuts.size
                        )
                    }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }

    // Dialog: PDF Missing / Not Selected / Permission Revoked -> Re-pick cleanly (never crash!)
    missingPdfShortcut?.let { missing ->
        AlertDialog(
            onDismissRequest = { missingPdfShortcut = null },
            title = { Text(missing.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.shortcut_pdf_missing_body),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.shortcut_pdf_safe_copy_title),
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = stringResource(R.string.shortcut_pdf_safe_copy_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = copyPdfSafeOnPick,
                            onCheckedChange = { copyPdfSafeOnPick = it }
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    pdfPickTarget = missing
                    missingPdfShortcut = null
                    pdfPickerLauncher.launch(arrayOf("application/pdf"))
                }) {
                    Text(stringResource(R.string.shortcut_pdf_repick_btn))
                }
            },
            dismissButton = {
                TextButton(onClick = { missingPdfShortcut = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    // Dialog: Add / Edit Shortcut (PDF, Chrome URL, or Installed App)
    editingShortcut?.let { target ->
        ShortcutEditorDialog(
            initial = target,
            isNew = isCreatingNew,
            copyPdfSafe = copyPdfSafeOnPick,
            onToggleCopyPdfSafe = { copyPdfSafeOnPick = it },
            onPickPdf = { draft ->
                pdfPickTarget = draft
                pdfPickerLauncher.launch(arrayOf("application/pdf"))
            },
            onSave = { saved ->
                onUpsertShortcut(saved)
                editingShortcut = null
            },
            onDismiss = { editingShortcut = null }
        )
    }
}

@Composable
private fun ChecklistTaskRow(
    task: DailyChecklistTask,
    checked: Boolean,
    onToggle: () -> Unit,
    onOpenPrimary: () -> Unit,
    onOpenSecondary: (() -> Unit)?,
    primaryLabel: String,
    secondaryLabel: String?
) {
    val gardenColors = LocalGardenColors.current
    Surface(
        color = if (checked) gardenColors.success.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(
            1.dp,
            if (checked) gardenColors.success.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() },
                verticalAlignment = Alignment.Top
            ) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = { onToggle() },
                    modifier = Modifier.size(34.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                            textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = task.durationLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = task.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onOpenSecondary != null && !secondaryLabel.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = onOpenSecondary,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text(
                            text = "$secondaryLabel →",
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }
                FilledTonalButton(
                    onClick = onOpenPrimary,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    modifier = Modifier.height(30.dp)
                ) {
                    Text(
                        text = "$primaryLabel →",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ShortcutLibrarySectionCard(
    title: String,
    subtitle: String,
    addButtonLabel: String,
    items: List<ShortcutItem>,
    onOpen: (ShortcutItem) -> Unit,
    onEdit: (ShortcutItem) -> Unit,
    onMoveUp: (ShortcutItem) -> Unit,
    onMoveDown: (ShortcutItem) -> Unit,
    onDelete: (ShortcutItem) -> Unit,
    onAddNew: () -> Unit
) {
    val gardenColors = LocalGardenColors.current
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(20.dp)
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
                    imageVector = Icons.Rounded.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items.forEachIndexed { index, item ->
                val isPdfReady = item.type != ShortcutType.LOCAL_PDF ||
                    item.targetValue.isNotBlank() ||
                    item.copiedInternalPath.isNotBlank()
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpen(item) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = when (item.type) {
                                ShortcutType.APP -> Icons.Rounded.Apps
                                ShortcutType.CHROME_URL -> Icons.Rounded.Language
                                ShortcutType.LOCAL_PDF -> Icons.Rounded.PictureAsPdf
                            },
                            contentDescription = null,
                            tint = when {
                                !isPdfReady -> gardenColors.warning
                                item.type == ShortcutType.LOCAL_PDF -> MaterialTheme.colorScheme.tertiary
                                else -> MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val badgeSub = when (item.type) {
                                ShortcutType.APP -> "App • ${item.targetValue.ifBlank { "Chưa chọn gói" }}"
                                ShortcutType.CHROME_URL -> "Chrome • ${item.targetValue.removePrefix("https://")}"
                                ShortcutType.LOCAL_PDF -> when {
                                    item.copiedInternalPath.isNotBlank() -> stringResource(R.string.shortcut_pdf_internal_ready)
                                    item.targetValue.isNotBlank() -> stringResource(R.string.shortcut_pdf_linked_ready)
                                    else -> stringResource(R.string.shortcut_pdf_tap_to_pick)
                                }
                            }
                            Text(
                                text = badgeSub,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (!isPdfReady) gardenColors.warning else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (index > 0) {
                            IconButton(onClick = { onMoveUp(item) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Rounded.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                        if (index < items.lastIndex) {
                            IconButton(onClick = { onMoveDown(item) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Rounded.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                        IconButton(onClick = { onEdit(item) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit), modifier = Modifier.size(16.dp))
                        }
                        IconButton(onClick = { onDelete(item) }, modifier = Modifier.size(28.dp)) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.action_delete),
                                tint = gardenColors.warning,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onAddNew,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(addButtonLabel)
            }
        }
    }
}

@Composable
private fun ShortcutEditorDialog(
    initial: ShortcutItem,
    isNew: Boolean,
    copyPdfSafe: Boolean,
    onToggleCopyPdfSafe: (Boolean) -> Unit,
    onPickPdf: (ShortcutItem) -> Unit,
    onSave: (ShortcutItem) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var title by remember(initial.id) { mutableStateOf(initial.title) }
    var type by remember(initial.id) { mutableStateOf(initial.type) }
    var targetValue by remember(initial.id, initial.targetValue) { mutableStateOf(initial.targetValue) }
    var showAppPicker by remember { mutableStateOf(false) }

    val draft = initial.copy(
        title = title.trim().ifBlank {
            when (type) {
                ShortcutType.LOCAL_PDF -> "Tài liệu PDF"
                ShortcutType.CHROME_URL -> "Trang học Chrome"
                ShortcutType.APP -> "Ứng dụng"
            }
        },
        type = type,
        targetValue = targetValue.trim()
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    if (isNew) R.string.shortcut_dialog_add_title else R.string.shortcut_dialog_edit_title
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.shortcut_field_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                        selected = type == ShortcutType.LOCAL_PDF,
                        onClick = { type = ShortcutType.LOCAL_PDF },
                        label = { Text("PDF") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = type == ShortcutType.CHROME_URL,
                        onClick = { type = ShortcutType.CHROME_URL },
                        label = { Text("Chrome") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = type == ShortcutType.APP,
                        onClick = { type = ShortcutType.APP },
                        label = { Text("App") },
                        modifier = Modifier.weight(1f)
                    )
                }

                when (type) {
                    ShortcutType.CHROME_URL -> {
                        OutlinedTextField(
                            value = targetValue,
                            onValueChange = { targetValue = it },
                            label = { Text("URL (mở bằng Google Chrome)") },
                            placeholder = { Text("https://...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    ShortcutType.APP -> {
                        OutlinedTextField(
                            value = targetValue,
                            onValueChange = { targetValue = it },
                            label = { Text("Package Name") },
                            placeholder = { Text("com.ichi2.anki") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedButton(
                            onClick = { showAppPicker = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(R.string.shortcut_pick_installed_app))
                        }
                    }
                    ShortcutType.LOCAL_PDF -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.shortcut_pdf_safe_copy_title),
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Text(
                                    text = stringResource(R.string.shortcut_pdf_safe_copy_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(checked = copyPdfSafe, onCheckedChange = onToggleCopyPdfSafe)
                        }
                        FilledTonalButton(
                            onClick = { onPickPdf(draft) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (targetValue.isBlank()) stringResource(R.string.shortcut_pick_pdf_btn)
                                else stringResource(R.string.shortcut_pdf_repick_btn)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(draft) }) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )

    if (showAppPicker) {
        val installedApps = remember { ShortcutLauncher.queryInstalledLaunchableApps(context) }
        AlertDialog(
            onDismissRequest = { showAppPicker = false },
            title = { Text(stringResource(R.string.shortcut_pick_installed_app)) },
            text = {
                LazyColumn(modifier = Modifier.height(300.dp)) {
                    items(installedApps, key = { it.second }) { (label, pkg) ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    targetValue = pkg
                                    if (title.isBlank()) title = label
                                    showAppPicker = false
                                }
                                .padding(vertical = 8.dp)
                        ) {
                            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(pkg, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAppPicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}
