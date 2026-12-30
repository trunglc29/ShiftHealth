package com.shifthealth.app.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.shifthealth.app.R
import com.shifthealth.app.domain.DisciplineQuoteRepository
import com.shifthealth.app.model.ThemeMode
import com.shifthealth.app.model.ThemeStyle
import com.shifthealth.app.ui.components.QuoteDetailDialog
import com.shifthealth.app.ui.components.WarriorShieldSwordIcon
import com.shifthealth.app.ui.screens.DisciplineScreen
import com.shifthealth.app.ui.screens.OverviewScreen
import com.shifthealth.app.ui.screens.SettingsScreen
import com.shifthealth.app.ui.screens.StatisticsScreen
import com.shifthealth.app.util.LocaleHelper
import com.shifthealth.app.util.TimeFormatters

private enum class ShiftHealthTab(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector
) {
    OVERVIEW("overview", R.string.nav_overview, Icons.Rounded.Home),
    DISCIPLINE("discipline", R.string.nav_discipline, Icons.Rounded.Park),
    STATISTICS("statistics", R.string.nav_statistics, Icons.Rounded.BarChart),
    SETTINGS("settings", R.string.nav_settings, Icons.Rounded.Settings)
}

@Composable
fun ShiftHealthNavHost(
    viewModel: ShiftHealthViewModel,
    isDarkTheme: Boolean,
    openedQuoteId: String? = null,
    onConsumeOpenedQuote: () -> Unit = {}
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    fun navigateToTab(tab: ShiftHealthTab) {
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            val isWarrior = uiState.settings.themeStyle == ThemeStyle.WARRIOR
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                ShiftHealthTab.entries.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val labelRes = if (tab == ShiftHealthTab.DISCIPLINE && isWarrior) {
                        R.string.nav_battlefield
                    } else {
                        tab.labelRes
                    }
                    val label = stringResource(labelRes)
                    NavigationBarItem(
                        selected = selected,
                        onClick = { navigateToTab(tab) },
                        icon = {
                            if (tab == ShiftHealthTab.DISCIPLINE && isWarrior) {
                                WarriorShieldSwordIcon(
                                    tint = LocalContentColor.current,
                                    modifier = Modifier.size(24.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = label
                                )
                            }
                        },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ShiftHealthTab.OVERVIEW.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(ShiftHealthTab.OVERVIEW.route) {
                OverviewScreen(
                    uiState = uiState,
                    isDarkTheme = isDarkTheme,
                    onQuickToggleThemeStyle = {
                        viewModel.toggleThemeStyle()
                    },
                    onQuickToggleLightDark = {
                        viewModel.updateActiveThemeMode(
                            if (isDarkTheme) ThemeMode.LIGHT else ThemeMode.DARK
                        )
                    },
                    onSelectShift = { date, shift ->
                        viewModel.selectShiftForDate(date, shift)
                    },
                    onOpenSettingsPermissions = {
                        navigateToTab(ShiftHealthTab.SETTINGS)
                    },
                    onOpenStatistics = {
                        navigateToTab(ShiftHealthTab.STATISTICS)
                    },
                    onOpenGardenTab = {
                        navigateToTab(ShiftHealthTab.DISCIPLINE)
                    },
                    onSkipNextBedtime = {
                        viewModel.skipNextBedtimeFor6Hours()
                        val msg = context.getString(R.string.bedtime_sleep_now_snackbar)
                        coroutineScope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(
                                message = msg,
                                duration = SnackbarDuration.Short
                            )
                        }
                    },
                    onUpdateTodaySteps = { newSteps ->
                        viewModel.updateTodayStepsManually(newSteps)
                        val msg = context.getString(
                            R.string.steps_edit_saved_snackbar,
                            TimeFormatters.formatNumber(newSteps)
                        )
                        coroutineScope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(
                                message = msg,
                                duration = SnackbarDuration.Short
                            )
                        }
                    },
                    onConfirmPendingSleep = { session ->
                        viewModel.confirmPendingSleep(session)
                    },
                    onDismissPendingSleep = { session ->
                        viewModel.dismissPendingSleep(session)
                    },
                    onResetCurrentStreak = { resetMillis, note ->
                        viewModel.resetCurrentStreak(resetMillis, note)
                    },
                    onUpdateQuoteLanguage = { mode ->
                        viewModel.updateQuoteLanguage(mode)
                    },
                    onToggleFavoriteQuote = { quoteId ->
                        viewModel.toggleFavoriteQuote(quoteId)
                    },
                    onUpdateRecoveryQuestStep = { step, done ->
                        viewModel.updateRecoveryQuestStep(step, done)
                    },
                    onDismissRecoveryQuest = {
                        viewModel.dismissRecoveryQuest()
                    },
                    onShowMessage = { msg ->
                        coroutineScope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(
                                message = msg,
                                duration = SnackbarDuration.Short
                            )
                        }
                    }
                )
            }

            composable(ShiftHealthTab.STATISTICS.route) {
                StatisticsScreen(
                    uiState = uiState,
                    onSaveSleepSession = { existingId, startMillis, endMillis, shift, note ->
                        viewModel.saveSleepSession(existingId, startMillis, endMillis, shift, note)
                    },
                    onDeleteSleepSession = { session ->
                        viewModel.deleteSleepSession(session)
                    },
                    onConfirmPendingSleep = { session ->
                        viewModel.confirmPendingSleep(session)
                    },
                    onDismissPendingSleep = { session ->
                        viewModel.dismissPendingSleep(session)
                    }
                )
            }

            composable(ShiftHealthTab.DISCIPLINE.route) {
                DisciplineScreen(
                    uiState = uiState,
                    onResetCurrentStreak = { resetMillis, note ->
                        viewModel.resetCurrentStreak(resetMillis, note)
                    },
                    onEditCurrentStartTime = { newStartMillis ->
                        viewModel.editCurrentStreakStartTime(newStartMillis)
                    },
                    onSaveStreak = { existingId, startMillis, endMillis, note ->
                        viewModel.saveDisciplineStreak(existingId, startMillis, endMillis, note)
                    },
                    onDeleteStreak = { streak ->
                        viewModel.deleteDisciplineStreak(streak)
                    },
                    onBulkImport = { rawText, onResult ->
                        viewModel.bulkImportIronWill(rawText, onResult)
                    },
                    onUpdateQuoteLanguage = { mode ->
                        viewModel.updateQuoteLanguage(mode)
                    },
                    onToggleFavoriteQuote = { quoteId ->
                        viewModel.toggleFavoriteQuote(quoteId)
                    },
                    onUpdateRecoveryQuestStep = { step, done ->
                        viewModel.updateRecoveryQuestStep(step, done)
                    },
                    onDismissRecoveryQuest = {
                        viewModel.dismissRecoveryQuest()
                    },
                    onShowMessage = { msg ->
                        coroutineScope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(
                                message = msg,
                                duration = SnackbarDuration.Short
                            )
                        }
                    }
                )
            }

            composable(ShiftHealthTab.SETTINGS.route) {
                SettingsScreen(
                    uiState = uiState,
                    onUpdateThemeStyle = { style ->
                        viewModel.updateThemeStyle(style)
                    },
                    onUpdateNatureThemeMode = { mode ->
                        viewModel.updateNatureThemeMode(mode)
                    },
                    onUpdateWarriorThemeMode = { mode ->
                        viewModel.updateWarriorThemeMode(mode)
                    },
                    onUpdateQuoteLanguage = { mode ->
                        viewModel.updateQuoteLanguage(mode)
                    },
                    onUpdateShowQuoteTranslation = { show ->
                        viewModel.updateShowQuoteTranslation(show)
                    },
                    onUpdateStepGoal = { goal ->
                        viewModel.updateStepGoal(goal)
                    },
                    onUpdateSleepThreshold = { mins ->
                        viewModel.updateSleepThresholdMinutes(mins)
                    },
                    onUpdateAutoRotation = { enabled, anchorDate, anchorShift ->
                        viewModel.updateAutoRotation(enabled, anchorDate, anchorShift)
                    },
                    onUpdateBedtime = { shift, config ->
                        viewModel.updateBedtime(shift, config)
                    },
                    onUpdateBufferK3Bedtime = { config ->
                        viewModel.updateBufferK3Bedtime(config)
                    },
                    onUpdateTightK2ToK1Bedtime = { config ->
                        viewModel.updateTightK2ToK1Bedtime(config)
                    },
                    onUpdateGoodSleepNotification = { enabled ->
                        viewModel.updateGoodSleepNotificationEnabled(enabled)
                    },
                    onUpdateBedtimeAntiDisturbMode = { mode ->
                        viewModel.updateBedtimeAntiDisturbMode(mode)
                    },
                    onUpdateBedtimeIdleThreshold = { minutes ->
                        viewModel.updateBedtimeIdleThresholdMinutes(minutes)
                    },
                    onUpdateBedtimeRespectDnd = { respect ->
                        viewModel.updateBedtimeRespectDnd(respect)
                    },
                    onUpdateWidgetStyle = { style ->
                        viewModel.updateWidgetStyle(style)
                    },
                    onUpdateWidgetOpacity = { percent ->
                        viewModel.updateWidgetOpacityPercent(percent)
                    },
                    onUpdateWidgetShowGardenDays = { show ->
                        viewModel.updateWidgetShowGardenDays(show)
                    },
                    onUpdateGardenAnimations = { enabled ->
                        viewModel.updateGardenAnimationsEnabled(enabled)
                    },
                    onPermissionsChanged = {
                        viewModel.refreshPermissionsAndSchedule()
                    },
                    onExportBackup = { onResult ->
                        viewModel.exportBackupJson(onResult)
                    },
                    onImportBackup = { jsonText, onResult ->
                        viewModel.importBackupJson(jsonText, onResult)
                    }
                )
            }
        }
    }

    val openedQuote = remember(openedQuoteId) {
        DisciplineQuoteRepository.findById(openedQuoteId)
    }
    if (openedQuote != null) {
        QuoteDetailDialog(
            quote = openedQuote,
            appLanguage = LocaleHelper.getCurrentLanguage(context),
            quoteLanguageMode = uiState.settings.quoteLanguage,
            isFavorite = openedQuote.id in uiState.settings.favoriteQuoteIds,
            onToggleFavorite = { quoteId -> viewModel.toggleFavoriteQuote(quoteId) },
            onDismiss = onConsumeOpenedQuote
        )
    }
}
