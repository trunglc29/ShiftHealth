package com.shifthealth.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.shifthealth.app.data.preferences.ScreenStateStore
import com.shifthealth.app.domain.SleepWindowScheduler
import com.shifthealth.app.ui.ShiftHealthNavHost
import com.shifthealth.app.ui.ShiftHealthViewModel
import com.shifthealth.app.ui.theme.ShiftHealthTheme
import com.shifthealth.app.ui.theme.resolveIsDarkTheme
import com.shifthealth.app.util.NetworkUtils
import com.shifthealth.app.widget.QuoteWidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: ShiftHealthViewModel by viewModels {
        ShiftHealthViewModel.provideFactory(application as ShiftHealthApplication)
    }

    private val openedWidgetQuoteIdFlow = MutableStateFlow<String?>(null)
    private var inProcessReceiverRegistered = false

    // Lightweight in-process screen listener (NO Foreground Service, NO WakeLock).
    // Captures exact SCREEN_OFF / SCREEN_ON while app process lives; AlarmManager handles sleep window when backgrounded.
    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    ScreenStateStore.recordScreenOff(
                        context = context,
                        timestampMillis = System.currentTimeMillis(),
                        isCompletelyOffline = NetworkUtils.isCompletelyOffline(context)
                    )
                }
                Intent.ACTION_SCREEN_ON -> {
                    ScreenStateStore.recordScreenOn(
                        context = context,
                        timestampMillis = System.currentTimeMillis(),
                        isCompletelyOffline = NetworkUtils.isCompletelyOffline(context)
                    )
                }
                Intent.ACTION_USER_PRESENT -> {
                    lifecycleScope.launch(Dispatchers.IO) {
                        SleepWindowScheduler.evaluatePendingSleepIfUnlocked(
                            context = applicationContext,
                            fromRecovery = false
                        )
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Hold native SplashScreen cleanly until BOTH DataStore (theme/shifts) and Room (streak/sleep)
        // emit their first real snapshot — eliminating any flash of default Nature/K1/00:00:02 state.
        splashScreen.setKeepOnScreenCondition { !viewModel.isInitialDataLoaded.value }

        enableEdgeToEdge()
        captureQuoteIntent(intent)
        registerInProcessScreenReceiver()

        setContent {
            val isInitialDataLoaded by viewModel.isInitialDataLoaded.collectAsStateWithLifecycle()
            if (!isInitialDataLoaded) return@setContent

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
                rtocThemeMode = settings.rtocThemeMode,
                cultivationThemeMode = settings.cultivationThemeMode,
                fireThemeMode = settings.fireThemeMode,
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

    override fun onDestroy() {
        if (inProcessReceiverRegistered) {
            runCatching { unregisterReceiver(screenReceiver) }
            inProcessReceiverRegistered = false
        }
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        captureQuoteIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        // Run post-frame sleep evaluation, scheduling & Gist pull strictly off Main thread
        // AFTER initial hydration completes so cold start never stalls.
        lifecycleScope.launch(Dispatchers.IO) {
            viewModel.isInitialDataLoaded.first { it }
            val container = (application as ShiftHealthApplication).container
            SleepWindowScheduler.evaluatePendingSleepIfUnlocked(
                context = applicationContext,
                fromRecovery = true
            )
            ScreenStateStore.clearStaleScreenOff(applicationContext)
            container.sleepWindowScheduler.scheduleNextSleepCheck()
            viewModel.refreshPermissionsAndSchedule()
            viewModel.syncOnAppResumeIfNeeded()
        }
    }

    private fun registerInProcessScreenReceiver() {
        if (inProcessReceiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        runCatching {
            ContextCompat.registerReceiver(
                this,
                screenReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            inProcessReceiverRegistered = true
        }
    }

    private fun captureQuoteIntent(intent: Intent?) {
        val quoteId = intent?.getStringExtra(QuoteWidgetUpdater.EXTRA_OPEN_QUOTE_ID)
        if (!quoteId.isNullOrBlank()) {
            openedWidgetQuoteIdFlow.value = quoteId
            intent.removeExtra(QuoteWidgetUpdater.EXTRA_OPEN_QUOTE_ID)
        }
    }
}
