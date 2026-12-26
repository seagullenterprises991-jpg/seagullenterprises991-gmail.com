package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateAndFormat {
    private val dateKeyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val monthKeyFmt = SimpleDateFormat("yyyy-MM", Locale.US)
    private val displayDateFmt = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
    private val timeFmt = SimpleDateFormat("hh:mm a", Locale.US)
    private val monthDisplayFmt = SimpleDateFormat("MMMM yyyy", Locale.ENGLISH)
    private val inrFormat: NumberFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        maximumFractionDigits = 0
    }

    fun todayKey(): String = dateKeyFmt.format(Date())
    fun currentMonthKey(): String = monthKeyFmt.format(Date())
    fun currentTimeLabel(): String = timeFmt.format(Date())
    fun formatDisplayDate(dateKey: String): String {
        return try {
            val d = dateKeyFmt.parse(dateKey) ?: return dateKey
            displayDateFmt.format(d)
        } catch (_: Exception) {
            dateKey
        }
    }

    fun formatMonthLabel(monthKey: String): String {
        return try {
            val d = monthKeyFmt.parse(monthKey) ?: return monthKey
            monthDisplayFmt.format(d)
        } catch (_: Exception) {
            monthKey
        }
    }

    fun isLateArrival(calendar: Calendar = Calendar.getInstance()): Boolean {
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)
        return hour > 10 || (hour == 10 && minute > 15)
    }

    fun formatDuration(minutes: Long): String {
        if (minutes <= 0L) return "0h 0m"
        val h = minutes / 60L
        val m = minutes % 60L
        return "${h}h ${m}m"
    }

    fun formatInr(amount: Double): String = inrFormat.format(amount)

    fun applyAgreementPlaceholders(
        template: String,
        customerName: String,
        mobile: String,
        agreementDate: String,
        vehicleNumber: String
    ): String {
        return template
            .replace("{CUSTOMER_NAME}", customerName.trim())
            .replace("{MOBILE}", mobile.trim())
            .replace("{AGREEMENT_DATE}", agreementDate.trim())
            .replace("{VEHICLE_NUMBER}", vehicleNumber.trim().ifBlank { "N/A" })
    }

    fun safeDocId(raw: String): String {
        return raw.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
    }
}
