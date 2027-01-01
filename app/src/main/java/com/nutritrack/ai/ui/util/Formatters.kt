package com.nutritrack.ai.ui.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private val FULL_DATE = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.US)
private val MEDIUM_DATE = DateTimeFormatter.ofPattern("EEE, d MMM", Locale.US)
private val SHORT_DATE = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.US)

fun formatKcal(value: Double): String = String.format(Locale.US, "%,d", value.roundToInt())

fun formatKcal(value: Int): String = String.format(Locale.US, "%,d", value)

fun formatGrams(value: Double): String = value.roundToInt().toString()

/** Whole grams below 10 keep one decimal so small amounts (e.g. 0.5 g fat) do not look like zero. */
fun formatSmallGrams(value: Double): String =
    if (abs(value) < 9.95) String.format(Locale.US, "%.1f", value) else value.roundToInt().toString()

fun formatWeight(value: Double): String = String.format(Locale.US, "%.1f", value)

fun formatSignedWeight(value: Double): String {
    val sign = when {
        value > 0.05 -> "+"
        value < -0.05 -> "−"
        else -> ""
    }
    return sign + String.format(Locale.US, "%.1f", abs(value))
}

fun formatServings(value: Double): String =
    if (abs(value - value.roundToInt()) < 0.001) value.roundToInt().toString() else String.format(Locale.US, "%.1f", value)

fun formatFullDate(date: LocalDate): String = date.format(FULL_DATE)

fun formatMediumDate(date: LocalDate): String = date.format(MEDIUM_DATE)

fun formatShortDate(date: LocalDate): String = date.format(SHORT_DATE)

fun relativeDayLabel(date: LocalDate, today: LocalDate): String = when (date) {
    today -> "Today"
    today.minusDays(1) -> "Yesterday"
    today.plusDays(1) -> "Tomorrow"
    else -> formatMediumDate(date)
}

fun greetingForHour(hour: Int): String = when (hour) {
    in 5..11 -> "Good morning"
    in 12..16 -> "Good afternoon"
    in 17..21 -> "Good evening"
    else -> "Hello"
}

fun Int.toEpochDayLabel(today: LocalDate): String = relativeDayLabel(LocalDate.ofEpochDay(this.toLong()), today)
