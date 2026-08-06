package com.szil.submonitor.ui.addsubscription

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.szil.submonitor.domain.model.BillingCycle
import com.szil.submonitor.domain.model.SUPPORTED_CURRENCIES
import com.szil.submonitor.domain.model.Subscription

@Composable
fun AddSubscriptionScreen(
    viewModel: AddSubscriptionViewModel,
    existingSubscription: Subscription? = null,
    onDone: () -> Unit
) {
    var name by remember { mutableStateOf(existingSubscription?.name ?: "") }
    var costText by remember { mutableStateOf(existingSubscription?.cost?.toString() ?: "") }
    var currency by remember { mutableStateOf(existingSubscription?.currency ?: SUPPORTED_CURRENCIES.first()) }
    var billingCycle by remember { mutableStateOf(existingSubscription?.billingCycle ?: BillingCycle.MONTHLY) }
    var currencyExpanded by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = if (existingSubscription == null) "Add Subscription" else "Edit Subscription",
            style = MaterialTheme.typography.headlineSmall
        )

        TextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            modifier = Modifier.padding(top = 16.dp)
        )

        TextField(
            value = costText,
            onValueChange = { costText = it },
            label = { Text("Cost") },
            modifier = Modifier.padding(top = 8.dp) ,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        )

        Box(modifier = Modifier.padding(top = 8.dp)) {
            TextField(
                value = currency,
                onValueChange = {},
                readOnly = true,
                label = { Text("Currency") },
                modifier = Modifier
                    .fillMaxWidth()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { currencyExpanded = true }
            )
            DropdownMenu(
                expanded = currencyExpanded,
                onDismissRequest = { currencyExpanded = false }
            ) {
                SUPPORTED_CURRENCIES.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            currency = option
                            currencyExpanded = false
                        }
                    )
                }
            }
        }

        Text(text = "Billing cycle:", modifier = Modifier.padding(top = 16.dp))

        BillingCycle.entries.forEach { cycle ->
            Row {
                RadioButton(
                    selected = billingCycle == cycle,
                    onClick = { billingCycle = cycle }
                )
                Text(text = cycle.name, modifier = Modifier.padding(top = 12.dp))
            }
        }

        Button(
            onClick = {
                val cost = costText.toDoubleOrNull()
                if (name.isNotBlank() && cost != null && cost > 0) {
                    if (existingSubscription == null) {
                        viewModel.addSubscription(name, cost, currency, billingCycle)
                    } else {
                        viewModel.updateSubscription(existingSubscription, name, cost, currency, billingCycle)
                    }
                    onDone()
                }
            },
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Save")
        }

        if (existingSubscription != null) {
            Button(
                onClick = {
                    pendingDelete = true
                },
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text("Delete")
            }
            if (pendingDelete) {
                AlertDialog(
                    onDismissRequest = { pendingDelete = false },
                    title = { Text("Delete subscription?") },
                    text = { Text("This will permanently delete \"${existingSubscription?.name}\".") },
                    confirmButton = {
                        TextButton(onClick = {
                            existingSubscription?.let { viewModel.deleteSubscription(it) }
                            pendingDelete = false
                            onDone()
                        }) { Text("Delete") }
                    },
                    dismissButton = {
                        TextButton(onClick = { pendingDelete = false }) { Text("Cancel") }
                    }
                )
            }
        }
    }
}