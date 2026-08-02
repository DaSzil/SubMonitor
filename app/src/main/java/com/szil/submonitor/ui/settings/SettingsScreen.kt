package com.szil.submonitor.ui.settings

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.szil.submonitor.domain.model.annualSalaryToHourlyWage
import com.szil.submonitor.domain.model.monthlySalaryToHourlyWage
import kotlin.math.roundToInt

enum class WageInputMode { HOURLY, ANNUAL_SALARY, MONTHLY_SALARY }

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onDone: () -> Unit
) {
    val currentWage by viewModel.hourlyWage.collectAsState()

    var mode by remember { mutableStateOf(WageInputMode.HOURLY) }
    var hourlyText by remember { mutableStateOf("") }
    var salaryText by remember { mutableStateOf("") }
    var hoursPerWeekText by remember { mutableStateOf("40") } // sensible default

    LaunchedEffect(currentWage) {
        if (hourlyText.isEmpty() && currentWage > 0) {
            hourlyText = currentWage.toString()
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
            RadioButton(selected = mode == WageInputMode.HOURLY, onClick = { mode = WageInputMode.HOURLY })
            Text(text = "Hourly", modifier = Modifier.padding(top = 12.dp))
        }
        Row {
            RadioButton(selected = mode == WageInputMode.MONTHLY_SALARY, onClick = { mode = WageInputMode.MONTHLY_SALARY })
            Text(text = "Monthly salary", modifier = Modifier.padding(top = 12.dp))
        }
        Row {
            RadioButton(selected = mode == WageInputMode.ANNUAL_SALARY, onClick = { mode = WageInputMode.ANNUAL_SALARY })
            Text(text = "Annual salary", modifier = Modifier.padding(top = 12.dp))
        }

        when (mode) {
            WageInputMode.HOURLY -> {
                TextField(
                    value = hourlyText,
                    onValueChange = { hourlyText = it },
                    label = { Text("Hourly wage") },
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
            WageInputMode.ANNUAL_SALARY, WageInputMode.MONTHLY_SALARY -> {
                TextField(
                    value = salaryText,
                    onValueChange = { salaryText = it },
                    label = { Text(if (mode == WageInputMode.ANNUAL_SALARY) "Annual salary" else "Monthly salary") },
                    modifier = Modifier.padding(top = 16.dp)
                )
                TextField(
                    value = hoursPerWeekText,
                    onValueChange = { hoursPerWeekText = it },
                    label = { Text("Hours worked per week") },
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        Button(
            onClick = {
                val computedWage: Double? = when (mode) {
                    WageInputMode.HOURLY -> hourlyText.toDoubleOrNull()
                    WageInputMode.ANNUAL_SALARY -> {
                        val salary = salaryText.toDoubleOrNull()
                        val hours = hoursPerWeekText.toDoubleOrNull()
                        if (salary != null && salary > 0 && hours != null && hours > 0) {
                            annualSalaryToHourlyWage(salary, hours)
                        } else null
                    }
                    WageInputMode.MONTHLY_SALARY -> {
                        val salary = salaryText.toDoubleOrNull()
                        val hours = hoursPerWeekText.toDoubleOrNull()
                        if (salary != null && salary > 0 && hours != null && hours > 0) {
                            monthlySalaryToHourlyWage(salary, hours)
                        } else null
                    }
                }

                if (computedWage != null && computedWage > 0) {
                    val rounded = (computedWage * 100).roundToInt() / 100.0
                    viewModel.setHourlyWage(computedWage)
                    onDone()
                }
            },
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Save")
        }
    }
}