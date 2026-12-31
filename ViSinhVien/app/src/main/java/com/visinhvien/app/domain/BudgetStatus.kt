package com.visinhvien.app.domain

import java.time.LocalDate
import java.time.YearMonth

enum class BudgetLevel {
    NOT_SET,
    NORMAL,   // < 80%
    WARNING,  // >= 80% và < 100%
    EXCEEDED  // >= 100%
}

data class BudgetStatus(
    val spent: Long,
    val limit: Long,
    val level: BudgetLevel,
    val progress: Float,
    val percentage: Int
) {
    val remaining: Long
        get() = (limit - spent).coerceAtLeast(0L)

    val exceeded: Long
        get() = (spent - limit).coerceAtLeast(0L)

    val isSet: Boolean
        get() = limit > 0L
}

object BudgetEvaluator {
    fun evaluate(spent: Long, limit: Long): BudgetStatus {
        val safeSpent = spent.coerceAtLeast(0L)
        if (limit <= 0L) {
            return BudgetStatus(
                spent = safeSpent,
                limit = 0L,
                level = BudgetLevel.NOT_SET,
                progress = 0f,
                percentage = 0
            )
        }

        val level = when {
            safeSpent >= limit -> BudgetLevel.EXCEEDED
            safeSpent.toDouble() / limit.toDouble() >= 0.8 -> BudgetLevel.WARNING
            else -> BudgetLevel.NORMAL
        }
        val ratio = (safeSpent.toDouble() / limit.toDouble())
        val progress = ratio.toFloat().coerceIn(0f, 1f)
        val percentage = (ratio * 100.0).toInt()

        return BudgetStatus(
            spent = safeSpent,
            limit = limit,
            level = level,
            progress = progress,
            percentage = percentage
        )
    }

    /**
     * Trả về trạng thái cần cảnh báo khi lưu một khoản Chi trong tháng, hoặc null nếu không cần cảnh báo.
     * - Chưa đặt hạn mức (limit <= 0): không cảnh báo.
     * - Tổng chi sau khi lưu >= 80% hoặc >= 100%: cảnh báo khi tạo mới hoặc khi tăng chi / đổi mức cảnh báo.
     */
    fun checkWarningOnSave(
        oldSpent: Long,
        newSpent: Long,
        limit: Long,
        isNew: Boolean
    ): BudgetStatus? {
        if (limit <= 0L) return null
        val oldStatus = evaluate(oldSpent, limit)
        val newStatus = evaluate(newSpent, limit)
        if (newStatus.level != BudgetLevel.WARNING && newStatus.level != BudgetLevel.EXCEEDED) {
            return null
        }
        return if (isNew || newSpent > oldSpent || newStatus.level != oldStatus.level) {
            newStatus
        } else {
            null
        }
    }
}

object DateRanges {
    fun monthBounds(month: YearMonth): Pair<Long, Long> {
        val start: LocalDate = month.atDay(1)
        val end: LocalDate = month.atEndOfMonth()
        return start.toEpochDay() to end.toEpochDay()
    }
}
