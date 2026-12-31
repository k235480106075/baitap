package com.visinhvien.app.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Lưu hạn mức chi tiêu hàng tháng trong SharedPreferences (hoàn toàn offline).
 * Giá trị 0 nghĩa là chưa đặt hạn mức.
 */
class BudgetPreferences(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _monthlyLimit = MutableStateFlow(prefs.getLong(KEY_MONTHLY_LIMIT, 0L).coerceAtLeast(0L))
    val monthlyLimit: StateFlow<Long> = _monthlyLimit.asStateFlow()

    fun setMonthlyLimit(limit: Long) {
        val sanitized = limit.coerceAtLeast(0L)
        prefs.edit().putLong(KEY_MONTHLY_LIMIT, sanitized).apply()
        _monthlyLimit.value = sanitized
    }

    fun clearMonthlyLimit() {
        setMonthlyLimit(0L)
    }

    fun getCurrentLimit(): Long = _monthlyLimit.value

    companion object {
        private const val PREFS_NAME = "vi_sinh_vien_prefs"
        private const val KEY_MONTHLY_LIMIT = "monthly_budget_limit"
    }
}
