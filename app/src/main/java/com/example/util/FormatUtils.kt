package com.example.util

import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val idLocale = Locale.forLanguageTag("id-ID")

fun formatRupiah(amount: Long, showSign: Boolean = false, isIncome: Boolean = true): String {
    val formatter = NumberFormat.getNumberInstance(idLocale)
    val absFormatted = formatter.format(kotlin.math.abs(amount))
    return when {
        showSign && isIncome -> "+Rp$absFormatted"
        showSign && !isIncome -> "-Rp$absFormatted"
        amount < 0 -> "-Rp$absFormatted"
        else -> "Rp$absFormatted"
    }
}

fun formatRupiahSpaced(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(idLocale)
    return "Rp ${formatter.format(kotlin.math.abs(amount))}"
}

fun formatCompactRupiah(amount: Long): String {
    val abs = kotlin.math.abs(amount)
    return when {
        abs >= 1_000_000_000 -> String.format(idLocale, "%.1fM", abs / 1_000_000_000.0)
        abs >= 1_000_000 -> String.format(idLocale, "%.1fjt", abs / 1_000_000.0).replace(",0", "")
        abs >= 1_000 -> "${abs / 1_000}rb"
        else -> abs.toString()
    }
}

fun maskAccountNumber(lastFour: String = "4829"): String = "••••  ••••  ••••  $lastFour"

fun getTimeGreeting(isEnglish: Boolean = false, hour: Int = LocalTime.now().hour): Pair<String, Boolean> {
    val isNight = hour >= 20 || hour < 5
    val greeting = when (hour) {
        in 5..10 -> if (isEnglish) "Good morning" else "Selamat pagi"
        in 11..14 -> if (isEnglish) "Good afternoon" else "Selamat siang"
        in 15..18 -> if (isEnglish) "Good evening" else "Selamat sore"
        else -> if (isEnglish) "Good night" else "Selamat malam"
    }
    return greeting to isNight
}

fun formatDayHeader(timestampMillis: Long, isEnglish: Boolean = false): String {
    val zone = ZoneId.systemDefault()
    val date = Instant.ofEpochMilli(timestampMillis).atZone(zone).toLocalDate()
    val today = LocalDate.now(zone)
    return when (date) {
        today -> if (isEnglish) "Today" else "Hari Ini"
        today.minusDays(1) -> if (isEnglish) "Yesterday" else "Kemarin"
        else -> {
            val locale = if (isEnglish) Locale.ENGLISH else idLocale
            date.format(DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", locale))
        }
    }
}

fun formatTimeOnly(timestampMillis: Long): String {
    val dt = LocalDateTime.ofInstant(Instant.ofEpochMilli(timestampMillis), ZoneId.systemDefault())
    return dt.format(DateTimeFormatter.ofPattern("HH:mm", idLocale))
}

fun formatFullDateTime(timestampMillis: Long): String {
    val dt = LocalDateTime.ofInstant(Instant.ofEpochMilli(timestampMillis), ZoneId.systemDefault())
    return dt.format(DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", idLocale))
}
