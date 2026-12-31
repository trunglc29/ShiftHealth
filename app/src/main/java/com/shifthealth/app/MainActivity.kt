package com.shifthealth.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.shifthealth.app.service.ShiftMonitorService
import com.shifthealth.app.ui.ShiftHealthNavHost
import com.shifthealth.app.ui.ShiftHealthViewModel
import com.shifthealth.app.ui.theme.ShiftHealthTheme
import com.shifthealth.app.ui.theme.resolveIsDarkTheme
import com.shifthealth.app.widget.QuoteWidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: ShiftHealthViewModel by viewModels {
        ShiftHealthViewModel.provideFactory(application as ShiftHealthApplication)
    }

    private val openedWidgetQuoteIdFlow = MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        captureQuoteIntent(intent)

        ShiftMonitorService.startOrRefresh(this)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val openedQuoteId by openedWidgetQuoteIdFlow.collectAsStateWithLifecycle()
            val settings = uiState.settings
            val isDark = resolveIsDarkTheme(
                themeMode = settings.activeThemeMode,
                autoDarkOnK3OrSleep = settings.autoDarkOnK3OrSleep,
                todayShift = uiState.todayShift
            )

            LaunchedEffect(isDark, settings.themeStyle) {
                if (isDark) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        ),
                        navigationBarStyle = SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    )
                }
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }

            ShiftHealthTheme(
                themeStyle = settings.themeStyle,
                natureThemeMode = settings.natureThemeMode,
                warriorThemeMode = settings.warriorThemeMode,
                cultivationThemeMode = settings.cultivationThemeMode,
                autoDarkOnK3OrSleep = settings.autoDarkOnK3OrSleep,
                todayShift = uiState.todayShift
            ) {
                ShiftHealthNavHost(
                    viewModel = viewModel,
                    isDarkTheme = isDark,
                    openedQuoteId = openedQuoteId,
                    onConsumeOpenedQuote = { openedWidgetQuoteIdFlow.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        captureQuoteIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        ShiftMonitorService.startOrRefresh(this)
        lifecycleScope.launch(Dispatchers.IO) {
            ShiftMonitorService.recoverOrphanSleepIfUnlocked(applicationContext)
        }
        viewModel.refreshPermissionsAndSchedule()
    }

    private fun captureQuoteIntent(intent: Intent?) {
        val quoteId = intent?.getStringExtra(QuoteWidgetUpdater.EXTRA_OPEN_QUOTE_ID)
        if (!quoteId.isNullOrBlank()) {
            openedWidgetQuoteIdFlow.value = quoteId
            intent.removeExtra(QuoteWidgetUpdater.EXTRA_OPEN_QUOTE_ID)
        }
    }
}
