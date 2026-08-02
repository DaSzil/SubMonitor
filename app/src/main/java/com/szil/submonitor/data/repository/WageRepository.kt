package com.szil.submonitor.data.repository

import android.content.Context
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")
private val HOURLY_WAGE_KEY = doublePreferencesKey("hourly_wage")

class WageRepository(private val context: Context) {

    val hourlyWage: Flow<Double> = context.dataStore.data.map { prefs ->
        prefs[HOURLY_WAGE_KEY] ?: 0.0
    }

    suspend fun setHourlyWage(wage: Double) {
        context.dataStore.edit { prefs ->
            prefs[HOURLY_WAGE_KEY] = wage
        }
    }
}