package com.szil.submonitor.domain.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.time.*
import java.time.temporal.ChronoUnit

fun formatRenewalDate(epochMillis: Long): String {
    val formatter = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    return formatter.format(Date(epochMillis))
}

private fun localDate(millis: Long): LocalDate =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()

fun startOfToday(): Long =
    LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

fun daysUntil(millis: Long): Long =
    ChronoUnit.DAYS.between(LocalDate.now(), localDate(millis))

fun localToPickerDate(millis: Long): Long =
    localDate(millis).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun pickerToLocalDate(utcMillis: Long): Long =
    Instant.ofEpochMilli(utcMillis).atZone(ZoneOffset.UTC).toLocalDate()
        .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()