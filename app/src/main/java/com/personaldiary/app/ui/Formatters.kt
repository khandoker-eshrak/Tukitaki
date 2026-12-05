package com.personaldiary.app.ui

import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

object Formatters {
    private val takaFormat = NumberFormat.getNumberInstance(Locale("en", "BD")).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 2
    }

    private val monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy")
    private val dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy")
    private val shortDateFormatter = DateTimeFormatter.ofPattern("dd MMM (EEE)")

    fun taka(amount: Double): String {
        val sign = if (amount < 0) "-" else ""
        return "${sign}৳${takaFormat.format(kotlin.math.abs(amount))}"
    }

    fun mealCount(count: Double): String {
        return if (count % 1.0 == 0.0) {
            count.toLong().toString()
        } else {
            "%.1f".format(Locale.US, count)
        }
    }

    fun formatMonth(month: YearMonth): String = month.format(monthFormatter)

    fun formatDate(epochDay: Long): String = LocalDate.ofEpochDay(epochDay).format(dateFormatter)

    fun formatShortDate(epochDay: Long): String = LocalDate.ofEpochDay(epochDay).format(shortDateFormatter)
}
