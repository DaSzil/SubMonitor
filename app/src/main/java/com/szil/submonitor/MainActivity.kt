package com.szil.submonitor


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.activity.compose.BackHandler
import androidx.lifecycle.viewmodel.compose.viewModel
import com.szil.submonitor.domain.model.Subscription
import com.szil.submonitor.ui.addsubscription.AddSubscriptionScreen
import com.szil.submonitor.ui.addsubscription.AddSubscriptionViewModel
import com.szil.submonitor.ui.addsubscription.AddSubscriptionViewModelFactory
import com.szil.submonitor.ui.dashboard.DashboardScreen
import com.szil.submonitor.ui.dashboard.DashboardViewModel
import com.szil.submonitor.ui.dashboard.DashboardViewModelFactory
import com.szil.submonitor.ui.settings.SettingsScreen
import com.szil.submonitor.ui.settings.SettingsViewModel
import com.szil.submonitor.ui.settings.SettingsViewModelFactory
import com.szil.submonitor.ui.theme.SubMonitorTheme

sealed class Screen {
    object Dashboard : Screen()
    object Settings : Screen()
    data class EditSubscription(val subscription: Subscription?) : Screen()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as SubMonitorApplication
        val dashboardFactory =
            DashboardViewModelFactory(app.subscriptionRepository, app.wageRepository)
        val addFactory = AddSubscriptionViewModelFactory(app.subscriptionRepository)
        val settingsFactory = SettingsViewModelFactory(app.wageRepository)

        setContent {
            SubMonitorTheme {
                var currentScreen by remember { mutableStateOf<Screen>(Screen.Dashboard) }

                BackHandler(enabled = currentScreen != Screen.Dashboard) {
                    currentScreen = Screen.Dashboard
                }

                val dashboardViewModel: DashboardViewModel = viewModel(factory = dashboardFactory)
                val addViewModel: AddSubscriptionViewModel = viewModel(factory = addFactory)
                val settingsViewModel: SettingsViewModel = viewModel(factory = settingsFactory)

                Crossfade(targetState = currentScreen, label = "screen_transition") { screen ->
                    when (screen) {
                        is Screen.Dashboard -> {
                            val uiState by dashboardViewModel.uiState.collectAsState()
                            Column(modifier = Modifier.fillMaxSize()) {
                                Box(modifier = Modifier.weight(1f)) {
                                    DashboardScreen(
                                        uiState = uiState,
                                        onSubscriptionClick = { sub ->
                                            currentScreen = Screen.EditSubscription(sub)
                                        },
                                        onSettingsClick = { currentScreen = Screen.Settings }
                                    )
                                }
                                Button(
                                    onClick = { currentScreen = Screen.EditSubscription(null) },
                                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                                ) {
                                    Text("Add Subscription")
                                }
                            }
                        }

                        is Screen.EditSubscription -> {
                            AddSubscriptionScreen(
                                viewModel = addViewModel,
                                existingSubscription = screen.subscription,
                                onDone = { currentScreen = Screen.Dashboard }
                            )
                        }

                        is Screen.Settings -> {
                            SettingsScreen(
                                viewModel = settingsViewModel,
                                onDone = { currentScreen = Screen.Dashboard }
                            )
                        }
                    }
                }
            }
        }
    }
}