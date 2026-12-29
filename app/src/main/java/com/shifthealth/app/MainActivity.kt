package com.shifthealth.app

import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.shifthealth.app.service.ShiftMonitorService
import com.shifthealth.app.ui.ShiftHealthNavHost
import com.shifthealth.app.ui.ShiftHealthViewModel
import com.shifthealth.app.ui.theme.ShiftHealthTheme

class MainActivity : AppCompatActivity() {

    private val viewModel: ShiftHealthViewModel by viewModels {
        ShiftHealthViewModel.provideFactory(application as ShiftHealthApplication)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        ShiftMonitorService.startOrRefresh(this)

        setContent {
            ShiftHealthTheme {
                ShiftHealthNavHost(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshPermissionsAndSchedule()
    }
}
