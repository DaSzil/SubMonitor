    package com.szil.submonitor.ui

    import androidx.compose.foundation.layout.padding
    import androidx.compose.foundation.pager.HorizontalPager
    import androidx.compose.foundation.pager.rememberPagerState
    import androidx.compose.material3.Icon
    import androidx.compose.material3.NavigationBar
    import androidx.compose.material3.NavigationBarItem
    import androidx.compose.material3.Scaffold
    import androidx.compose.material3.Text
    import androidx.compose.runtime.Composable
    import androidx.compose.runtime.LaunchedEffect
    import androidx.compose.runtime.getValue
    import androidx.compose.runtime.rememberCoroutineScope
    import androidx.compose.ui.Modifier
    import androidx.compose.foundation.layout.fillMaxSize
    import androidx.compose.foundation.shape.CircleShape
    import androidx.compose.material3.FloatingActionButton
    import androidx.compose.material3.MaterialTheme
    import androidx.compose.runtime.collectAsState
    import kotlinx.coroutines.launch
    import com.szil.submonitor.domain.model.Subscription
    import com.szil.submonitor.ui.about.AboutScreen
    import com.szil.submonitor.ui.addsubscription.AddSubscriptionScreen
    import com.szil.submonitor.ui.addsubscription.AddSubscriptionViewModel
    import com.szil.submonitor.ui.dashboard.DashboardScreen
    import com.szil.submonitor.ui.dashboard.DashboardViewModel
    import com.szil.submonitor.ui.habits.SpendingHabitsScreen
    import com.szil.submonitor.ui.navigation.NavigationItem
    import com.szil.submonitor.ui.settings.SettingsScreen
    import com.szil.submonitor.ui.settings.SettingsViewModel
    import androidx.compose.foundation.layout.Box
    import androidx.compose.foundation.layout.WindowInsets
    import androidx.compose.foundation.layout.offset
    import androidx.compose.foundation.layout.size
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.unit.dp
    import androidx.activity.enableEdgeToEdge
    import androidx.compose.runtime.remember
    import androidx.compose.ui.platform.LocalContext
    import androidx.lifecycle.viewmodel.compose.viewModel
    import com.szil.submonitor.AppDatabase
    import com.szil.submonitor.data.repository.CostSnapshotRepository
    import com.szil.submonitor.data.repository.ExchangeRateRepository
    import com.szil.submonitor.data.repository.SubscriptionRepository
    import com.szil.submonitor.data.repository.WageRepository
    import com.szil.submonitor.ui.habits.HabitsViewModel
    import com.szil.submonitor.ui.habits.HabitsViewModelFactory
    import com.szil.submonitor.SubMonitorApplication


    @Composable
    fun MainScreen(
        dashboardViewModel: DashboardViewModel,
        addViewModel: AddSubscriptionViewModel,
        settingsViewModel: SettingsViewModel,
        onEditSubscription: (Subscription) -> Unit
    ) {
        val tabs = NavigationItem.entries
        val pagerState = rememberPagerState(initialPage = 0) { tabs.size }
        val scope = rememberCoroutineScope()
        val currentTab = tabs[pagerState.currentPage]

        Scaffold(
            bottomBar = {
                Box {
                    NavigationBar {
                        tabs.forEach { tab ->
                            if (tab == NavigationItem.ADD) {
                                NavigationBarItem(
                                    selected = false,
                                    onClick = {},
                                    icon = {},
                                    enabled = false
                                )
                            } else {
                                NavigationBarItem(
                                    selected = currentTab == tab,
                                    onClick = { scope.launch { pagerState.scrollToPage(tab.ordinal) } },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label) }
                                )
                            }
                        }
                    }

                    FloatingActionButton(
                        onClick = { scope.launch { pagerState.scrollToPage(NavigationItem.ADD.ordinal) } },
                        shape = CircleShape,
                        containerColor = if (currentTab == NavigationItem.ADD)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-20).dp)
                            .size(90.dp)
                    ) {
                        Icon(
                            imageVector = NavigationItem.ADD.icon,
                            contentDescription = NavigationItem.ADD.label,
                            modifier = Modifier.size(42.dp)
                        )
                    }
                }
            }
        ) { padding ->
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 0,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) { page ->
                when (tabs[page]) {
                    NavigationItem.DASHBOARD -> {
                        val uiState by dashboardViewModel.uiState.collectAsState()
                        DashboardScreen(
                            uiState = uiState,
                            onSubscriptionClick = onEditSubscription,
                            onSettingsClick = { scope.launch { pagerState.scrollToPage(NavigationItem.SETTINGS.ordinal) } },
                            onDeleteSelected = { subs -> dashboardViewModel.deleteSelected(subs) },
                            onDeleteAll = { dashboardViewModel.deleteAll() },
                            onAddClick = { scope.launch { pagerState.scrollToPage(NavigationItem.ADD.ordinal) } }
                        )
                    }
                    NavigationItem.HABITS -> {
                        val app = LocalContext.current.applicationContext as SubMonitorApplication
                        val habitsFactory = remember {
                            HabitsViewModelFactory(
                                app.costSnapshotRepository, app.subscriptionRepository,
                                app.wageRepository, app.exchangeRateRepository
                            )
                        }
                        val habitsViewModel: HabitsViewModel = viewModel(factory = habitsFactory)
                        SpendingHabitsScreen(viewModel = habitsViewModel)
                    }

                    NavigationItem.ADD -> AddSubscriptionScreen(
                        viewModel = addViewModel,
                        existingSubscription = null,
                        onNavigateBack = { scope.launch { pagerState.scrollToPage(NavigationItem.DASHBOARD.ordinal) } }
                    )
                    NavigationItem.SETTINGS -> SettingsScreen(
                        viewModel = settingsViewModel,
                        onNavigateBack = { scope.launch { pagerState.scrollToPage(NavigationItem.DASHBOARD.ordinal) } }
                    )
                    NavigationItem.ABOUT -> AboutScreen()
                }
            }
        }
    }