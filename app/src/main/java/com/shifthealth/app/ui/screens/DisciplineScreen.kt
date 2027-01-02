package com.shifthealth.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shifthealth.app.R
import com.shifthealth.app.data.local.DisciplineStreakEntity
import com.shifthealth.app.domain.DisciplineMilestone
import com.shifthealth.app.domain.DisciplineMilestones
import com.shifthealth.app.domain.DisciplineQuoteRepository
import com.shifthealth.app.domain.MilestoneStatus
import com.shifthealth.app.model.CultivationTrackMode
import com.shifthealth.app.model.IronWillImportResult
import com.shifthealth.app.model.QuoteLanguageMode
import com.shifthealth.app.model.RecoveryQuestState
import com.shifthealth.app.model.ThemeStyle
import com.shifthealth.app.ui.ShiftHealthUiState
import com.shifthealth.app.ui.components.BulkImportDialog
import com.shifthealth.app.ui.components.CalmModeDialog
import com.shifthealth.app.ui.components.DisciplineGardenCard
import com.shifthealth.app.ui.components.DisciplineStreakEditorDialog
import com.shifthealth.app.ui.components.EditStartTimeDialog
import com.shifthealth.app.ui.components.QuoteDisplayBody
import com.shifthealth.app.ui.components.QuoteLanguagePillBar
import com.shifthealth.app.ui.components.QuoteLibraryDialog
import com.shifthealth.app.ui.components.ResetStreakStep1Dialog
import com.shifthealth.app.ui.components.ResetStreakStep2Dialog
import com.shifthealth.app.ui.theme.LocalGardenColors
import com.shifthealth.app.util.LocaleHelper
import com.shifthealth.app.util.TimeFormatters
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DisciplineScreen(
    uiState: ShiftHealthUiState,
    onResetCurrentStreak: (resetTimeMillis: Long, note: String) -> Unit,
    onEditCurrentStartTime: (newStartMillis: Long) -> Unit,
    onSaveStreak: (existingId: Long?, startMillis: Long, endMillis: Long, note: String) -> Unit,
    onDeleteStreak: (DisciplineStreakEntity) -> Unit,
    onBulkImport: (rawText: String, onResult: (IronWillImportResult) -> Unit) -> Unit,
    onUpdateQuoteLanguage: (QuoteLanguageMode) -> Unit,
    onToggleFavoriteQuote: (String) -> Unit,
    onUpdateRecoveryQuestStep: (stepIndex: Int, done: Boolean) -> Unit,
    onDismissRecoveryQuest: () -> Unit,
    onSelectCultivationTrack: (CultivationTrackMode) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val gardenColors = LocalGardenColors.current
    val appLanguage = LocaleHelper.getCurrentLanguage(context)
    val zone = remember { ZoneId.systemDefault() }
    val settings = uiState.settings

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    var currentQuote by remember(uiState.todayDate) {
        mutableStateOf(DisciplineQuoteRepository.quoteOfTheDay(uiState.todayDate))
    }

    // Auto-collapse Recovery Quest with gentle message once all 3 checkboxes are completed
    val recoveryQuest = settings.recoveryQuest
    LaunchedEffect(recoveryQuest.isActive, recoveryQuest.isAllCompleted) {
        if (recoveryQuest.isActive && recoveryQuest.isAllCompleted) {
            onShowMessage(context.getString(R.string.recovery_quest_done_msg))
            delay(2200L)
            onDismissRecoveryQuest()
        }
    }

    var showCalmMode by remember { mutableStateOf(false) }
    var showQuoteLibrary by remember { mutableStateOf(false) }
    var showBulkImport by remember { mutableStateOf(false) }
    var showEditStartDialog by remember { mutableStateOf(false) }
    var showResetStep1 by remember { mutableStateOf(false) }
    var showResetStep2 by remember { mutableStateOf(false) }
    var showAddStreakDialog by remember { mutableStateOf(false) }
    var editingStreak by remember { mutableStateOf<DisciplineStreakEntity?>(null) }
    var deletingStreak by remember { mutableStateOf<DisciplineStreakEntity?>(null) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedYear by remember { mutableStateOf<Int?>(null) }

    val startMillis = uiState.currentStreakStartMillis
    val elapsedMillis = (nowMillis - startMillis).coerceAtLeast(0L)
    val currentCompleteDays = elapsedMillis / 86_400_000L
    val currentHours = (elapsedMillis % 86_400_000L) / 3_600_000L
    val currentMinutes = (elapsedMillis % 3_600_000L) / 60_000L
    val currentSeconds = (elapsedMillis % 60_000L) / 1000L

    // 24-hour Anti-Chaser Shield activation rule
    val dayMillis = 24L * 3_600_000L
    val latestResetEnd = uiState.latestResetEndMillis
    val showAntiChaserShield = elapsedMillis < dayMillis &&
        latestResetEnd != null &&
        (nowMillis - latestResetEnd) in 0L until dayMillis
    val shieldRemainingMillis = (dayMillis - elapsedMillis).coerceAtLeast(0L)
    val shieldRemHours = (shieldRemainingMillis / 3_600_000L).toInt()
    val shieldRemMinutes = ((shieldRemainingMillis % 3_600_000L) / 60_000L).toInt()

    val themeStyle = gardenColors.themeStyle
    val bestOverallMillis = maxOf(uiState.bestHistoricalStreakMillis, elapsedMillis)
    val bestHistoricalCompleteDays = uiState.bestHistoricalStreakMillis / 86_400_000L
    val nextTarget = DisciplineMilestones.nextTarget(elapsedMillis, themeStyle)
    val milestoneProgress = nextTarget.progress
    val isLatestSleepGood = uiState.latestSleep?.isGoodSleep == true
    val isMindDisturbed = showAntiChaserShield || (uiState.latestSleep != null && !isLatestSleepGood)

    val journeyDisplay = remember(settings.journeyStartDate) {
        runCatching {
            TimeFormatters.formatDateFull(LocalDate.parse(settings.journeyStartDate))
        }.getOrElse { "18/04/2023" }
    }

    val availableYears = remember(uiState.disciplineStreaks) {
        val baseYears = setOf(2023, 2024, 2025, 2026)
        val dataYears = uiState.disciplineStreaks.map {
            Instant.ofEpochMilli(it.startTimeMillis).atZone(zone).year
        }.toSet()
        (baseYears + dataYears).sortedDescending()
    }

    val filteredHistory = remember(uiState.disciplineStreaks, selectedYear, searchQuery) {
        val query = searchQuery.trim().lowercase(Locale.ROOT)
        uiState.disciplineStreaks.filter { item ->
            val startYear = Instant.ofEpochMilli(item.startTimeMillis).atZone(zone).year
            val endYear = Instant.ofEpochMilli(item.endTimeMillis).atZone(zone).year
            val yearMatch = selectedYear == null || startYear == selectedYear || endYear == selectedYear
            val textMatch = query.isEmpty() ||
                item.note.lowercase(Locale.ROOT).contains(query) ||
                TimeFormatters.formatDateTimeIso(item.startTimeMillis, zone).contains(query) ||
                TimeFormatters.formatDateTimeIso(item.endTimeMillis, zone).contains(query)
            yearMatch && textMatch
        }
    }

    val isCurrentQuoteFav = currentQuote.id in settings.favoriteQuoteIds

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = stringResource(
                    when (themeStyle) {
                        ThemeStyle.WARRIOR -> R.string.discipline_battlefield_title
                        ThemeStyle.RTOC -> R.string.discipline_rtoc_title
                        ThemeStyle.CULTIVATION -> R.string.discipline_cultivation_title
                        ThemeStyle.FIRE -> R.string.discipline_fire_title
                        ThemeStyle.NATURE -> R.string.discipline_title
                    }
                ),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // 1. Editorial Quote Sanctuary Card + 1-tap Quote Language Pill + Favorite + Library
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = gardenColors.softPinkSurface),
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.30f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                shape = RoundedCornerShape(22.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .fillMaxHeight()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.secondary
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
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
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.discipline_quote_today),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            QuoteLanguagePillBar(
                                selectedMode = settings.quoteLanguage,
                                onSelectMode = onUpdateQuoteLanguage
                            )
                        }

                        QuoteDisplayBody(
                            quote = currentQuote,
                            appLanguage = appLanguage,
                            quoteLanguageMode = settings.quoteLanguage,
                            defaultShowTranslation = settings.showQuoteTranslation
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { onToggleFavoriteQuote(currentQuote.id) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = if (isCurrentQuoteFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = stringResource(
                                        if (isCurrentQuoteFav) R.string.quote_favorite_remove
                                        else R.string.quote_favorite_add
                                    ),
                                    tint = if (isCurrentQuoteFav) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(
                                    onClick = {
                                        currentQuote = DisciplineQuoteRepository.randomQuote(currentQuote.id)
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.discipline_quote_shuffle), style = MaterialTheme.typography.labelMedium)
                                }
                                TextButton(
                                    onClick = { showQuoteLibrary = true },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.discipline_quote_library), style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Full Panoramic 5-Layer Living Botanical Garden / Battlefield / RTOC Cultivation Card
        item {
            DisciplineGardenCard(
                completeDays = currentCompleteDays,
                weeklyWorkoutsDone = uiState.weeklyWorkoutsDone,
                weeklyWorkoutGoal = settings.workoutWeeklyGoal,
                goodSleepStreak = uiState.sleepStreakStats.currentStreak,
                totalGoodSleeps = uiState.sleepStreakStats.totalGoodSleeps,
                totalWorkoutsDone = settings.completedWorkoutDates.size,
                bestHistoricalCompleteDays = bestHistoricalCompleteDays,
                isWorkoutDoneToday = uiState.isWorkoutDoneToday ||
                    (recoveryQuest.isActive && recoveryQuest.step1BodyDone),
                isLatestSleepGood = isLatestSleepGood,
                isMindDisturbed = isMindDisturbed,
                cultivationTrackMode = settings.cultivationTrackMode,
                onSelectCultivationTrack = onSelectCultivationTrack,
                animationsEnabled = settings.gardenAnimationsEnabled
            )
        }

        // 3A. Recovery Quest Card ("Nhiệm vụ Tưới mầm") when active after a reset
        if (recoveryQuest.isActive) {
            item {
                RecoveryQuestCard(
                    quest = recoveryQuest,
                    onToggleStep = onUpdateRecoveryQuestStep,
                    onDismiss = onDismissRecoveryQuest
                )
            }
        }

        // 3B. 24-Hour Anti-Chaser Shield right above the real-time counter
        if (showAntiChaserShield) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.65f)),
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
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = stringResource(R.string.shield_24h_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = stringResource(R.string.shield_24h_countdown, shieldRemHours, shieldRemMinutes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.9f)
                        )
                        Button(
                            onClick = { showCalmMode = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.SelfImprovement, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.shield_24h_calm_btn))
                        }
                    }
                }
            }
        }

        // 4. Real-time Streak Counter Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.discipline_current_streak_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(
                                    R.string.discipline_started_at,
                                    TimeFormatters.formatDateTimeDisplay(startMillis, zone)
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(
                            onClick = { showEditStartDialog = true },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.discipline_edit_start_time),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CounterBlock(
                            value = currentCompleteDays.toString(),
                            label = stringResource(R.string.unit_day_short),
                            highlight = true,
                            modifier = Modifier.weight(1.15f)
                        )
                        CounterBlock(
                            value = String.format(Locale.US, "%02d", currentHours),
                            label = stringResource(R.string.unit_hour_label),
                            modifier = Modifier.weight(1f)
                        )
                        CounterBlock(
                            value = String.format(Locale.US, "%02d", currentMinutes),
                            label = stringResource(R.string.unit_minute_label),
                            modifier = Modifier.weight(1f)
                        )
                        CounterBlock(
                            value = String.format(Locale.US, "%02d", currentSeconds),
                            label = stringResource(R.string.unit_second_label),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val nextTargetTitle = if (nextTarget.infiniteTierNumber != null) {
                            stringResource(
                                if (themeStyle == ThemeStyle.NATURE) R.string.nature_infinite_tier_format
                                else R.string.warrior_infinite_tier_format,
                                stringResource(nextTarget.baseTitleRes),
                                nextTarget.infiniteTierNumber
                            )
                        } else {
                            stringResource(nextTarget.baseTitleRes)
                        }
                        Text(
                            text = stringResource(
                                R.string.discipline_next_milestone_progress,
                                nextTarget.targetDays,
                                nextTargetTitle,
                                (milestoneProgress * 100f).toInt()
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LinearProgressIndicator(
                            progress = { milestoneProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { showCalmMode = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(Icons.Rounded.SelfImprovement, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.discipline_calm_mode))
                        }

                        OutlinedButton(
                            onClick = { showResetStep1 = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.tertiary)
                        ) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.discipline_reset_record))
                        }
                    }
                }
            }
        }

        // 5. Summary Statistics Card (with 30-Day & All-Time Clean Rate %)
        item {
            val cleanStats = uiState.cleanRateStats
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.discipline_stats_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Highlighted Clean Rate tile (30 days + visual progress bar + all-time)
                    Surface(
                        color = gardenColors.softGreenSurface,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.clean_rate_30d_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = stringResource(
                                    R.string.clean_rate_30d_value,
                                    cleanStats.cleanDays30,
                                    cleanStats.totalDays30,
                                    cleanStats.cleanRate30Percent
                                ),
                                style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.ExtraBold
                            )
                            LinearProgressIndicator(
                                progress = { (cleanStats.cleanRate30Percent / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                            )
                            Text(
                                text = stringResource(
                                    R.string.clean_rate_all_time_sub,
                                    cleanStats.cleanRateAllTimePercent,
                                    cleanStats.cleanDaysAllTime.toInt(),
                                    cleanStats.totalDaysAllTime.toInt()
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatTile(
                            label = stringResource(R.string.discipline_stat_best_streak),
                            value = TimeFormatters.formatDurationMillisShort(context, bestOverallMillis),
                            accent = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            label = stringResource(R.string.discipline_stat_avg_streak),
                            value = TimeFormatters.formatDurationMillisShort(
                                context,
                                uiState.averageHistoricalStreakMillis
                            ),
                            accent = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatTile(
                            label = stringResource(R.string.discipline_stat_total_records),
                            value = uiState.disciplineStreaks.size.toString(),
                            accent = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            label = stringResource(R.string.discipline_stat_journey_start),
                            value = journeyDisplay,
                            accent = gardenColors.gold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 6. Milestones Grid Card (9 Badges + Infinite Realm/Tier)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.discipline_milestones_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        LegendDot(
                            color = MaterialTheme.colorScheme.primary,
                            label = stringResource(R.string.discipline_milestone_current)
                        )
                        LegendDot(
                            color = MaterialTheme.colorScheme.tertiary,
                            label = stringResource(R.string.discipline_milestone_past)
                        )
                    }

                    val rows = DisciplineMilestones.all.chunked(3)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { milestone ->
                                    val status = DisciplineMilestones.evaluateStatus(
                                        milestone = milestone,
                                        currentCompleteDays = currentCompleteDays,
                                        bestHistoricalCompleteDays = bestHistoricalCompleteDays
                                    )
                                    MilestoneBadgeCard(
                                        milestone = milestone,
                                        status = status,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    // Infinite Realm / Tier Progression Pill (>365 days, +180d per star/tier)
                    val currentExtraStars = DisciplineMilestones.infiniteExtraStars(currentCompleteDays)
                    val bestExtraStars = DisciplineMilestones.infiniteExtraStars(bestHistoricalCompleteDays)
                    val displayTier = maxOf(
                        DisciplineMilestones.infiniteTierNumber(currentCompleteDays),
                        DisciplineMilestones.infiniteTierNumber(bestHistoricalCompleteDays)
                    )
                    Surface(
                        color = if (currentCompleteDays >= 365L) {
                            gardenColors.gold.copy(alpha = 0.16f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (currentCompleteDays >= 365L) gardenColors.gold else MaterialTheme.colorScheme.outline
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (currentExtraStars > 0 || bestExtraStars > 0) {
                                    val apexTitleRes = when (themeStyle) {
                                        ThemeStyle.NATURE -> R.string.plant_stage_8_title
                                        ThemeStyle.WARRIOR -> R.string.warrior_stage_8_title
                                        ThemeStyle.RTOC, ThemeStyle.CULTIVATION -> R.string.rtoc_martial_8_name
                                        ThemeStyle.FIRE -> R.string.fire_stage_8_title
                                    }
                                    stringResource(
                                        if (themeStyle == ThemeStyle.NATURE) R.string.nature_infinite_tier_format
                                        else R.string.warrior_infinite_tier_format,
                                        stringResource(apexTitleRes),
                                        displayTier
                                    )
                                } else {
                                    stringResource(R.string.milestone_infinite_hint)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (currentCompleteDays >= 365L) gardenColors.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = if (currentExtraStars > 0) {
                                    "\u2605".repeat(currentExtraStars.coerceAtMost(5)) +
                                        if (currentExtraStars > 5) "\u00D7$currentExtraStars" else ""
                                } else {
                                    "\u221E +180d"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = gardenColors.gold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 7. History Header + Bulk Import + Manual Add + Filter
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.discipline_history_title, filteredHistory.size),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilledTonalButton(
                            onClick = { showBulkImport = true },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.discipline_bulk_import), style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { showAddStreakDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.action_add), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(stringResource(R.string.discipline_search_hint)) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = selectedYear == null,
                        onClick = { selectedYear = null },
                        label = { Text(stringResource(R.string.action_all)) }
                    )
                    availableYears.forEach { year ->
                        FilterChip(
                            selected = selectedYear == year,
                            onClick = { selectedYear = if (selectedYear == year) null else year },
                            label = { Text(year.toString()) }
                        )
                    }
                }
            }
        }

        if (filteredHistory.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Text(
                        text = stringResource(R.string.discipline_no_history),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(filteredHistory, key = { it.id }) { streak ->
                DisciplineHistoryRow(
                    streak = streak,
                    zone = zone,
                    onEdit = { editingStreak = streak },
                    onDelete = { deletingStreak = streak }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }

    if (showCalmMode) {
        CalmModeDialog(
            appLanguage = appLanguage,
            quoteLanguageMode = settings.quoteLanguage,
            showQuoteTranslation = settings.showQuoteTranslation,
            onDismiss = { showCalmMode = false }
        )
    }

    if (showQuoteLibrary) {
        QuoteLibraryDialog(
            appLanguage = appLanguage,
            quoteLanguageMode = settings.quoteLanguage,
            showQuoteTranslation = settings.showQuoteTranslation,
            favoriteQuoteIds = settings.favoriteQuoteIds,
            onSelectQuoteLanguage = onUpdateQuoteLanguage,
            onToggleFavorite = onToggleFavoriteQuote,
            onDismiss = { showQuoteLibrary = false }
        )
    }

    if (showBulkImport) {
        BulkImportDialog(
            onDismiss = { showBulkImport = false },
            onImport = onBulkImport
        )
    }

    if (showEditStartDialog) {
        EditStartTimeDialog(
            initialMillis = startMillis,
            onDismiss = { showEditStartDialog = false },
            onSave = { newStart ->
                onEditCurrentStartTime(newStart)
                showEditStartDialog = false
            }
        )
    }

    if (showResetStep1) {
        ResetStreakStep1Dialog(
            elapsedText = TimeFormatters.formatDurationMillisShort(context, elapsedMillis),
            onDismiss = { showResetStep1 = false },
            onOpenCalmMode = {
                showResetStep1 = false
                showCalmMode = true
            },
            onProceedStep2 = {
                showResetStep1 = false
                showResetStep2 = true
            }
        )
    }

    if (showResetStep2) {
        ResetStreakStep2Dialog(
            currentStartMillis = startMillis,
            onDismiss = { showResetStep2 = false },
            onConfirmReset = { resetTimeMillis, note ->
                onResetCurrentStreak(resetTimeMillis, note)
                showResetStep2 = false
            }
        )
    }

    if (showAddStreakDialog) {
        DisciplineStreakEditorDialog(
            initialStreak = null,
            onDismiss = { showAddStreakDialog = false },
            onSave = { start, end, note ->
                onSaveStreak(null, start, end, note)
                showAddStreakDialog = false
            }
        )
    }

    editingStreak?.let { target ->
        DisciplineStreakEditorDialog(
            initialStreak = target,
            onDismiss = { editingStreak = null },
            onSave = { start, end, note ->
                onSaveStreak(target.id, start, end, note)
                editingStreak = null
            }
        )
    }

    deletingStreak?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingStreak = null },
            title = { Text(stringResource(R.string.discipline_delete_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.discipline_delete_body,
                        TimeFormatters.formatDateTimeDisplay(target.startTimeMillis, zone),
                        TimeFormatters.formatDateTimeDisplay(target.endTimeMillis, zone),
                        target.completeDays.toInt()
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteStreak(target)
                    deletingStreak = null
                }) {
                    Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.tertiary)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingStreak = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
fun RecoveryQuestCard(
    quest: RecoveryQuestState,
    onToggleStep: (Int, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val gardenColors = LocalGardenColors.current
    Card(
        colors = CardDefaults.cardColors(containerColor = gardenColors.softGreenSurface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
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
                        imageVector = Icons.Rounded.Spa,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.recovery_quest_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.recovery_quest_progress, quest.completedCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.recovery_quest_hide),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            RecoveryStepRow(
                checked = quest.step1BodyDone,
                title = stringResource(R.string.recovery_quest_step1_title),
                description = stringResource(R.string.recovery_quest_step1_desc),
                onCheckedChange = { onToggleStep(1, it) }
            )
            RecoveryStepRow(
                checked = quest.step2EnvDone,
                title = stringResource(R.string.recovery_quest_step2_title),
                description = stringResource(R.string.recovery_quest_step2_desc),
                onCheckedChange = { onToggleStep(2, it) }
            )
            RecoveryStepRow(
                checked = quest.step3EnergyDone,
                title = stringResource(R.string.recovery_quest_step3_title),
                description = stringResource(R.string.recovery_quest_step3_desc),
                onCheckedChange = { onToggleStep(3, it) }
            )

            if (quest.isAllCompleted) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.recovery_quest_done_msg),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RecoveryStepRow(
    checked: Boolean,
    title: String,
    description: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.Top
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 10.dp, end = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CounterBlock(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    Surface(
        color = if (highlight) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = if (highlight) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.40f))
        } else {
            null
        },
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                color = if (highlight) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (highlight) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                color = accent,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Surface(
            color = color,
            shape = RoundedCornerShape(50),
            modifier = Modifier.size(8.dp)
        ) {}
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MilestoneBadgeCard(
    milestone: DisciplineMilestone,
    status: MilestoneStatus,
    modifier: Modifier = Modifier
) {
    val gardenColors = LocalGardenColors.current
    val activeAccent = if (milestone.isGold) gardenColors.gold else MaterialTheme.colorScheme.primary
    val containerColor = when (status) {
        MilestoneStatus.ACHIEVED_CURRENT -> if (milestone.isGold) {
            gardenColors.gold.copy(alpha = 0.16f)
        } else {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
        }
        MilestoneStatus.ACHIEVED_HISTORICAL -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
        MilestoneStatus.LOCKED -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    }
    val borderColor = when (status) {
        MilestoneStatus.ACHIEVED_CURRENT -> activeAccent
        MilestoneStatus.ACHIEVED_HISTORICAL -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.75f)
        MilestoneStatus.LOCKED -> MaterialTheme.colorScheme.outline
    }
    val dayColor = when (status) {
        MilestoneStatus.ACHIEVED_CURRENT -> activeAccent
        MilestoneStatus.ACHIEVED_HISTORICAL -> MaterialTheme.colorScheme.tertiary
        MilestoneStatus.LOCKED -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = stringResource(R.string.discipline_days_value, milestone.days),
                style = MaterialTheme.typography.titleSmall,
                color = dayColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = stringResource(milestone.titleResFor(gardenColors.themeStyle)),
                style = MaterialTheme.typography.labelSmall,
                color = if (status == MilestoneStatus.LOCKED) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )
            val statusLabel = when (status) {
                MilestoneStatus.ACHIEVED_CURRENT -> "✓ ${stringResource(R.string.discipline_milestone_current)}"
                MilestoneStatus.ACHIEVED_HISTORICAL -> stringResource(R.string.discipline_milestone_past)
                MilestoneStatus.LOCKED -> if (milestone.isGold) {
                    "★ ${stringResource(R.string.discipline_milestone_gold)}"
                } else {
                    stringResource(R.string.discipline_milestone_locked)
                }
            }
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelSmall,
                color = when (status) {
                    MilestoneStatus.ACHIEVED_CURRENT -> activeAccent
                    MilestoneStatus.ACHIEVED_HISTORICAL -> MaterialTheme.colorScheme.tertiary
                    MilestoneStatus.LOCKED -> if (milestone.isGold) gardenColors.gold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DisciplineHistoryRow(
    streak: DisciplineStreakEntity,
    zone: ZoneId,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val completeDays = streak.completeDays.toInt()
    val detailDuration = TimeFormatters.formatDurationMillisShort(context, streak.durationMillis)

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(
                        if (completeDays >= 7) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)
                    )
            )
            Row(
                modifier = Modifier
                    .weight(1f)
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
                            text = stringResource(R.string.discipline_days_value, completeDays),
                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                            color = if (completeDays >= 7) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = detailDuration,
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = "${TimeFormatters.formatDateTimeIso(streak.startTimeMillis, zone)} → " +
                            TimeFormatters.formatDateTimeIso(streak.endTimeMillis, zone),
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (streak.note.isNotBlank()) {
                        Text(
                            text = streak.note,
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
}
