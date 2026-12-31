package com.visinhvien.app

import com.visinhvien.app.domain.BudgetEvaluator
import com.visinhvien.app.domain.BudgetLevel
import com.visinhvien.app.domain.DateRanges
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class BudgetStatusTest {

    @Test
    fun evaluate_notSetWhenLimitIsZeroOrNegative() {
        assertEquals(BudgetLevel.NOT_SET, BudgetEvaluator.evaluate(500_000L, 0L).level)
        assertEquals(BudgetLevel.NOT_SET, BudgetEvaluator.evaluate(500_000L, -100L).level)
    }

    @Test
    fun evaluate_thresholdsAt80And100Percent() {
        val normal = BudgetEvaluator.evaluate(790_000L, 1_000_000L)
        assertEquals(BudgetLevel.NORMAL, normal.level)
        assertEquals(210_000L, normal.remaining)
        assertEquals(0L, normal.exceeded)

        val warning = BudgetEvaluator.evaluate(800_000L, 1_000_000L)
        assertEquals(BudgetLevel.WARNING, warning.level)
        assertEquals(80, warning.percentage)
        assertEquals(200_000L, warning.remaining)

        val exact100 = BudgetEvaluator.evaluate(1_000_000L, 1_000_000L)
        assertEquals(BudgetLevel.EXCEEDED, exact100.level)
        assertEquals(100, exact100.percentage)
        assertEquals(0L, exact100.remaining)
        assertEquals(0L, exact100.exceeded)

        val over = BudgetEvaluator.evaluate(1_250_000L, 1_000_000L)
        assertEquals(BudgetLevel.EXCEEDED, over.level)
        assertEquals(125, over.percentage)
        assertEquals(250_000L, over.exceeded)
    }

    @Test
    fun checkWarningOnSave_respectsUnsetAndThresholdRules() {
        assertNull(BudgetEvaluator.checkWarningOnSave(0L, 500_000L, 0L, isNew = true))
        assertNull(BudgetEvaluator.checkWarningOnSave(0L, 700_000L, 1_000_000L, isNew = true))

        val warn80 = BudgetEvaluator.checkWarningOnSave(500_000L, 800_000L, 1_000_000L, isNew = true)
        assertNotNull(warn80)
        assertEquals(BudgetLevel.WARNING, warn80!!.level)

        val warn100 = BudgetEvaluator.checkWarningOnSave(800_000L, 1_100_000L, 1_000_000L, isNew = true)
        assertNotNull(warn100)
        assertEquals(BudgetLevel.EXCEEDED, warn100!!.level)

        // Chỉnh sửa ghi chú không làm tăng tổng chi ở mức cảnh báo thì không hiện lại dialog.
        assertNull(BudgetEvaluator.checkWarningOnSave(850_000L, 850_000L, 1_000_000L, isNew = false))
    }

    @Test
    fun monthBounds_returnsExactStartAndEndDays() {
        val (start, end) = DateRanges.monthBounds(YearMonth.of(2026, 2))
        assertEquals(LocalDate.of(2026, 2, 1).toEpochDay(), start)
        assertEquals(LocalDate.of(2026, 2, 28).toEpochDay(), end)
    }
}
