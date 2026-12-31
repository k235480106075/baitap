package com.visinhvien.app

import com.visinhvien.app.domain.TransactionFormatters
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class TransactionFormattersTest {

    @Test
    fun formatVnd_usesDotSeparatorAndDongSuffix() {
        assertEquals("0 đ", TransactionFormatters.formatVnd(0L))
        assertEquals("35.000 đ", TransactionFormatters.formatVnd(35_000L))
        assertEquals("1.250.000 đ", TransactionFormatters.formatVnd(1_250_000L))
        assertEquals("-20.000 đ", TransactionFormatters.formatVnd(-20_000L))
    }

    @Test
    fun formatSignedVnd_addsPlusOrMinusPrefix() {
        assertEquals("+500.000 đ", TransactionFormatters.formatSignedVnd(500_000L, isIncome = true))
        assertEquals("-35.000 đ", TransactionFormatters.formatSignedVnd(35_000L, isIncome = false))
    }

    @Test
    fun sanitizeAndParseAmount_stripsNonDigitsAndLeadingZeros() {
        assertEquals("35000", TransactionFormatters.sanitizeAmountDigits("0035.000 đ"))
        assertEquals(35_000L, TransactionFormatters.parseAmount("35.000"))
        assertEquals(0L, TransactionFormatters.parseAmount("abc"))
        assertEquals("35.000", TransactionFormatters.formatGroupingDigits("35000"))
    }

    @Test
    fun formatDateAndHeader_usesVietnameseDdMmYyyy() {
        val today = LocalDate.of(2026, 12, 29)
        assertEquals("29/12/2026", TransactionFormatters.formatDate(today.toEpochDay()))
        assertEquals(
            "Hôm nay • 29/12/2026",
            TransactionFormatters.formatDateHeader(today.toEpochDay(), today)
        )
        assertEquals(
            "Hôm qua • 28/12/2026",
            TransactionFormatters.formatDateHeader(today.minusDays(1).toEpochDay(), today)
        )
        assertEquals(
            "20/12/2026",
            TransactionFormatters.formatDateHeader(LocalDate.of(2026, 12, 20).toEpochDay(), today)
        )
    }

    @Test
    fun formatMonth_andUtcRoundTrip() {
        assertEquals("Tháng 03/2026", TransactionFormatters.formatMonth(YearMonth.of(2026, 3)))
        assertEquals("Tháng 12/2026", TransactionFormatters.formatMonth(YearMonth.of(2026, 12)))

        val epochDay = LocalDate.of(2026, 12, 29).toEpochDay()
        val millis = TransactionFormatters.epochDayToUtcMillis(epochDay)
        assertEquals(epochDay, TransactionFormatters.utcMillisToEpochDay(millis))
    }
}
