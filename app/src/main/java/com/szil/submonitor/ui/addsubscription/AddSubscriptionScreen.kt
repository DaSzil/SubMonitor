package com.szil.submonitor.ui.addsubscription

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.szil.submonitor.domain.model.BillingCycle
import com.szil.submonitor.domain.model.Subscription

@Composable
fun AddSubscriptionScreen(
    viewModel: AddSubscriptionViewModel,
    existingSubscription: Subscription? = null,
    onDone: () -> Unit
) {
    var name by remember { mutableStateOf(existingSubscription?.name ?: "") }
    var costText by remember { mutableStateOf(existingSubscription?.cost?.toString() ?: "") }
    var billingCycle by remember { mutableStateOf(existingSubscription?.billingCycle ?: BillingCycle.MONTHLY) }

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
            modifier = Modifier.padding(top = 8.dp)
        )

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
                        viewModel.addSubscription(name, cost, billingCycle)
                    } else {
                        viewModel.updateSubscription(existingSubscription, name, cost, billingCycle)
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
                    viewModel.deleteSubscription(existingSubscription)
                    onDone()
                },
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text("Delete")
            }
        }
    }
}