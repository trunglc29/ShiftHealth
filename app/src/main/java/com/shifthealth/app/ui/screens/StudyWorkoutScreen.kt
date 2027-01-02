package com.shifthealth.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shifthealth.app.R
import com.shifthealth.app.domain.DailyChecklistTask
import com.shifthealth.app.domain.GistSyncResult
import com.shifthealth.app.domain.IeltsRoadmapEngine
import com.shifthealth.app.model.ShiftType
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyWorkoutScreen(
    uiState: ShiftHealthUiState,
    onUpdateRoadmapStage: (Int) -> Unit,
    onUpdateDayTypeOverride: (String?) -> Unit,
    onToggleRoadmapMilestone: (String) -> Unit,
    onToggleRoadmapCollapsed: (Boolean) -> Unit,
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

    // Shortcut management sheet & dialog states
    var showManageSheet by remember { mutableStateOf(false) }
    var showGeminiPromptsSheet by remember { mutableStateOf(false) }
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
    val activeShortcuts = if (selectedArea == ShortcutCategory.ENGLISH) englishShortcuts else workoutShortcuts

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
            is ShortcutLaunchOutcome.PdfNotSelectedYet -> {
                // 1-tap direct file picker when a PDF slot has not been linked yet
                pdfPickTarget = outcome.item
                pdfPickerLauncher.launch(arrayOf("application/pdf"))
            }
            is ShortcutLaunchOutcome.PdfMissingOrRevoked -> {
                missingPdfShortcut = outcome.item
            }
            is ShortcutLaunchOutcome.AppNotInstalled -> {
                val displayName = IeltsRoadmapEngine.resolveDisplayTitle(context, item)
                onShowMessage(context.getString(R.string.shortcut_app_not_installed, displayName))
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

    fun startAddNewShortcut(category: ShortcutCategory) {
        val existingCount = if (category == ShortcutCategory.ENGLISH) englishShortcuts.size else workoutShortcuts.size
        val prefix = if (category == ShortcutCategory.ENGLISH) "eng" else "wo"
        isCreatingNew = true
        editingShortcut = ShortcutItem(
            id = "$prefix-${UUID.randomUUID().toString().take(8)}",
            category = category,
            title = "",
            type = ShortcutType.LOCAL_PDF,
            targetValue = "",
            sortOrder = existingCount
        )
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
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ==================== HEADER ====================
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
                                    onShowMessage(err.localizedMessage ?: context.getString(R.string.gist_sync_error_generic))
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

        // ==================== STRICT 2-AREA SEGMENTED DOCK ====================
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    val engSelected = selectedArea == ShortcutCategory.ENGLISH
                    val woSelected = selectedArea == ShortcutCategory.WORKOUT
                    Surface(
                        color = if (engSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shadowElevation = if (engSelected) 3.dp else 0.dp,
                        shape = RoundedCornerShape(13.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(13.dp))
                            .clickable { selectedArea = ShortcutCategory.ENGLISH }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 11.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MenuBook,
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
                        color = if (woSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shadowElevation = if (woSelected) 3.dp else 0.dp,
                        shape = RoundedCornerShape(13.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(13.dp))
                            .clickable { selectedArea = ShortcutCategory.WORKOUT }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 11.dp, horizontal = 8.dp),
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

        // ==================== CARD 1 (TOP): QUICK SHORTCUTS 3-COLUMN GRID ====================
        item {
            QuickShortcutsGridCard(
                items = activeShortcuts,
                onTapShortcut = { launchShortcutItem(it) },
                onLongPressShortcut = { showManageSheet = true },
                onAddNew = { startAddNewShortcut(selectedArea) },
                onOpenManage = { showManageSheet = true }
            )
        }

        if (selectedArea == ShortcutCategory.ENGLISH) {
            // ==================== CARD 2: PURE IELTS 6.5 ROADMAP (COLLAPSIBLE) ====================
            item {
                val stageDoneCount = activeStageDef.milestones.count { it.id in roadmap.checkedMilestones }
                val stageProgress = if (activeStageDef.milestones.isNotEmpty()) {
                    stageDoneCount.toFloat() / activeStageDef.milestones.size.toFloat()
                } else 0f

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onToggleRoadmapCollapsed(!roadmap.isCollapsed) },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TrackChanges,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = stringResource(R.string.ielts_roadmap_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "${activeStageDef.levelRange} • ${stringResource(activeStageDef.weeksRangeRes)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onToggleRoadmapCollapsed(!roadmap.isCollapsed) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = if (roadmap.isCollapsed) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                                        contentDescription = stringResource(
                                            if (roadmap.isCollapsed) R.string.roadmap_expand_cd else R.string.roadmap_collapse_cd
                                        ),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        if (roadmap.isCollapsed) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.roadmap_collapsed_summary,
                                        roadmap.currentStage,
                                        stageDoneCount,
                                        activeStageDef.milestones.size
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${(stageProgress * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (stageDoneCount == activeStageDef.milestones.size) gardenColors.success else MaterialTheme.colorScheme.primary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { stageProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = if (stageDoneCount == activeStageDef.milestones.size) gardenColors.success else MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        }

                        AnimatedVisibility(visible = !roadmap.isCollapsed) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = stringResource(R.string.ielts_roadmap_target_sub),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                // 3 Stage Selector Segmented Track
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(13.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        IeltsRoadmapEngine.stages.forEach { st ->
                                            val isCurrent = roadmap.currentStage == st.stage
                                            Surface(
                                                color = if (isCurrent) MaterialTheme.colorScheme.surface else Color.Transparent,
                                                shadowElevation = if (isCurrent) 2.dp else 0.dp,
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable { onUpdateRoadmapStage(st.stage) }
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.ielts_stage_chip, st.stage),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 8.dp, horizontal = 4.dp)
                                                )
                                            }
                                        }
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
                                            text = stringResource(activeStageDef.nameRes),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = stringResource(activeStageDef.focusSummaryRes),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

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
                                            onCheckedChange = { onToggleRoadmapMilestone(m.id) },
                                            modifier = Modifier.size(34.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(m.labelRes),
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
                }
            }

            // ==================== CARD 3: TODAY'S ENGLISH CHECKLIST ====================
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        0.9.dp,
                        if (englishPlan.isSleepProtectionMode) gardenColors.warning.copy(alpha = 0.50f)
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    shape = RoundedCornerShape(22.dp)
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
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EventNote,
                                    contentDescription = null,
                                    tint = if (englishPlan.isSleepProtectionMode) gardenColors.warning else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = stringResource(R.string.english_today_checklist_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.width(6.dp))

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
                                        text = stringResource(englishPlan.totalDurationLabelRes),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = if (englishPlan.isSleepProtectionMode) gardenColors.warning else MaterialTheme.colorScheme.onPrimaryContainer,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        // Clean single-line shift & study window hint (no duplicate "(2 sessions)")
                        Text(
                            text = stringResource(englishPlan.windowHintRes),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (englishPlan.isSleepProtectionMode) gardenColors.warning else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        // Day A <-> Day B toggle (ONLY on K1/K2 workdays where Session 2b alternates) + 1-Tap Gemini IELTS Prompts
                        val showDayAbToggle = !englishPlan.isSleepProtectionMode && uiState.todayShift != ShiftType.OFF
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (showDayAbToggle) {
                                Text(
                                    text = if (englishPlan.effectiveDayType == "A") {
                                        stringResource(R.string.english_day_a_label)
                                    } else {
                                        stringResource(R.string.english_day_b_label)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                OutlinedButton(
                                    onClick = {
                                        val next = if (englishPlan.effectiveDayType == "A") "B" else "A"
                                        onUpdateDayTypeOverride(next)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = stringResource(R.string.english_swap_day_ab),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }

                            FilledTonalButton(
                                onClick = { showGeminiPromptsSheet = true },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.gemini_prompts_btn),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

                        englishPlan.tasks.forEach { task ->
                            val isDone = task.id in englishDoneIds
                            val primaryTitle = shortcuts.firstOrNull { it.id == task.primaryShortcutId }
                                ?.let { IeltsRoadmapEngine.resolveDisplayTitle(context, it) }
                                ?: stringResource(R.string.action_open)
                            val secondaryTitle = task.secondaryShortcutId?.let { secId ->
                                shortcuts.firstOrNull { it.id == secId }
                                    ?.let { IeltsRoadmapEngine.resolveDisplayTitle(context, it) }
                            }
                            ChecklistTaskRow(
                                task = task,
                                checked = isDone,
                                onToggle = { onToggleDailyTask(today, task.id, ShortcutCategory.ENGLISH) },
                                onOpenPrimary = { launchById(task.primaryShortcutId) },
                                onOpenSecondary = task.secondaryShortcutId?.let { secId -> { launchById(secId) } },
                                primaryActionText = stringResource(R.string.shortcut_open_action, primaryTitle),
                                secondaryActionText = secondaryTitle?.let {
                                    stringResource(R.string.shortcut_open_action, it)
                                }
                            )
                        }
                    }
                }
            }
        } else {
            // ==================== CARD 2 (WORKOUT TAB): TODAY'S WORKOUT CHECKLIST ====================
            item {
                val weeklyGoal = settings.workoutWeeklyGoal.coerceAtLeast(1)
                val weekProgress = (uiState.weeklyWorkoutsDone.toFloat() / weeklyGoal.toFloat()).coerceIn(0f, 1f)
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    shape = RoundedCornerShape(22.dp)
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
                                    color = MaterialTheme.colorScheme.onSurface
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

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

                        workoutTasks.forEach { task ->
                            val isDone = task.id in workoutDoneIds
                            val primaryTitle = shortcuts.firstOrNull { it.id == task.primaryShortcutId }
                                ?.let { IeltsRoadmapEngine.resolveDisplayTitle(context, it) }
                                ?: stringResource(R.string.shortcut_default_workout_pdf)
                            ChecklistTaskRow(
                                task = task,
                                checked = isDone,
                                onToggle = { onToggleDailyTask(today, task.id, ShortcutCategory.WORKOUT) },
                                onOpenPrimary = { launchById(task.primaryShortcutId) },
                                onOpenSecondary = null,
                                primaryActionText = stringResource(R.string.shortcut_open_action, primaryTitle),
                                secondaryActionText = null
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }

    // ==================== MANAGE SHORTCUTS MODAL BOTTOM SHEET ====================
    if (showManageSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showManageSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            ManageShortcutsSheetContent(
                items = activeShortcuts,
                addButtonLabel = stringResource(
                    if (selectedArea == ShortcutCategory.ENGLISH) R.string.shortcuts_add_english_btn
                    else R.string.shortcuts_add_workout_btn
                ),
                onMoveUp = { onMoveShortcut(it.id, true) },
                onMoveDown = { onMoveShortcut(it.id, false) },
                onEdit = {
                    showManageSheet = false
                    isCreatingNew = false
                    editingShortcut = it
                },
                onDelete = { onDeleteShortcut(it.id) },
                onAddNew = {
                    showManageSheet = false
                    startAddNewShortcut(selectedArea)
                }
            )
        }
    }

    // ==================== STAGE-ADAPTIVE GEMINI IELTS PROMPTS SHEET ====================
    if (showGeminiPromptsSheet) {
        val promptSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val safeStage = roadmap.currentStage.coerceIn(1, 3)
        val writingPrompt = stringResource(
            when (safeStage) {
                1 -> R.string.gemini_p_writing_s1
                2 -> R.string.gemini_p_writing_s2
                else -> R.string.gemini_p_writing_s3
            }
        )
        val speakingPrompt = stringResource(
            when (safeStage) {
                1 -> R.string.gemini_p_speaking_s1
                2 -> R.string.gemini_p_speaking_s2
                else -> R.string.gemini_p_speaking_s3
            }
        )
        val trapPrompt = stringResource(R.string.gemini_p_trap_all)
        val promptItems = listOf(
            stringResource(R.string.gemini_p_writing_title) to writingPrompt,
            stringResource(R.string.gemini_p_speaking_title) to speakingPrompt,
            stringResource(R.string.gemini_p_trap_title) to trapPrompt
        )

        fun copyPromptToClipboard(text: String) {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cm?.setPrimaryClip(ClipData.newPlainText("Healthy IELTS Prompt", text))
            onShowMessage(context.getString(R.string.gemini_prompt_copied_msg))
        }

        ModalBottomSheet(
            onDismissRequest = { showGeminiPromptsSheet = false },
            sheetState = promptSheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = stringResource(R.string.gemini_prompts_sheet_title, safeStage),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = stringResource(R.string.gemini_prompts_sheet_sub),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                items(promptItems.size) { index ->
                    val (pTitle, pBody) = promptItems[index]
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = pTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = pBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { copyPromptToClipboard(pBody) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text(stringResource(R.string.gemini_prompt_copy_only), style = MaterialTheme.typography.labelSmall)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                FilledTonalButton(
                                    onClick = {
                                        copyPromptToClipboard(pBody)
                                        showGeminiPromptsSheet = false
                                        launchById(IeltsRoadmapEngine.SHORTCUT_GEMINI)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.gemini_prompt_copy_open),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ==================== PDF MISSING / REVOKED RE-PICK DIALOG ====================
    missingPdfShortcut?.let { missing ->
        val displayTitle = IeltsRoadmapEngine.resolveDisplayTitle(context, missing)
        AlertDialog(
            onDismissRequest = { missingPdfShortcut = null },
            title = { Text(displayTitle) },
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

    // ==================== ADD / EDIT SHORTCUT DIALOG ====================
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

private data class ShortcutTileVisual(
    val containerColor: Color,
    val contentColor: Color,
    val borderColor: Color,
    val icon: ImageVector
)

@Composable
private fun resolveShortcutTileVisual(item: ShortcutItem, index: Int): ShortcutTileVisual {
    val cs = MaterialTheme.colorScheme
    // Strict Tri-Skin palette tokens ONLY (zero blue / cyan / pure #000)
    return when {
        item.id == IeltsRoadmapEngine.SHORTCUT_ANKI -> ShortcutTileVisual(
            containerColor = cs.primaryContainer,
            contentColor = cs.onPrimaryContainer,
            borderColor = cs.primary.copy(alpha = 0.30f),
            icon = Icons.Rounded.Style
        )
        item.id == IeltsRoadmapEngine.SHORTCUT_GEMINI -> ShortcutTileVisual(
            containerColor = cs.tertiaryContainer,
            contentColor = cs.onTertiaryContainer,
            borderColor = cs.tertiary.copy(alpha = 0.30f),
            icon = Icons.Rounded.AutoAwesome
        )
        item.type == ShortcutType.LOCAL_PDF -> ShortcutTileVisual(
            containerColor = cs.tertiaryContainer,
            contentColor = cs.onTertiaryContainer,
            borderColor = cs.tertiary.copy(alpha = 0.32f),
            icon = Icons.Rounded.PictureAsPdf
        )
        item.type == ShortcutType.APP -> ShortcutTileVisual(
            containerColor = cs.primaryContainer,
            contentColor = cs.onPrimaryContainer,
            borderColor = cs.primary.copy(alpha = 0.28f),
            icon = Icons.Rounded.Apps
        )
        else -> {
            // CHROME_URL: alternate softly between secondaryContainer & primaryContainer for visual rhythm
            val usePrimary = index % 2 == 0
            if (usePrimary) {
                ShortcutTileVisual(
                    containerColor = cs.primaryContainer,
                    contentColor = cs.onPrimaryContainer,
                    borderColor = cs.primary.copy(alpha = 0.28f),
                    icon = Icons.Rounded.Language
                )
            } else {
                ShortcutTileVisual(
                    containerColor = cs.secondaryContainer,
                    contentColor = cs.onSecondaryContainer,
                    borderColor = cs.secondary.copy(alpha = 0.32f),
                    icon = Icons.Rounded.Language
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun QuickShortcutsGridCard(
    items: List<ShortcutItem>,
    onTapShortcut: (ShortcutItem) -> Unit,
    onLongPressShortcut: () -> Unit,
    onAddNew: () -> Unit,
    onOpenManage: () -> Unit
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val addSentinel: ShortcutItem? = null
    val gridCells: List<ShortcutItem?> = items + listOf(addSentinel)
    val rows = gridCells.chunked(3)

    Card(
        colors = CardDefaults.cardColors(containerColor = cs.surface),
        border = BorderStroke(0.8.dp, cs.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(22.dp)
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
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(cs.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = cs.onSecondaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.shortcuts_quick_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    color = cs.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onOpenManage() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = stringResource(R.string.shortcuts_manage_action),
                            tint = cs.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stringResource(R.string.shortcuts_manage_action),
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                rows.forEachIndexed { rowIdx, rowCells ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        rowCells.forEachIndexed { colIdx, cell ->
                            if (cell != null) {
                                val flatIndex = rowIdx * 3 + colIdx
                                val visual = resolveShortcutTileVisual(cell, flatIndex)
                                val displayTitle = IeltsRoadmapEngine.resolveDisplayTitle(context, cell)

                                Surface(
                                    color = visual.containerColor,
                                    border = BorderStroke(0.8.dp, visual.borderColor),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(84.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .combinedClickable(
                                            onClick = { onTapShortcut(cell) },
                                            onLongClick = onLongPressShortcut
                                        )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 6.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(11.dp))
                                                .background(cs.surface.copy(alpha = 0.72f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = visual.icon,
                                                contentDescription = null,
                                                tint = visual.contentColor,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = displayTitle,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 11.sp,
                                                lineHeight = 13.sp
                                            ),
                                            fontWeight = FontWeight.Bold,
                                            color = visual.contentColor,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            } else {
                                // Dashed-border "+ Add" tile
                                val dashColor = cs.outline
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(84.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onAddNew() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val strokePx = 1.3.dp.toPx()
                                        val cornerPx = 16.dp.toPx()
                                        drawRoundRect(
                                            color = cs.surfaceVariant.copy(alpha = 0.40f),
                                            cornerRadius = CornerRadius(cornerPx, cornerPx)
                                        )
                                        drawRoundRect(
                                            color = dashColor,
                                            cornerRadius = CornerRadius(cornerPx, cornerPx),
                                            style = Stroke(
                                                width = strokePx,
                                                pathEffect = PathEffect.dashPathEffect(
                                                    floatArrayOf(12f, 8f),
                                                    0f
                                                )
                                            )
                                        )
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(11.dp))
                                                .background(cs.surfaceVariant),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Add,
                                                contentDescription = null,
                                                tint = cs.onSurfaceVariant,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = stringResource(R.string.shortcuts_tile_add),
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                            fontWeight = FontWeight.SemiBold,
                                            color = cs.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                        repeat(3 - rowCells.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ManageShortcutsSheetContent(
    items: List<ShortcutItem>,
    addButtonLabel: String,
    onMoveUp: (ShortcutItem) -> Unit,
    onMoveDown: (ShortcutItem) -> Unit,
    onEdit: (ShortcutItem) -> Unit,
    onDelete: (ShortcutItem) -> Unit,
    onAddNew: () -> Unit
) {
    val context = LocalContext.current
    val gardenColors = LocalGardenColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.shortcuts_manage_sheet_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = stringResource(R.string.shortcuts_manage_sheet_sub),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height((items.size.coerceIn(1, 6) * 66).dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items.size, key = { items[it].id }) { index ->
                val item = items[index]
                val displayTitle = IeltsRoadmapEngine.resolveDisplayTitle(context, item)
                val isPdfReady = item.type != ShortcutType.LOCAL_PDF ||
                    item.targetValue.isNotBlank() ||
                    item.copiedInternalPath.isNotBlank()
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = when (item.type) {
                                ShortcutType.APP -> Icons.Rounded.Apps
                                ShortcutType.CHROME_URL -> Icons.Rounded.Language
                                ShortcutType.LOCAL_PDF -> Icons.Rounded.PictureAsPdf
                            },
                            contentDescription = null,
                            tint = if (!isPdfReady) gardenColors.warning else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val subText = when (item.type) {
                                ShortcutType.APP -> {
                                    val pkg = item.targetValue.ifBlank { stringResource(R.string.shortcut_no_package_selected) }
                                    "${stringResource(R.string.shortcut_type_app)} • $pkg"
                                }
                                ShortcutType.CHROME_URL -> "${stringResource(R.string.shortcut_type_chrome)} • ${item.targetValue.removePrefix("https://")}"
                                ShortcutType.LOCAL_PDF -> when {
                                    item.copiedInternalPath.isNotBlank() -> stringResource(R.string.shortcut_pdf_internal_ready)
                                    item.targetValue.isNotBlank() -> stringResource(R.string.shortcut_pdf_linked_ready)
                                    else -> stringResource(R.string.shortcut_pdf_tap_to_pick)
                                }
                            }
                            Text(
                                text = subText,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (!isPdfReady) gardenColors.warning else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (index > 0) {
                            IconButton(onClick = { onMoveUp(item) }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Rounded.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                        if (index < items.lastIndex) {
                            IconButton(onClick = { onMoveDown(item) }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Rounded.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                        IconButton(onClick = { onEdit(item) }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit), modifier = Modifier.size(16.dp))
                        }
                        IconButton(onClick = { onDelete(item) }, modifier = Modifier.size(30.dp)) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.action_delete),
                                tint = gardenColors.warning,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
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

@Composable
private fun ChecklistTaskRow(
    task: DailyChecklistTask,
    checked: Boolean,
    onToggle: () -> Unit,
    onOpenPrimary: () -> Unit,
    onOpenSecondary: (() -> Unit)?,
    primaryActionText: String,
    secondaryActionText: String?
) {
    val gardenColors = LocalGardenColors.current
    Surface(
        color = if (checked) gardenColors.success.copy(alpha = 0.09f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = if (checked) BorderStroke(0.9.dp, gardenColors.success.copy(alpha = 0.38f)) else null,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onToggle() },
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    color = if (checked) gardenColors.success else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = 1.5.dp,
                        color = if (checked) gardenColors.success else MaterialTheme.colorScheme.outline
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .padding(top = 1.dp)
                        .size(22.dp)
                ) {
                    if (checked) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(task.titleRes),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                            textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outlineVariant),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = stringResource(task.durationLabelRes),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = stringResource(task.subtitleRes),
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
                if (onOpenSecondary != null && !secondaryActionText.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = onOpenSecondary,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text(
                            text = secondaryActionText,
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
                        text = primaryActionText,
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
    val initialDisplay = remember(initial.id) {
        if (isNew) "" else IeltsRoadmapEngine.resolveDisplayTitle(context, initial)
    }
    var title by remember(initial.id) { mutableStateOf(initialDisplay) }
    var type by remember(initial.id) { mutableStateOf(initial.type) }
    var targetValue by remember(initial.id, initial.targetValue) { mutableStateOf(initial.targetValue) }
    var showAppPicker by remember { mutableStateOf(false) }

    val fallbackTitle = when (type) {
        ShortcutType.LOCAL_PDF -> stringResource(R.string.shortcut_fallback_pdf_name)
        ShortcutType.CHROME_URL -> stringResource(R.string.shortcut_fallback_url_name)
        ShortcutType.APP -> stringResource(R.string.shortcut_fallback_app_name)
    }

    val draft = initial.copy(
        title = title.trim().ifBlank { fallbackTitle },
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
                        label = { Text(stringResource(R.string.shortcut_type_pdf), maxLines = 1) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = type == ShortcutType.CHROME_URL,
                        onClick = { type = ShortcutType.CHROME_URL },
                        label = { Text(stringResource(R.string.shortcut_type_chrome), maxLines = 1) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = type == ShortcutType.APP,
                        onClick = { type = ShortcutType.APP },
                        label = { Text(stringResource(R.string.shortcut_type_app), maxLines = 1) },
                        modifier = Modifier.weight(1f)
                    )
                }

                when (type) {
                    ShortcutType.CHROME_URL -> {
                        OutlinedTextField(
                            value = targetValue,
                            onValueChange = { targetValue = it },
                            label = { Text(stringResource(R.string.shortcut_field_url_chrome)) },
                            placeholder = { Text("https://...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    ShortcutType.APP -> {
                        OutlinedTextField(
                            value = targetValue,
                            onValueChange = { targetValue = it },
                            label = { Text(stringResource(R.string.shortcut_field_package)) },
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
