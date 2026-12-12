package com.example.domain

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

private val indonesiaLocale = Locale.forLanguageTag("id-ID")

fun formatRupiah(amount: Long): String {
  val formatter = NumberFormat.getNumberInstance(indonesiaLocale)
  val absFormatted = formatter.format(abs(amount))
  return if (amount < 0) "-Rp $absFormatted" else "Rp $absFormatted"
}

fun formatSignedRupiah(amount: Long): String {
  val formatter = NumberFormat.getNumberInstance(indonesiaLocale)
  val absFormatted = formatter.format(abs(amount))
  return when {
    amount > 0 -> "+Rp $absFormatted"
    amount < 0 -> "-Rp $absFormatted"
    else -> "Rp 0"
  }
}

fun formatCompactRupiah(amount: Long): String {
  val absVal = abs(amount)
  val sign = if (amount < 0) "-" else ""
  return when {
    absVal >= 1_000_000_000L -> "${sign}Rp ${String.format(indonesiaLocale, "%.1fM", absVal / 1_000_000_000.0)}"
    absVal >= 1_000_000L -> "${sign}Rp ${String.format(indonesiaLocale, "%.1fjt", absVal / 1_000_000.0)}"
    absVal >= 1_000L -> "${sign}Rp ${absVal / 1_000L}rb"
    else -> formatRupiah(amount)
  }
}

fun formatPercent(value: Double): String {
  return String.format(indonesiaLocale, "%.1f%%", value)
}

fun formatDateTime(timestampMillis: Long): String {
  val formatter = SimpleDateFormat("dd MMM, HH:mm", indonesiaLocale)
  return formatter.format(Date(timestampMillis))
}

fun parseRupiahDigits(input: String): Long {
  val digits = input.filter { it.isDigit() }
  return digits.toLongOrNull() ?: 0L
}
