package com.shifthealth.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.shifthealth.app.ui.screens.OverviewScreen
import com.shifthealth.app.ui.screens.SettingsScreen
import com.shifthealth.app.ui.screens.StatisticsScreen
import com.shifthealth.app.ui.theme.MidnightBg
import com.shifthealth.app.ui.theme.SkyPrimary
import com.shifthealth.app.ui.theme.SurfaceDark
import com.shifthealth.app.ui.theme.SurfaceElevated
import com.shifthealth.app.ui.theme.TextSecondary

private enum class ShiftHealthTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    OVERVIEW("overview", "Tổng quan", Icons.Rounded.Home),
    STATISTICS("statistics", "Thống kê", Icons.Rounded.BarChart),
    SETTINGS("settings", "Cài đặt", Icons.Rounded.Settings)
}

@Composable
fun ShiftHealthNavHost(
    viewModel: ShiftHealthViewModel
) {
    val navController = rememberNavController()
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
        containerColor = MidnightBg,
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceDark
            ) {
                ShiftHealthTab.entries.forEach { tab ->
                    val selected = currentRoute == tab.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = { navigateToTab(tab) },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SkyPrimary,
                            selectedTextColor = SkyPrimary,
                            indicatorColor = SurfaceElevated,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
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
                    onSelectShift = { date, shift ->
                        viewModel.selectShiftForDate(date, shift)
                    },
                    onOpenSettingsPermissions = {
                        navigateToTab(ShiftHealthTab.SETTINGS)
                    },
                    onOpenStatistics = {
                        navigateToTab(ShiftHealthTab.STATISTICS)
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
                    }
                )
            }

            composable(ShiftHealthTab.SETTINGS.route) {
                SettingsScreen(
                    uiState = uiState,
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
                    onPermissionsChanged = {
                        viewModel.refreshPermissionsAndSchedule()
                    }
                )
            }
        }
    }
}
