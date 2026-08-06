package com.szil.submonitor.ui.dashboard

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.szil.submonitor.domain.model.Subscription
import com.szil.submonitor.domain.model.monthlyCost

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onSubscriptionClick: (Subscription) -> Unit,
    onSettingsClick: () -> Unit,
    onDeleteSelected: (List<Subscription>) -> Unit,
    onDeleteAll: () -> Unit
) {
    var selectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<Long>()) }
    var pendingDeleteAll by remember { mutableStateOf(false) }
    var pendingDeleteSelected by remember { mutableStateOf(false) }
    var lastDeletedMessage by remember { mutableStateOf<String?>(null) }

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
            text = "Total monthly cost: ${String.format("%.2f", uiState.totalMonthlyCost)} ${uiState.wageCurrency}",
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyMedium
        )

        if (uiState.conversionUnavailable) {
            Text(
                text = "[!] Some subscriptions couldn't be converted, total may be incomplete",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        lastDeletedMessage?.let { message ->
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Your subscriptions:",
                style = MaterialTheme.typography.bodyLarge
            )

            if (selectionMode) {
                Row {
                    Text(
                        text = "Delete (${selectedIds.size})",
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clickable {
                                pendingDeleteSelected = true
                            }
                    )
                    Text(
                        text = "Cancel",
                        modifier = Modifier.clickable {
                            selectedIds = emptySet()
                            selectionMode = false
                        }
                    )
                }
            } else if (uiState.subscriptions.isNotEmpty()) {
                Text(
                    text = "Delete all",
                    modifier = Modifier.clickable {
                        pendingDeleteAll = true
                    }
                )
            }
        }

        if (uiState.subscriptions.isEmpty()) {
            Text(
                text = "No subscriptions added yet.",
                modifier = Modifier.padding(top = 8.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.subscriptions) { subscription ->
                    SubscriptionRow(
                        subscription = subscription,
                        isSelected = subscription.id in selectedIds,
                        selectionMode = selectionMode,
                        onClick = {
                            if (selectionMode) {
                                selectedIds = if (subscription.id in selectedIds) {
                                    selectedIds - subscription.id
                                } else {
                                    selectedIds + subscription.id
                                }
                            } else {
                                onSubscriptionClick(subscription)
                            }
                        },
                        onLongClick = {
                            selectionMode = true
                            selectedIds = selectedIds + subscription.id
                        }
                    )
                }
            }
        }
    }

    if (pendingDeleteSelected) {
        AlertDialog(
            onDismissRequest = { pendingDeleteSelected = false },
            title = {
                Text("Delete subscriptions?")
                    },
            text = {
                Text("This will permanently delete ${selectedIds.size} subscription(s).")
                   },
            confirmButton = {
                TextButton(onClick = {
                    val toDelete = uiState.subscriptions.filter { it.id in selectedIds }
                    onDeleteSelected(toDelete)
                    lastDeletedMessage = "Deleted ${toDelete.size} subscription(s): ${toDelete.joinToString { it.name }}"
                    selectedIds = emptySet()
                    selectionMode = false
                    pendingDeleteSelected = false
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteSelected = false }) { Text("Cancel") }
            }
        )
    }

    if (pendingDeleteAll) {
        AlertDialog(
            onDismissRequest = { pendingDeleteAll = false },
            title = { Text("Delete all subscriptions?") },
            text = { Text("This will permanently delete all (${uiState.subscriptions.size}) subscriptions. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteAll()
                    lastDeletedMessage = "Deleted all subscriptions"
                    pendingDeleteAll = false
                }) { Text("Delete all") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteAll = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
@Composable
private fun SubscriptionRow(
    subscription: Subscription,
    isSelected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(text = subscription.name, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = "${String.format("%.2f", subscription.monthlyCost())} ${subscription.currency}/month",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        if (selectionMode) {
            Checkbox(checked = isSelected, onCheckedChange = { onClick() })
        }
    }
    HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
}