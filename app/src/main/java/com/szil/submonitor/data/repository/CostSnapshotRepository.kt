package com.szil.submonitor.data.repository

import com.szil.submonitor.data.local.CostSnapshotDao
import com.szil.submonitor.data.local.CostSnapshotEntity
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class CostSnapshotRepository(private val dao: CostSnapshotDao) {

    fun getAllSnapshots(): Flow<List<CostSnapshotEntity>> = dao.getAll()

    suspend fun recordSnapshotIfNeeded(totalMonthlyCost: Double, currency: String, hoursWorkedPerMonth: Double) {
        val weekStart = currentWeekStart()
        dao.insert(
            CostSnapshotEntity(
                id = dao.getForWeek(weekStart)?.id ?: 0,
                weekStartDate = weekStart,
                totalMonthlyCost = totalMonthlyCost,
                currency = currency,
                hoursWorkedPerMonth = hoursWorkedPerMonth
            )
        )
    }

    private fun currentWeekStart(): Long {
        val calendar = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }

    suspend fun deleteAllSnapshots() = dao.deleteAll()
}