package com.szil.submonitor.ui.dashboard

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.szil.submonitor.domain.model.Subscription
import com.szil.submonitor.domain.model.monthlyCost

@Composable
private fun SubscriptionRow(subscription: Subscription, onClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Text(text = subscription.name, style = MaterialTheme.typography.bodyLarge)
        Text(text = "$${String.format("%.2f", subscription.monthlyCost())}/month", style = MaterialTheme.typography.bodyMedium)
        Divider(modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onSubscriptionClick: (Subscription) -> Unit,
    onSettingsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Hours worked per month:",
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = "Settings",
                modifier = Modifier.clickable { onSettingsClick() }
            )
        }

        Text(
            text = String.format("%.1f hours", uiState.hoursWorkedPerMonth),
            style = MaterialTheme.typography.headlineLarge
        )

        Text(
            text = "Total monthly cost: $${String.format("%.2f", uiState.totalMonthlyCost)}",
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyMedium
        )

        Divider(modifier = Modifier.padding(vertical = 16.dp))

        Text(
            text = "Your subscriptions:",
            style = MaterialTheme.typography.bodyLarge
        )

        AnimatedContent(targetState = uiState.subscriptions.isEmpty(), label = "empty_state_transition") { isEmpty ->
            if (isEmpty) {
                Text(
                    text = "No subscriptions added yet.",
                    modifier = Modifier.padding(top = 8.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .animateContentSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.subscriptions) { subscription ->
                        SubscriptionRow(
                            subscription,
                            onClick = { onSubscriptionClick(subscription) }
                        )
                    }
                }
            }
        }
    }
}