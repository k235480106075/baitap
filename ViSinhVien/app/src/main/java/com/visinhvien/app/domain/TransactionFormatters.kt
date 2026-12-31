package com.visinhvien.app.domain

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

object TransactionFormatters {
    private const val MAX_AMOUNT_DIGITS = 12

    private val vndSymbols = DecimalFormatSymbols(Locale("vi", "VN")).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    private val integerFormatter: DecimalFormat
        get() = DecimalFormat("#,###", vndSymbols)

    private val dateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    fun formatVnd(amount: Long): String {
        val formatted = integerFormatter.format(amount)
        return "$formatted đ"
    }

    fun formatSignedVnd(amount: Long, isIncome: Boolean): String {
        val absValue = kotlin.math.abs(amount)
        val prefix = if (isIncome) "+" else "-"
        return "$prefix${formatVnd(absValue)}"
    }

    fun formatGroupingDigits(raw: String): String {
        val digits = sanitizeAmountDigits(raw)
        if (digits.isEmpty()) return ""
        val number = digits.toLongOrNull() ?: return digits
        return integerFormatter.format(number)
    }

    fun sanitizeAmountDigits(raw: String): String {
        val onlyDigits = raw.filter { it.isDigit() }.trimStart('0')
        return onlyDigits.take(MAX_AMOUNT_DIGITS)
    }

    fun parseAmount(raw: String): Long {
        val digits = raw.filter { it.isDigit() }
        return digits.toLongOrNull() ?: 0L
    }

    fun formatDate(epochDay: Long): String {
        return LocalDate.ofEpochDay(epochDay).format(dateFormatter)
    }

    fun formatDateHeader(epochDay: Long, today: LocalDate = LocalDate.now()): String {
        val date = LocalDate.ofEpochDay(epochDay)
        val formatted = date.format(dateFormatter)
        return when (date) {
            today -> "Hôm nay • $formatted"
            today.minusDays(1) -> "Hôm qua • $formatted"
            else -> formatted
        }
    }

    fun formatMonth(month: YearMonth): String {
        return "Tháng %02d/%d".format(month.monthValue, month.year)
    }

    fun epochDayToUtcMillis(epochDay: Long): Long {
        return LocalDate.ofEpochDay(epochDay)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
    }

    fun utcMillisToEpochDay(millis: Long): Long {
        return Instant.ofEpochMilli(millis)
            .atZone(ZoneOffset.UTC)
            .toLocalDate()
            .toEpochDay()
    }
}
