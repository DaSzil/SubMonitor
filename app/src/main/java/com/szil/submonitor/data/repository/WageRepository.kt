package com.szil.submonitor.data.repository

import android.content.Context
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.szil.submonitor.domain.model.SUPPORTED_CURRENCIES
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")
private val HOURLY_WAGE_KEY = doublePreferencesKey("hourly_wage")
private val WAGE_CURRENCY_KEY = stringPreferencesKey("wage_currency")
private val WAGE_INPUT_MODE_KEY = stringPreferencesKey("wage_input_mode")
private val LAST_SALARY_INPUT_KEY = doublePreferencesKey("last_salary_input")
private val LAST_HOURS_PER_WEEK_KEY = doublePreferencesKey("last_hours_per_week")

class WageRepository(private val context: Context) {

    val hourlyWage: Flow<Double> = context.dataStore.data.map { prefs ->
        prefs[HOURLY_WAGE_KEY] ?: 0.0
    }

    val wageCurrency: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[WAGE_CURRENCY_KEY] ?: SUPPORTED_CURRENCIES.first()
    }

    val wageInputMode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[WAGE_INPUT_MODE_KEY] ?: "HOURLY"
    }

    val lastSalaryInput: Flow<Double> = context.dataStore.data.map { prefs ->
        prefs[LAST_SALARY_INPUT_KEY] ?: 0.0
    }

    val lastHoursPerWeek: Flow<Double> = context.dataStore.data.map { prefs ->
        prefs[LAST_HOURS_PER_WEEK_KEY] ?: 40.0
    }

    suspend fun setHourlyWage(wage: Double) {
        context.dataStore.edit { prefs -> prefs[HOURLY_WAGE_KEY] = wage }
    }

    suspend fun setWageCurrency(currency: String) {
        context.dataStore.edit { prefs -> prefs[WAGE_CURRENCY_KEY] = currency }
    }

    suspend fun setWageInputDetails(mode: String, salaryInput: Double, hoursPerWeek: Double){
        context.dataStore.edit{
            it[WAGE_INPUT_MODE_KEY] = mode
            it[LAST_SALARY_INPUT_KEY] = salaryInput
            it[LAST_HOURS_PER_WEEK_KEY] = hoursPerWeek
        }
    }
}