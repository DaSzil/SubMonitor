package com.szil.submonitor.ui.addsubscription

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.szil.submonitor.domain.model.BillingCycle
import com.szil.submonitor.domain.model.DEFAULT_CATEGORIES
import com.szil.submonitor.domain.model.SUPPORTED_CURRENCIES
import com.szil.submonitor.domain.model.Subscription
import com.szil.submonitor.domain.model.formatRenewalDate
import androidx.compose.material3.SelectableDates
import com.szil.submonitor.domain.model.localToPickerDate
import com.szil.submonitor.domain.model.pickerToLocalDate



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSubscriptionScreen(
    viewModel: AddSubscriptionViewModel,
    existingSubscription: Subscription? = null,
    onNavigateBack: () -> Unit
) {
    val isEditing = existingSubscription != null
    val focusManager = LocalFocusManager.current

    var name by remember { mutableStateOf(existingSubscription?.name ?: "") }
    var costText by remember { mutableStateOf(existingSubscription?.cost?.toString() ?: "") }
    var currency by remember { mutableStateOf(existingSubscription?.currency ?: SUPPORTED_CURRENCIES.first()) }
    var billingCycle by remember { mutableStateOf(existingSubscription?.billingCycle ?: BillingCycle.MONTHLY) }
    var category by remember { mutableStateOf(existingSubscription?.category ?: DEFAULT_CATEGORIES.first()) }
    var isCustomCategory by remember {
        mutableStateOf(existingSubscription?.category?.let { it !in DEFAULT_CATEGORIES } ?: false)
    }

    var currencyExpanded by remember { mutableStateOf(false) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf(false) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var costError by remember { mutableStateOf<String?>(null) }

    var renewalDate by remember {
        mutableStateOf(existingSubscription?.nextRenewalDate ?: System.currentTimeMillis())
    }
    var showDatePicker by remember { mutableStateOf(false) }

    fun validate(): Boolean {
        var valid = true
        if (name.isBlank()) {
            nameError = "Name is required"
            valid = false
        } else {
            nameError = null
        }
        val cost = costText.toDoubleOrNull()
        if (cost == null || cost <= 0) {
            costError = "Enter a valid amount"
            valid = false
        } else {
            costError = null
        }
        return valid
    }

    fun save() {
        if (!validate()) return
        val cost = costText.toDoubleOrNull() ?: return
        if (isEditing) {
            existingSubscription?.let {
                viewModel.updateSubscription(it, name, cost, currency, billingCycle, category, renewalDate)
            }
        } else {
            viewModel.addSubscription(name, cost, currency, billingCycle, category, renewalDate)
        }
        onNavigateBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (isEditing) "Edit Subscription" else "New Subscription")
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    scrolledContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = null
                },
                label = { Text("Subscription name") },
                placeholder = { Text("e.g. Netflix") },
                isError = nameError != null,
                supportingText = nameError?.let { { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                )
            )

            OutlinedTextField(
                value = costText,
                onValueChange = {
                    costText = it.replace(',', '.')
                    costError = null
                },
                label = { Text("Cost") },
                placeholder = { Text("9.99") },
                isError = costError != null,
                supportingText = costError?.let { { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocus() }
                )
            )

            // Currency picker — plain Box + tap overlay + DropdownMenu (stable, avoids
            // ExposedDropdownMenu API instability seen elsewhere in this project)
            Box {
                OutlinedTextField(
                    value = currency,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Currency") },
                    modifier = Modifier.fillMaxWidth()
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

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Category",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (isCustomCategory) {
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Custom category") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(
                    onClick = {
                        isCustomCategory = false
                        category = DEFAULT_CATEGORIES.first()
                    },
                    modifier = Modifier.align(Alignment.Start)
                ) {
                    Text("Choose from list instead")
                }
            } else {
                Box {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { categoryExpanded = true }
                    )
                    DropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        DEFAULT_CATEGORIES.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    category = option
                                    categoryExpanded = false
                                }
                            )
                        }
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("+ Custom category") },
                            onClick = {
                                isCustomCategory = true
                                category = ""
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Billing cycle",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            BillingCycle.entries.forEach { cycle ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = billingCycle == cycle,
                        onClick = { billingCycle = cycle }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = cycle.name.lowercase().replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }


            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Next renewal date",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Box {
                OutlinedTextField(
                    value = formatRenewalDate(renewalDate),
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { showDatePicker = true }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                   save()
                },
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Text("Save")
            }

            if (isEditing) {
                Button(
                    onClick = { pendingDelete = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Delete Subscription")
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = localToPickerDate(renewalDate),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val today = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
                        set(java.util.Calendar.HOUR_OF_DAY, 0)
                        set(java.util.Calendar.MINUTE, 0)
                        set(java.util.Calendar.SECOND, 0)
                        set(java.util.Calendar.MILLISECOND, 0)
                    }.timeInMillis
                    return utcTimeMillis >= localToPickerDate(System.currentTimeMillis())
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { renewalDate = pickerToLocalDate(it) }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (pendingDelete) {
        AlertDialog(
            onDismissRequest = { pendingDelete = false },
            title = { Text("Delete subscription?") },
            text = { Text("This will permanently delete \"${existingSubscription?.name}\".") },
            confirmButton = {
                TextButton(
                    onClick = {
                        existingSubscription?.let { viewModel.deleteSubscription(it) }
                        pendingDelete = false
                        onNavigateBack()
                    }
                ) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = false }) { Text("Cancel") }
            }
        )
    }
}