package com.szil.submonitor.ui.settings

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.szil.submonitor.domain.model.SUPPORTED_CURRENCIES
import com.szil.submonitor.domain.model.annualSalaryToHourlyWage
import com.szil.submonitor.domain.model.hourlyWageToAnnualSalary
import com.szil.submonitor.domain.model.hourlyWageToMonthlySalary
import com.szil.submonitor.domain.model.monthlySalaryToHourlyWage

enum class WageInputMode { HOURLY, ANNUAL_SALARY, MONTHLY_SALARY }

private val decimalRegex = Regex("^\\d*\\.?\\d{0,2}$")

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit
) {
    val currentWage by viewModel.hourlyWage.collectAsState()
    val currentWageCurrency by viewModel.wageCurrency.collectAsState()
    val currentMode by viewModel.wageInputMode.collectAsState()
    val currentSalaryInput by viewModel.lastSalaryInput.collectAsState()
    val currentHoursPerWeek by viewModel.lastHoursPerWeek.collectAsState()

    // The single source of truth. Always exact — updated on every keystroke,
    // never re-derived from a rounded display string.
    var hourlyWage by remember { mutableStateOf(0.0) }
    var hoursPerWeek by remember { mutableStateOf(40.0) }

    var mode by remember { mutableStateOf(WageInputMode.HOURLY) }
    var amountText by remember { mutableStateOf("") }
    var hoursPerWeekText by remember { mutableStateOf("40") }
    var wageCurrency by remember { mutableStateOf(currentWageCurrency) }
    var currencyExpanded by remember { mutableStateOf(false) }
    var pendingReset by remember { mutableStateOf(false) }
    var initialized by remember { mutableStateOf(false) }

    // Load saved data exactly once, when it actually arrives from DataStore
    LaunchedEffect(currentWage, currentMode, currentSalaryInput, currentHoursPerWeek, currentWageCurrency) {
        if (!initialized && (currentWage > 0 || currentSalaryInput > 0)) {
            mode = try { WageInputMode.valueOf(currentMode) } catch (e: Exception) { WageInputMode.HOURLY }
            wageCurrency = currentWageCurrency
            hoursPerWeek = currentHoursPerWeek.takeIf { it > 0 } ?: 40.0
            hoursPerWeekText = hoursPerWeek.toString()

            hourlyWage = when (mode) {
                WageInputMode.HOURLY -> currentWage
                WageInputMode.ANNUAL_SALARY -> annualSalaryToHourlyWage(currentSalaryInput, hoursPerWeek)
                WageInputMode.MONTHLY_SALARY -> monthlySalaryToHourlyWage(currentSalaryInput, hoursPerWeek)
            }

            amountText = when (mode) {
                WageInputMode.HOURLY -> String.format("%.2f", hourlyWage)
                WageInputMode.ANNUAL_SALARY -> String.format("%.2f", currentSalaryInput)
                WageInputMode.MONTHLY_SALARY -> String.format("%.2f", currentSalaryInput)
            }
            initialized = true
        }
    }

    // Whenever the mode changes, format a fresh display string from the
    // always-precise hourlyWage. One conversion. Never chained.
    fun switchMode(newMode: WageInputMode) {
        amountText = when (newMode) {
            WageInputMode.HOURLY -> String.format("%.2f", hourlyWage)
            WageInputMode.ANNUAL_SALARY -> String.format("%.2f", hourlyWageToAnnualSalary(hourlyWage, hoursPerWeek))
            WageInputMode.MONTHLY_SALARY -> String.format("%.2f", hourlyWageToMonthlySalary(hourlyWage, hoursPerWeek))
        }
        mode = newMode
    }

    // Whenever the user types, update the canonical hourlyWage immediately
    // from the raw parsed input — never from a rounded display string.
    fun onAmountChanged(input: String) {
        if (!input.matches(decimalRegex)) return
        amountText = input
        val parsed = input.toDoubleOrNull() ?: return
        hourlyWage = when (mode) {
            WageInputMode.HOURLY -> parsed
            WageInputMode.ANNUAL_SALARY -> annualSalaryToHourlyWage(parsed, hoursPerWeek)
            WageInputMode.MONTHLY_SALARY -> monthlySalaryToHourlyWage(parsed, hoursPerWeek)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = "Settings", style = MaterialTheme.typography.headlineSmall)

        Text(text = "How are you paid?", modifier = Modifier.padding(top = 16.dp))

        Row {
            RadioButton(selected = mode == WageInputMode.HOURLY, onClick = { switchMode(WageInputMode.HOURLY) })
            Text(text = "Hourly", modifier = Modifier.padding(top = 12.dp))
        }
        Row {
            RadioButton(selected = mode == WageInputMode.MONTHLY_SALARY, onClick = { switchMode(WageInputMode.MONTHLY_SALARY) })
            Text(text = "Monthly salary", modifier = Modifier.padding(top = 12.dp))
        }
        Row {
            RadioButton(selected = mode == WageInputMode.ANNUAL_SALARY, onClick = { switchMode(WageInputMode.ANNUAL_SALARY) })
            Text(text = "Annual salary", modifier = Modifier.padding(top = 12.dp))
        }

        TextField(
            value = amountText,
            onValueChange = ::onAmountChanged,
            label = {
                Text(
                    when (mode) {
                        WageInputMode.HOURLY -> "Hourly wage"
                        WageInputMode.ANNUAL_SALARY -> "Annual salary"
                        WageInputMode.MONTHLY_SALARY -> "Monthly salary"
                    }
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.padding(top = 16.dp)
        )

        if (mode != WageInputMode.HOURLY) {
            TextField(
                value = hoursPerWeekText,
                onValueChange = { input ->
                    hoursPerWeekText = input
                    input.toDoubleOrNull()?.takeIf { it > 0 }?.let { hoursPerWeek = it }
                },
                label = { Text("Hours worked per week") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Text(text = "Your salary currency", modifier = Modifier.padding(top = 16.dp))
        Box(modifier = Modifier.padding(top = 4.dp)) {
            TextField(
                value = wageCurrency,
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
                            wageCurrency = option
                            currencyExpanded = false
                        }
                    )
                }
            }
        }

        Button(
            onClick = {
                if (hourlyWage > 0) {
                    viewModel.setHourlyWage(hourlyWage)
                    viewModel.setWageCurrency(wageCurrency)
                    val salaryValue = amountText.toDoubleOrNull() ?: 0.0
                    viewModel.setWageInputDetails(mode.name, salaryValue, hoursPerWeek)
                    onNavigateBack()
                }
            },
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Save")
        }

        TextButton(
            onClick = { pendingReset = true },
            modifier = Modifier.padding(top = 24.dp)
        ) {
            Text("Reset all data", color = MaterialTheme.colorScheme.error)
        }
    }

    if (pendingReset) {
        AlertDialog(
            onDismissRequest = { pendingReset = false },
            title = { Text("Reset all data?") },
            text = { Text("This will permanently delete all subscriptions and wage settings. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetAllData()
                    pendingReset = false
                    onNavigateBack()
                }) { Text("Reset", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { pendingReset = false }) { Text("Cancel") }
            }
        )
    }
}