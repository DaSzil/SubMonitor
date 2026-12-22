package com.szil.submonitor

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.szil.submonitor.domain.model.Subscription
import com.szil.submonitor.ui.MainScreen
import com.szil.submonitor.ui.addsubscription.AddSubscriptionScreen
import com.szil.submonitor.ui.addsubscription.AddSubscriptionViewModel
import com.szil.submonitor.ui.addsubscription.AddSubscriptionViewModelFactory
import com.szil.submonitor.ui.dashboard.DashboardViewModel
import com.szil.submonitor.ui.dashboard.DashboardViewModelFactory
import com.szil.submonitor.ui.settings.SettingsViewModel
import com.szil.submonitor.ui.settings.SettingsViewModelFactory
import com.szil.submonitor.ui.theme.SubMonitorTheme

sealed class Screen {
    data object Main : Screen()
    data class EditSubscription(val subscription: Subscription?) : Screen()
}

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        val app = application as SubMonitorApplication
        val dashboardFactory = DashboardViewModelFactory(
            app.subscriptionRepository,
            app.wageRepository,
            app.exchangeRateRepository
        )
        val addFactory = AddSubscriptionViewModelFactory(app.subscriptionRepository)
        val settingsFactory = SettingsViewModelFactory(
            app.wageRepository, app.subscriptionRepository, app.costSnapshotRepository
        )

        setContent {
            SubMonitorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var currentScreen by remember { mutableStateOf<Screen>(Screen.Main) }
                    var showExitConfirmation by remember { mutableStateOf(false) }

                    BackHandler(enabled = currentScreen != Screen.Main) {
                        currentScreen = Screen.Main
                    }

                    BackHandler(enabled = currentScreen == Screen.Main) {
                        showExitConfirmation = true
                    }

                    val dashboardViewModel: DashboardViewModel = viewModel(factory = dashboardFactory)
                    val addViewModel: AddSubscriptionViewModel = viewModel(factory = addFactory)
                    val settingsViewModel: SettingsViewModel = viewModel(factory = settingsFactory)

                    NavigationHost(
                        currentScreen = currentScreen,
                        onNavigate = { currentScreen = it },
                        dashboardViewModel = dashboardViewModel,
                        addViewModel = addViewModel,
                        settingsViewModel = settingsViewModel
                    )

                    if (showExitConfirmation) {
                        AlertDialog(
                            onDismissRequest = { showExitConfirmation = false },
                            title = { Text("Exit app?") },
                            text = { Text("Are you sure you want to exit?") },
                            confirmButton = {
                                TextButton(onClick = { finish() }) { Text("Exit") }
                            },
                            dismissButton = {
                                TextButton(onClick = { showExitConfirmation = false }) { Text("Cancel") }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavigationHost(
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit,
    dashboardViewModel: DashboardViewModel,
    addViewModel: AddSubscriptionViewModel,
    settingsViewModel: SettingsViewModel
) {
    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = {
            val direction = when {
                initialState is Screen.Main -> 1
                targetState is Screen.Main -> -1
                else -> 1
            }
            (slideInHorizontally(
                animationSpec = tween(300),
                initialOffsetX = { fullWidth -> direction * fullWidth }
            ) + fadeIn(animationSpec = tween(300))) togetherWith
                    (slideOutHorizontally(
                        animationSpec = tween(300),
                        targetOffsetX = { fullWidth -> -direction * fullWidth }
                    ) + fadeOut(animationSpec = tween(300)))
        },
        label = "screen_transition"
    ) { screen ->
        when (screen) {
            is Screen.Main -> {
                MainScreen(
                    dashboardViewModel = dashboardViewModel,
                    addViewModel = addViewModel,
                    settingsViewModel = settingsViewModel,
                    onEditSubscription = { sub -> onNavigate(Screen.EditSubscription(sub)) }
                )
            }

            is Screen.EditSubscription -> {
                AddSubscriptionScreen(
                    viewModel = addViewModel,
                    existingSubscription = screen.subscription,
                    onNavigateBack = { onNavigate(Screen.Main) }
                )
            }
        }
    }
}