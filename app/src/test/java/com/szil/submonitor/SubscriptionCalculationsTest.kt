package com.szil.submonitor

import com.szil.submonitor.domain.model.BillingCycle
import com.szil.submonitor.domain.model.Subscription
import com.szil.submonitor.domain.model.monthlyCost
import com.szil.submonitor.domain.model.toHoursWorked
import org.junit.Test
import org.junit.Assert.*

class SubscriptionCalculationsTest {

    @Test
    fun yearlySubscriptionConvertsCorrectlyToMonthlyCost() {
        val sub = Subscription(
            name = "Amazon Prime",
            cost = 60.0,
            billingCycle = BillingCycle.YEARLY,
            nextRenewalDate = 0L
        )
        assertEquals(5.0, sub.monthlyCost(), 0.01)
    }

    @Test
    fun monthlyCostConvertsToHoursWorkedBasedOnWage() {
        val hours = 50.0.toHoursWorked(hourlyWage = 25.0)
        assertEquals(2.0, hours, 0.01)
    }
}