package com.szil.submonitor.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.szil.submonitor.domain.model.SUPPORTED_CURRENCIES
import com.szil.submonitor.domain.model.annualSalaryToHourlyWage
import com.szil.submonitor.domain.model.hourlyWageToAnnualSalary
import com.szil.submonitor.domain.model.hourlyWageToMonthlySalary
import com.szil.submonitor.domain.model.monthlySalaryToHourlyWage

enum class WageInputMode { HOURLY, ANNUAL_SALARY, MONTHLY_SALARY }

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

    var mode by remember { mutableStateOf(WageInputMode.HOURLY) }
    var hourlyText by remember { mutableStateOf("") }
    var salaryText by remember { mutableStateOf("") }
    var hoursPerWeekText by remember { mutableStateOf("40") }
    var wageCurrency by remember { mutableStateOf(currentWageCurrency) }
    var currencyExpanded by remember { mutableStateOf(false) }
    var previousMode by remember { mutableStateOf(WageInputMode.HOURLY) }
    var userEditedFields by remember { mutableStateOf(false) }

    LaunchedEffect(currentWage) {
        if (hourlyText.isEmpty() && currentWage > 0) hourlyText = currentWage.toString()
    }
    LaunchedEffect(currentWageCurrency) {
        wageCurrency = currentWageCurrency
    }
    LaunchedEffect(mode) {
        val hours = hoursPerWeekText.toDoubleOrNull()?.takeIf { it > 0 } ?: 40.0

        if (previousMode == WageInputMode.HOURLY && mode != WageInputMode.HOURLY) {
            hourlyText.toDoubleOrNull()?.let { hourly ->
                salaryText = if (mode == WageInputMode.ANNUAL_SALARY)
                    hourlyWageToAnnualSalary(hourly, hours).toString()
                else
                    hourlyWageToMonthlySalary(hourly, hours).toString()
            }
        } else if (previousMode != WageInputMode.HOURLY && mode == WageInputMode.HOURLY) {
            salaryText.toDoubleOrNull()?.let { salary ->
                hourlyText = if (previousMode == WageInputMode.ANNUAL_SALARY)
                    annualSalaryToHourlyWage(salary, hours).toString()
                else
                    monthlySalaryToHourlyWage(salary, hours).toString()
            }
        } else if (previousMode != mode) {
            salaryText.toDoubleOrNull()?.let { salary ->
                val hourly = if (previousMode == WageInputMode.ANNUAL_SALARY)
                    annualSalaryToHourlyWage(salary, hours)
                else
                    monthlySalaryToHourlyWage(salary, hours)
                salaryText = if (mode == WageInputMode.ANNUAL_SALARY)
                    hourlyWageToAnnualSalary(hourly, hours).toString()
                else
                    hourlyWageToMonthlySalary(hourly, hours).toString()
            }
        }
        previousMode = mode
    }

    LaunchedEffect(currentWage, currentMode, currentSalaryInput, currentHoursPerWeek, currentWageCurrency) {
        if (!userEditedFields) {
            mode = try { WageInputMode.valueOf(currentMode) } catch (e: Exception) { WageInputMode.HOURLY }
            wageCurrency = currentWageCurrency
            if (mode == WageInputMode.HOURLY && currentWage > 0) {
                hourlyText = currentWage.toString()
            } else if (mode != WageInputMode.HOURLY && currentSalaryInput > 0) {
                salaryText = currentSalaryInput.toString()
                hoursPerWeekText = currentHoursPerWeek.toString()
            }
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
            RadioButton(selected = mode == WageInputMode.HOURLY,
                        onClick = { mode = WageInputMode.HOURLY
                                    userEditedFields = true
                        })
            Text(text = "Hourly", modifier = Modifier.padding(top = 12.dp))
        }
        Row {
            RadioButton(selected = mode == WageInputMode.MONTHLY_SALARY,
                        onClick = { mode = WageInputMode.MONTHLY_SALARY
                                    userEditedFields = true
                        })
            Text(text = "Monthly salary", modifier = Modifier.padding(top = 12.dp))
        }
        Row {
            RadioButton(selected = mode == WageInputMode.ANNUAL_SALARY,
                        onClick = { mode = WageInputMode.ANNUAL_SALARY
                                    userEditedFields = true
                        })
            Text(text = "Annual salary", modifier = Modifier.padding(top = 12.dp))
        }

        when (mode) {
            WageInputMode.HOURLY -> {
                TextField(
                    value = hourlyText,
                    onValueChange = { hourlyText = it;
                                      userEditedFields = true
                                    },
                    label = { Text("Hourly wage") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
            WageInputMode.ANNUAL_SALARY, WageInputMode.MONTHLY_SALARY -> {
                TextField(
                    value = salaryText,
                    onValueChange = { salaryText = it;
                                      userEditedFields = true
                                    },
                    label = { Text(if (mode == WageInputMode.ANNUAL_SALARY) "Annual salary" else "Monthly salary") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.padding(top = 16.dp)
                )
                TextField(
                    value = hoursPerWeekText,
                    onValueChange = { hoursPerWeekText = it;
                                      userEditedFields = true
                                    },
                    label = { Text("Hours worked per week") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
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
                            userEditedFields = true
                        }
                    )
                }
            }
        }

        Button(
            onClick = {
                val computedWage: Double? = when (mode) {
                    WageInputMode.HOURLY -> hourlyText.toDoubleOrNull()
                    WageInputMode.ANNUAL_SALARY -> {
                        val s = salaryText.toDoubleOrNull(); val h = hoursPerWeekText.toDoubleOrNull()
                        if (s != null && s > 0 && h != null && h > 0) annualSalaryToHourlyWage(s, h) else null
                    }
                    WageInputMode.MONTHLY_SALARY -> {
                        val s = salaryText.toDoubleOrNull(); val h = hoursPerWeekText.toDoubleOrNull()
                        if (s != null && s > 0 && h != null && h > 0) monthlySalaryToHourlyWage(s, h) else null
                    }
                }
                if (computedWage != null && computedWage > 0) {
                    viewModel.setHourlyWage(computedWage)
                    viewModel.setWageCurrency(wageCurrency)
                    val salaryValue = salaryText.toDoubleOrNull() ?: 0.0
                    val hoursValue = hoursPerWeekText.toDoubleOrNull() ?: 40.0
                    viewModel.setWageInputDetails(mode.name, salaryValue, hoursValue)
                    onNavigateBack()
                }
            },
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Save")
        }
    }
}