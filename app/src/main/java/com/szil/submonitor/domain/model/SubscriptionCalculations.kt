package com.szil.submonitor.domain.model

fun Subscription.monthlyCost(): Double {
    return when (billingCycle) {
        BillingCycle.WEEKLY -> cost * 4.345   // average weeks per month
        BillingCycle.MONTHLY -> cost
        BillingCycle.YEARLY -> cost / 12
    }
}

fun List<Subscription>.totalMonthlyCost(): Double {
    return sumOf { it.monthlyCost() }
}

fun Double.toHoursWorked(hourlyWage: Double): Double {
    require(hourlyWage > 0) { "Hourly wage must be greater than zero" }
    return this / hourlyWage
}

fun monthlySalaryToHourlyWage(monthlySalary: Double, hoursPerWeek: Double): Double {
    require(monthlySalary > 0) { "Monthly salary must be greater than zero" }
    require(hoursPerWeek > 0) { "Hours per week must be greater than zero" }
    val annualSalary = monthlySalary * 12
    return annualSalaryToHourlyWage(annualSalary, hoursPerWeek)
}

fun annualSalaryToHourlyWage(annualSalary: Double, hoursPerWeek: Double): Double {
    require(annualSalary > 0) { "Annual salary must be greater than zero" }
    require(hoursPerWeek > 0) { "Hours per week must be greater than zero" }
    return annualSalary / 52 / hoursPerWeek
}

fun hourlyWageToAnnualSalary(hourlyWage: Double, hoursPerWeek: Double): Double =
    hourlyWage * hoursPerWeek * 52

fun hourlyWageToMonthlySalary(hourlyWage: Double, hoursPerWeek: Double) : Double =
    hourlyWage * hoursPerWeek * 4.345