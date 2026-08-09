package com.szil.submonitor.domain.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatRenewalDate(epochMillis: Long): String {
    val formatter = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    return formatter.format(Date(epochMillis))
}