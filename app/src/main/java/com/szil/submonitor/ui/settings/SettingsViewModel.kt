package com.szil.submonitor.ui.settings


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.szil.submonitor.data.repository.WageRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


class SettingsViewModel(
    private val wageRepository: WageRepository
) : ViewModel(){

    val hourlyWage = wageRepository.hourlyWage.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0.0
    )

    fun setHourlyWage(wage: Double) {
        viewModelScope.launch {
            wageRepository.setHourlyWage(wage)
        }
    }
}