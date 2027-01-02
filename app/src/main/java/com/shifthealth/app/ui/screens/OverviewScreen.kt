package com.shifthealth.app.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shifthealth.app.R
import com.shifthealth.app.data.local.SleepSessionEntity
import com.shifthealth.app.domain.BedtimeScheduler
import com.shifthealth.app.domain.CultivationRealms
import com.shifthealth.app.domain.DisciplineMilestones
import com.shifthealth.app.domain.DisciplineQuoteRepository
import com.shifthealth.app.model.CultivationTrackMode
import com.shifthealth.app.model.QuoteLanguageMode
import com.shifthealth.app.model.ShiftType
import com.shifthealth.app.model.ThemeStyle
import com.shifthealth.app.ui.ShiftHealthUiState
import com.shifthealth.app.ui.components.CalmModeDialog
import com.shifthealth.app.ui.components.CultivationJadeSealIcon
import com.shifthealth.app.ui.components.FireFlameIcon
import com.shifthealth.app.ui.components.HealingMoonCard
import com.shifthealth.app.ui.components.LivingCultivationCanvas
import com.shifthealth.app.ui.components.LivingFireCanvas
import com.shifthealth.app.ui.components.LivingGardenCanvas
import com.shifthealth.app.ui.components.LivingWarriorCanvas
import com.shifthealth.app.ui.components.NatureLeafIcon
import com.shifthealth.app.ui.components.OverviewBotanicalAccent
import com.shifthealth.app.ui.components.OverviewCultivationAccent
import com.shifthealth.app.ui.components.OverviewFireAccent
import com.shifthealth.app.ui.components.OverviewRtocAccent
import com.shifthealth.app.ui.components.OverviewWarriorAccent
import com.shifthealth.app.ui.components.PendingRestSessionsCard
import com.shifthealth.app.ui.components.QuoteBotanicalWatermark
import com.shifthealth.app.ui.components.QuoteCultivationWatermark
import com.shifthealth.app.ui.components.QuoteDetailDialog
import com.shifthealth.app.ui.components.QuoteFireWatermark
import com.shifthealth.app.ui.components.QuoteLibraryDialog
import com.shifthealth.app.ui.components.QuoteRtocWatermark
import com.shifthealth.app.ui.components.QuoteWarriorWatermark
import com.shifthealth.app.ui.components.ResetStreakStep1Dialog
import com.shifthealth.app.ui.components.ResetStreakStep2Dialog
import com.shifthealth.app.ui.components.RtocInkBrushIcon
import com.shifthealth.app.ui.components.WarriorShieldSwordIcon
import com.shifthealth.app.ui.components.fireStageForDays
import com.shifthealth.app.ui.components.formatGoldenStarsSuffix
import com.shifthealth.app.ui.components.formatStageDisplayTitle
import com.shifthealth.app.ui.components.plantStageForDays
import com.shifthealth.app.ui.components.warriorStageForDays
import com.shifthealth.app.ui.theme.LocalGardenColors
import com.shifthealth.app.ui.theme.QuoteSerifTextStyle
import com.shifthealth.app.ui.theme.QuoteSourceSerifStyle
import com.shifthealth.app.ui.theme.shiftColor
import com.shifthealth.app.util.LocaleHelper
import com.shifthealth.app.util.TimeFormatters
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OverviewScreen(
    uiState: ShiftHealthUiState,
    isDarkTheme: Boolean,
    onQuickToggleThemeStyle: () -> Unit,
    onQuickToggleLightDark: () -> Unit,
    onSelectShift: (LocalDate, ShiftType) -> Unit,
    onOpenSettingsPermissions: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenGardenTab: () -> Unit,
    onSkipNextBedtime: () -> Unit,
    onToggleWorkoutForDate: (LocalDate) -> Unit,
    onUpdateWorkoutWeeklyGoal: (Int) -> Unit,
    onConfirmPendingSleep: (SleepSessionEntity) -> Unit,
    onDismissPendingSleep: (SleepSessionEntity) -> Unit,
    onResetCurrentStreak: (resetTimeMillis: Long, note: String) -> Unit,
    onUpdateQuoteLanguage: (QuoteLanguageMode) -> Unit,
    onToggleFavoriteQuote: (String) -> Unit,
    onUpdateRecoveryQuestStep: (stepIndex: Int, done: Boolean) -> Unit,
    onDismissRecoveryQuest: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val gardenColors = LocalGardenColors.current
    val appLanguage = LocaleHelper.getCurrentLanguage(context)
    val settings = uiState.settings
    val today = uiState.todayDate
    val tomorrow = today.plusDays(1)

    // Real-time ticking clock for the Hero Discipline counter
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

    // Auto-collapse Recovery Quest with gentle celebration once all 3 steps are ticked
    val recoveryQuest = settings.recoveryQuest
    LaunchedEffect(recoveryQuest.isActive, recoveryQuest.isAllCompleted) {
        if (recoveryQuest.isActive && recoveryQuest.isAllCompleted) {
            onShowMessage(context.getString(R.string.recovery_quest_done_msg))
            delay(2200L)
            onDismissRecoveryQuest()
        }
    }

    var showShiftSheet by remember { mutableStateOf(false) }
    var showSleepQuickSheet by remember { mutableStateOf(false) }
    var showWorkoutQuickSheet by remember { mutableStateOf(false) }
    var showQuoteDetail by remember { mutableStateOf(false) }
    var showQuoteLibrary by remember { mutableStateOf(false) }
    var showCalmMode by remember { mutableStateOf(false) }
    var showResetStep1 by remember { mutableStateOf(false) }
    var showResetStep2 by remember { mutableStateOf(false) }

    val startMillis = uiState.currentStreakStartMillis
    val elapsedMillis = (nowMillis - startMillis).coerceAtLeast(0L)
    val currentCompleteDays = elapsedMillis / 86_400_000L
    val currentHours = (elapsedMillis % 86_400_000L) / 3_600_000L
    val currentMinutes = (elapsedMillis % 3_600_000L) / 60_000L
    val currentSeconds = (elapsedMillis % 60_000L) / 1000L
    val clockText = String.format(Locale.US, "%02d:%02d:%02d", currentHours, currentMinutes, currentSeconds)

    val dayMillis = 24L * 3_600_000L
    val latestResetEnd = uiState.latestResetEndMillis
    val showAntiChaserShield = elapsedMillis < dayMillis &&
        latestResetEnd != null &&
        (nowMillis - latestResetEnd) in 0L until dayMillis
    val shieldRemainingMillis = (dayMillis - elapsedMillis).coerceAtLeast(0L)
    val shieldRemHours = (shieldRemainingMillis / 3_600_000L).toInt()
    val shieldRemMinutes = ((shieldRemainingMillis % 3_600_000L) / 60_000L).toInt()

    val themeStyle = settings.themeStyle
    val bestOverallDays = (maxOf(uiState.bestHistoricalStreakMillis, elapsedMillis) / 86_400_000L).toInt()
    val bestHistoricalCompleteDays = uiState.bestHistoricalStreakMillis / 86_400_000L
    val nextTarget = DisciplineMilestones.nextTarget(elapsedMillis, themeStyle)
    val milestoneProgress = nextTarget.progress

    val effectiveQuoteLang = DisciplineQuoteRepository.resolveEffectiveLanguage(
        mode = settings.quoteLanguage,
        appLanguage = appLanguage
    )
    val showCompanionTranslation = settings.showQuoteTranslation && effectiveQuoteLang != appLanguage

    val workoutProgress = if (settings.workoutWeeklyGoal > 0) {
        (uiState.weeklyWorkoutsDone.toFloat() / settings.workoutWeeklyGoal.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val martialRealm = CultivationRealms.martialRealmForElapsed(elapsedMillis)
    val healthCultivationPoints = CultivationRealms.computeHealthCultivationPoints(
        currentCompleteDays = currentCompleteDays,
        totalGoodSleeps = uiState.sleepStreakStats.totalGoodSleeps,
        totalWorkoutsDone = settings.completedWorkoutDates.size,
        bestHistoricalCompleteDays = bestHistoricalCompleteDays
    )
    val immortalRealm = CultivationRealms.immortalRealmForPoints(healthCultivationPoints)
    val isWorkoutDoneToday = uiState.isWorkoutDoneToday ||
        (recoveryQuest.isActive && recoveryQuest.step1BodyDone)
    val isLatestSleepGood = uiState.latestSleep?.isGoodSleep == true
    val isMindDisturbed = showAntiChaserShield || (uiState.latestSleep != null && !isLatestSleepGood)

    val heroStageTitle: String
    val heroStageStars: String
    val cultVisualTier: Int
    when (themeStyle) {
        ThemeStyle.RTOC, ThemeStyle.CULTIVATION -> {
            if (settings.cultivationTrackMode == CultivationTrackMode.IMMORTAL_DAO) {
                val base = stringResource(immortalRealm.nameRes)
                val withQi = if (immortalRealm.qiStarLevel != null) {
                    stringResource(R.string.rtoc_qi_star_format, base, immortalRealm.qiStarLevel)
                } else {
                    base
                }
                heroStageTitle = if (immortalRealm.infiniteTierNumber >= 2) {
                    stringResource(R.string.warrior_infinite_tier_format, withQi, immortalRealm.infiniteTierNumber)
                } else {
                    withQi
                }
                heroStageStars = formatGoldenStarsSuffix(immortalRealm.extraStarCount)
                cultVisualTier = immortalRealm.visualTier
            } else {
                val base = stringResource(martialRealm.nameRes)
                heroStageTitle = if (martialRealm.infiniteTierNumber >= 2) {
                    stringResource(R.string.warrior_infinite_tier_format, base, martialRealm.infiniteTierNumber)
                } else {
                    base
                }
                heroStageStars = formatGoldenStarsSuffix(martialRealm.extraStarCount)
                cultVisualTier = martialRealm.visualTier
            }
        }
        ThemeStyle.WARRIOR -> {
            val stage = warriorStageForDays(currentCompleteDays)
            heroStageTitle = formatStageDisplayTitle(stage, ThemeStyle.WARRIOR)
            heroStageStars = formatGoldenStarsSuffix(stage.extraStarCount)
            cultVisualTier = stage.stageIndex
        }
        ThemeStyle.FIRE -> {
            val stage = fireStageForDays(currentCompleteDays)
            heroStageTitle = formatStageDisplayTitle(stage, ThemeStyle.FIRE)
            heroStageStars = formatGoldenStarsSuffix(stage.extraStarCount)
            cultVisualTier = stage.stageIndex
        }
        ThemeStyle.NATURE -> {
            val stage = plantStageForDays(currentCompleteDays)
            heroStageTitle = formatStageDisplayTitle(stage, ThemeStyle.NATURE)
            heroStageStars = formatGoldenStarsSuffix(stage.extraStarCount)
            cultVisualTier = stage.stageIndex
        }
    }

    val topGlowColors = when (themeStyle) {
        ThemeStyle.WARRIOR -> if (isDarkTheme) {
            listOf(
                Color(0xFFC64848).copy(alpha = 0.11f),
                Color(0xFFFF784E).copy(alpha = 0.04f),
                Color.Transparent
            )
        } else {
            listOf(
                Color(0xFFD84315).copy(alpha = 0.10f),
                Color(0xFFA86F24).copy(alpha = 0.05f),
                Color.Transparent
            )
        }
        ThemeStyle.RTOC -> if (isDarkTheme) {
            listOf(
                Color(0xFF8CC4A3).copy(alpha = 0.11f),
                Color(0xFFE0857C).copy(alpha = 0.05f),
                Color.Transparent
            )
        } else {
            listOf(
                Color(0xFF3B6E57).copy(alpha = 0.09f),
                Color(0xFFB3534A).copy(alpha = 0.04f),
                Color.Transparent
            )
        }
        ThemeStyle.CULTIVATION -> if (isDarkTheme) {
            listOf(
                Color(0xFFD6A85C).copy(alpha = 0.11f),
                Color(0xFFB984C4).copy(alpha = 0.06f),
                Color.Transparent
            )
        } else {
            listOf(
                Color(0xFF2C7A5B).copy(alpha = 0.10f),
                Color(0xFFC68B2C).copy(alpha = 0.04f),
                Color.Transparent
            )
        }
        ThemeStyle.FIRE -> if (isDarkTheme) {
            listOf(
                Color(0xFFFF7268).copy(alpha = 0.11f),
                Color(0xFFFF9BB0).copy(alpha = 0.06f),
                Color.Transparent
            )
        } else {
            listOf(
                Color(0xFFD9483B).copy(alpha = 0.09f),
                Color(0xFFF08A3C).copy(alpha = 0.05f),
                Color.Transparent
            )
        }
        ThemeStyle.NATURE -> if (isDarkTheme) {
            listOf(
                Color(0xFF72C496).copy(alpha = 0.11f),
                Color.Transparent
            )
        } else {
            listOf(
                Color(0xFFE6F4E4).copy(alpha = 0.45f),
                Color(0xFF2E7D52).copy(alpha = 0.08f),
                Color.Transparent
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Subtle atmospheric morning sunlight / moonlight wash at top of Home
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .background(Brush.verticalGradient(topGlowColors))
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
        // 1. REFINED TOP BAR (Emblem Medallion + Brand + Shift Pill + Optional Permission Warning + Tri-Skin & Brightness)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(12.dp),
                        shadowElevation = 1.dp
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            when (themeStyle) {
                                ThemeStyle.WARRIOR -> OverviewWarriorAccent(modifier = Modifier.size(24.dp))
                                ThemeStyle.RTOC -> OverviewRtocAccent(modifier = Modifier.size(24.dp))
                                ThemeStyle.CULTIVATION -> OverviewCultivationAccent(modifier = Modifier.size(24.dp))
                                ThemeStyle.FIRE -> OverviewFireAccent(modifier = Modifier.size(24.dp))
                                ThemeStyle.NATURE -> OverviewBotanicalAccent(modifier = Modifier.size(24.dp))
                            }
                        }
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${TimeFormatters.shortDayOfWeek(context, today)}, ${TimeFormatters.formatDateShort(today)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Compact Shift Pill -> opens Quick Shift BottomSheet
                    val shiftAccent = shiftColor(uiState.todayShift)
                    val shiftCompactText = if (uiState.todayShift == ShiftType.OFF) {
                        stringResource(uiState.todayShift.shortLabelRes)
                    } else {
                        val compactRange = stringResource(uiState.todayShift.timeRangeRes).replace(" - ", "-")
                        "${stringResource(uiState.todayShift.shortLabelRes)}: $compactRange"
                    }
                    Surface(
                        color = shiftAccent.copy(alpha = 0.13f),
                        border = BorderStroke(0.9.dp, shiftAccent.copy(alpha = 0.42f)),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { showShiftSheet = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = shiftCompactText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = shiftAccent,
                                maxLines = 1
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = null,
                                tint = shiftAccent,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    // Compact Warning Triangle Icon when HyperOS/background permissions are missing
                    if (!uiState.permissions.allCorePermissionsGranted) {
                        FilledTonalIconButton(
                            onClick = onOpenSettingsPermissions,
                            modifier = Modifier.size(34.dp),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = gardenColors.warning.copy(alpha = 0.16f),
                                contentColor = gardenColors.warning
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = stringResource(R.string.home_perm_warning_cd),
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }

                    // 1-Tap Quad-Skin Switch (NATURE -> WARRIOR -> CULTIVATION -> FIRE -> NATURE)
                    FilledTonalIconButton(
                        onClick = onQuickToggleThemeStyle,
                        modifier = Modifier.size(34.dp),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        when (themeStyle) {
                            ThemeStyle.NATURE -> NatureLeafIcon(
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(17.dp)
                            )
                            ThemeStyle.WARRIOR -> WarriorShieldSwordIcon(
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(17.dp)
                            )
                            ThemeStyle.RTOC -> RtocInkBrushIcon(
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(17.dp)
                            )
                            ThemeStyle.CULTIVATION -> CultivationJadeSealIcon(
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(17.dp)
                            )
                            ThemeStyle.FIRE -> FireFlameIcon(
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }

                    // 1-Tap Light/Dark Mode Toggle (only updates the currently active theme's brightness)
                    FilledTonalIconButton(
                        onClick = onQuickToggleLightDark,
                        modifier = Modifier.size(34.dp),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = stringResource(R.string.theme_quick_toggle_desc),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }

        // 2. EDITORIAL QUOTE SANCTUARY CARD (Serif wisdom + left accent ribbon + subtle watermark)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = gardenColors.softPinkSurface),
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.30f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { showQuoteDetail = true }
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    when (themeStyle) {
                        ThemeStyle.WARRIOR -> QuoteWarriorWatermark(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(96.dp)
                        )
                        ThemeStyle.RTOC -> QuoteRtocWatermark(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(96.dp)
                        )
                        ThemeStyle.CULTIVATION -> QuoteCultivationWatermark(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(96.dp)
                        )
                        ThemeStyle.FIRE -> QuoteFireWatermark(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(96.dp)
                        )
                        ThemeStyle.NATURE -> QuoteBotanicalWatermark(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(96.dp)
                        )
                    }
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
                                .padding(horizontal = 15.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "\u201C${currentQuote.text(effectiveQuoteLang)}\u201D",
                                style = QuoteSerifTextStyle,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis
                            )

                            if (showCompanionTranslation) {
                                Text(
                                    text = currentQuote.text(appLanguage),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontStyle = FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "\u2014 ${currentQuote.source(effectiveQuoteLang)}",
                                    style = QuoteSourceSerifStyle,
                                    fontStyle = FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.secondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                                        shape = RoundedCornerShape(9.dp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(9.dp))
                                            .clickable {
                                                val modes = QuoteLanguageMode.entries
                                                val nextIdx = (modes.indexOf(settings.quoteLanguage) + 1) % modes.size
                                                onUpdateQuoteLanguage(modes[nextIdx])
                                            }
                                    ) {
                                        Text(
                                            text = settings.quoteLanguage.pillLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            currentQuote = DisciplineQuoteRepository.randomQuote(currentQuote.id)
                                        },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = stringResource(R.string.discipline_quote_shuffle),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = { showQuoteLibrary = true },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MenuBook,
                                            contentDescription = stringResource(R.string.discipline_quote_library),
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. HERO CARD: LIVING SANCTUARY CANVAS (42%) + LIVE DISCIPLINE COUNTER (58%)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Slim 24h Anti-Chaser Shield / RTOC Heart-Demon Warning Strip when active
                    if (showAntiChaserShield || (themeStyle.isAnyCultivation && isMindDisturbed)) {
                        Surface(
                            color = gardenColors.warning.copy(alpha = 0.14f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showCalmMode = true }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (themeStyle.isAnyCultivation) Icons.Rounded.WarningAmber else Icons.Rounded.Shield,
                                        contentDescription = null,
                                        tint = gardenColors.warning,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (themeStyle.isAnyCultivation) {
                                            stringResource(R.string.rtoc_heart_demon_warning)
                                        } else {
                                            stringResource(
                                                R.string.home_hero_shield_strip,
                                                shieldRemHours,
                                                shieldRemMinutes
                                            )
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = gardenColors.warning,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.discipline_calm_mode),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = gardenColors.warning
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left Column (~43%): Mini Tri-Skin Canvas + Stage/Realm Pill
                        Column(
                            modifier = Modifier
                                .weight(0.43f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenGardenTab() },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Crossfade(
                                targetState = themeStyle,
                                animationSpec = tween(durationMillis = 360),
                                label = "home_hero_scene_crossfade"
                            ) { style ->
                                when (style) {
                                    ThemeStyle.WARRIOR -> LivingWarriorCanvas(
                                        completeDays = currentCompleteDays,
                                        weeklyWorkoutsDone = uiState.weeklyWorkoutsDone,
                                        weeklyWorkoutGoal = settings.workoutWeeklyGoal,
                                        goodSleepStreak = uiState.sleepStreakStats.currentStreak,
                                        isWorkoutDoneToday = isWorkoutDoneToday,
                                        isLatestSleepGood = isLatestSleepGood,
                                        animationsEnabled = settings.gardenAnimationsEnabled,
                                        compact = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(152.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                    )
                                    ThemeStyle.RTOC, ThemeStyle.CULTIVATION -> LivingCultivationCanvas(
                                        visualTier = cultVisualTier,
                                        isInkWash = (style == ThemeStyle.RTOC),
                                        weeklyWorkoutsDone = uiState.weeklyWorkoutsDone,
                                        weeklyWorkoutGoal = settings.workoutWeeklyGoal,
                                        goodSleepStreak = uiState.sleepStreakStats.currentStreak,
                                        isWorkoutDoneToday = isWorkoutDoneToday,
                                        isLatestSleepGood = isLatestSleepGood,
                                        isMindDisturbed = isMindDisturbed,
                                        animationsEnabled = settings.gardenAnimationsEnabled,
                                        compact = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(152.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                    )
                                    ThemeStyle.FIRE -> LivingFireCanvas(
                                        completeDays = currentCompleteDays,
                                        weeklyWorkoutsDone = uiState.weeklyWorkoutsDone,
                                        weeklyWorkoutGoal = settings.workoutWeeklyGoal,
                                        goodSleepStreak = uiState.sleepStreakStats.currentStreak,
                                        isWorkoutDoneToday = isWorkoutDoneToday,
                                        isLatestSleepGood = isLatestSleepGood,
                                        animationsEnabled = settings.gardenAnimationsEnabled,
                                        compact = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(152.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                    )
                                    ThemeStyle.NATURE -> LivingGardenCanvas(
                                        completeDays = currentCompleteDays,
                                        weeklyWorkoutsDone = uiState.weeklyWorkoutsDone,
                                        weeklyWorkoutGoal = settings.workoutWeeklyGoal,
                                        goodSleepStreak = uiState.sleepStreakStats.currentStreak,
                                        isWorkoutDoneToday = isWorkoutDoneToday,
                                        isLatestSleepGood = isLatestSleepGood,
                                        animationsEnabled = settings.gardenAnimationsEnabled,
                                        compact = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(152.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                    )
                                }
                            }
                            Surface(
                                color = gardenColors.softGreenSurface,
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = heroStageTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (heroStageStars.isNotEmpty()) {
                                        Text(
                                            text = heroStageStars,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = gardenColors.gold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // Right Column (~57%): Live Counter + Milestone + Meta + Calm/Reset Actions
                        Column(
                            modifier = Modifier.weight(0.57f),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.home_hero_discipline_label),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = stringResource(R.string.home_hero_days_value, currentCompleteDays.toInt()),
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontSize = 28.sp,
                                        lineHeight = 32.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(9.dp)
                                ) {
                                    Text(
                                        text = clockText,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.home_hero_next_goal, nextTarget.targetDays),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${(milestoneProgress * 100f).toInt()}%",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { milestoneProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            }

                            Text(
                                text = stringResource(
                                    R.string.home_hero_meta_stats,
                                    bestOverallDays,
                                    uiState.cleanRateStats.cleanRate30Percent
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { showCalmMode = true },
                                    shape = RoundedCornerShape(13.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SelfImprovement,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = stringResource(R.string.discipline_calm_mode),
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                OutlinedIconButton(
                                    onClick = { showResetStep1 = true },
                                    shape = RoundedCornerShape(13.dp),
                                    border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)),
                                    colors = IconButtonDefaults.outlinedIconButtonColors(
                                        contentColor = MaterialTheme.colorScheme.tertiary
                                    ),
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RestartAlt,
                                        contentDescription = stringResource(R.string.discipline_reset_record),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. REFINED 2-COLUMN HEALTH BENTO ROW (Today's Workout | Sleep & Healing Moon)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                // Left Tile: Today's Home Workout + Weekly Progress Bar -> opens Quick Workout BottomSheet
                val recommendedWorkout = uiState.todayRecommendedWorkout
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        0.9.dp,
                        if (uiState.isWorkoutDoneToday) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { showWorkoutQuickSheet = true }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FitnessCenter,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            if (uiState.isWorkoutDoneToday) {
                                Surface(
                                    color = gardenColors.success.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = stringResource(R.string.workout_done_badge),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = gardenColors.success,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            } else {
                                Text(
                                    text = stringResource(
                                        R.string.workout_week_ratio_short,
                                        uiState.weeklyWorkoutsDone,
                                        settings.workoutWeeklyGoal
                                    ),
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(R.string.home_health_workout_title),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(recommendedWorkout.titleRes),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(workoutProgress)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                MaterialTheme.colorScheme.primary,
                                                MaterialTheme.colorScheme.secondary
                                            )
                                        )
                                    )
                            )
                        }
                    }
                }

                // Right Tile: Latest Sleep + Good Sleep Indicator + Next Bedtime
                val latestSleep = uiState.latestSleep
                val nextBedtime = uiState.nextBedtime
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { showSleepQuickSheet = true }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.secondaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NightsStay,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            if (latestSleep?.isGoodSleep == true) {
                                Surface(
                                    color = gardenColors.success.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = stringResource(R.string.home_health_sleep_early_ok),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = gardenColors.success,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            } else if (latestSleep != null) {
                                Surface(
                                    color = gardenColors.warning.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = gardenColors.warning,
                                        modifier = Modifier
                                            .padding(horizontal = 6.dp, vertical = 3.dp)
                                            .size(13.dp)
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(R.string.home_health_sleep_title),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (latestSleep != null) {
                                    TimeFormatters.formatDuration(context, latestSleep.durationMinutes)
                                } else {
                                    stringResource(R.string.home_health_sleep_none)
                                },
                                style = if (latestSleep != null) {
                                    MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum")
                                } else {
                                    MaterialTheme.typography.titleSmall
                                },
                                fontWeight = FontWeight.ExtraBold,
                                color = if (latestSleep != null) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Text(
                            text = if (nextBedtime != null) {
                                stringResource(
                                    R.string.home_health_bedtime_short,
                                    TimeFormatters.formatClock(
                                        nextBedtime.triggerAt.hour,
                                        nextBedtime.triggerAt.minute
                                    )
                                )
                            } else {
                                stringResource(R.string.home_health_bedtime_off)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // ==================== BELOW THE FOLD ====================

        if (uiState.pendingRestSessions.isNotEmpty()) {
            item {
                PendingRestSessionsCard(
                    pendingSessions = uiState.pendingRestSessions,
                    onConfirm = onConfirmPendingSleep,
                    onDismiss = onDismissPendingSleep
                )
            }
        }

        if (recoveryQuest.isActive) {
            item {
                RecoveryQuestCard(
                    quest = recoveryQuest,
                    onToggleStep = onUpdateRecoveryQuestStep,
                    onDismiss = onDismissRecoveryQuest
                )
            }
        }

        // Full Quick Shift Schedule Card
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
                                    if (settings.autoRotateEnabled) R.string.overview_mode_auto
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

        // Next Bedtime Card with 1-Tap "Đi ngủ ngay"
        item {
            val nextBedtime = uiState.nextBedtime
            val skipUntil = settings.skipNextBedtimeReminderUntil
            val isCurrentlySkipped = skipUntil > nowMillis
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
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Alarm,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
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

        // Healing Moon Card ("Vầng Trăng Dưỡng Sinh")
        item {
            HealingMoonCard(stats = uiState.sleepStreakStats)
        }

        item { Spacer(modifier = Modifier.height(6.dp)) }
        }
    }

    // ==================== MODALS & BOTTOM SHEETS ====================

    if (showShiftSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showShiftSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = stringResource(R.string.home_shift_sheet_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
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

    if (showSleepQuickSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSleepQuickSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.home_sleep_sheet_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                HealingMoonCard(stats = uiState.sleepStreakStats)
                uiState.latestSleep?.let { latest ->
                    Surface(
                        color = gardenColors.softPinkSurface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = TimeFormatters.formatDuration(context, latest.durationMinutes),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${TimeFormatters.formatTimeMillis(latest.startTimeMillis)} - " +
                                        "${TimeFormatters.formatTimeMillis(latest.endTimeMillis)} • " +
                                        TimeFormatters.formatDateMillis(latest.endTimeMillis),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            ShiftBadgePill(shift = ShiftType.fromCode(latest.shiftContext))
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onSkipNextBedtime()
                            showSleepQuickSheet = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.NotificationsOff, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.bedtime_sleep_now_btn), maxLines = 1)
                    }
                    FilledTonalButton(
                        onClick = {
                            showSleepQuickSheet = false
                            onOpenStatistics()
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.home_sleep_sheet_stats_btn), maxLines = 1)
                    }
                }
            }
        }
    }

    if (showWorkoutQuickSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val recommended = uiState.todayRecommendedWorkout
        ModalBottomSheet(
            onDismissRequest = { showWorkoutQuickSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp)
                    .padding(bottom = 24.dp),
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
                            imageVector = Icons.Rounded.FitnessCenter,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(R.string.workout_sheet_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = stringResource(
                                R.string.workout_week_progress_pill,
                                uiState.weeklyWorkoutsDone,
                                settings.workoutWeeklyGoal
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Today's recommended home workout routine
                Surface(
                    color = gardenColors.softGreenSurface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(recommended.titleRes),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(R.string.workout_duration_mins, recommended.defaultMinutes),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = stringResource(recommended.descRes),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = stringResource(recommended.exercisesRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // 1-Tap Mark Today Completed button
                Button(
                    onClick = {
                        onToggleWorkoutForDate(today)
                        val msg = context.getString(
                            if (uiState.isWorkoutDoneToday) R.string.workout_unmarked_snackbar
                            else R.string.workout_completed_snackbar
                        )
                        onShowMessage(msg)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (uiState.isWorkoutDoneToday) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        contentColor = if (uiState.isWorkoutDoneToday) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimary
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = if (uiState.isWorkoutDoneToday) Icons.Rounded.Check else Icons.Rounded.FitnessCenter,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            if (uiState.isWorkoutDoneToday) R.string.workout_done_today_btn
                            else R.string.workout_mark_today_btn
                        )
                    )
                }

                // Interactive 7-day check strip
                Text(
                    text = stringResource(R.string.workout_last_7_days_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    uiState.last7DayWorkouts.forEach { dayStat ->
                        val isTodayCell = dayStat.date == today
                        Surface(
                            color = if (dayStat.completed) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            border = BorderStroke(
                                width = if (isTodayCell) 1.5.dp else 1.dp,
                                color = if (dayStat.completed || isTodayCell) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline
                                }
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onToggleWorkoutForDate(dayStat.date) }
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = TimeFormatters.shortDayOfWeek(context, dayStat.date),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (dayStat.completed) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                Text(
                                    text = if (dayStat.completed) "✓" else "·",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (dayStat.completed) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }

                // Weekly goal selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.workout_weekly_goal_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(3, 4, 5, 6).forEach { target ->
                            FilterChip(
                                selected = settings.workoutWeeklyGoal == target,
                                onClick = { onUpdateWorkoutWeeklyGoal(target) },
                                label = { Text("$target") }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showQuoteDetail) {
        QuoteDetailDialog(
            quote = currentQuote,
            appLanguage = appLanguage,
            quoteLanguageMode = settings.quoteLanguage,
            isFavorite = currentQuote.id in settings.favoriteQuoteIds,
            onToggleFavorite = onToggleFavoriteQuote,
            onDismiss = { showQuoteDetail = false }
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

    if (showCalmMode) {
        CalmModeDialog(
            appLanguage = appLanguage,
            quoteLanguageMode = settings.quoteLanguage,
            showQuoteTranslation = settings.showQuoteTranslation,
            onDismiss = { showCalmMode = false }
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
