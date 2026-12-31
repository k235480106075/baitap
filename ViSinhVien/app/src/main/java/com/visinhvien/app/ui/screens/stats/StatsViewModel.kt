package com.visinhvien.app.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.visinhvien.app.data.model.TransactionType
import com.visinhvien.app.data.repository.TransactionRepository
import com.visinhvien.app.ui.components.CategoryBreakdown
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.YearMonth

data class StatsUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val expenseByCategory: List<CategoryBreakdown> = emptyList()
) {
    val net: Long get() = totalIncome - totalExpense
}

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModel(repository: TransactionRepository) : ViewModel() {
    private val selectedMonth = MutableStateFlow(YearMonth.now())

    private val monthTransactions = selectedMonth.flatMapLatest { month ->
        repository.observeMonthTransactions(month)
    }

    val uiState: StateFlow<StatsUiState> = combine(
        selectedMonth,
        monthTransactions
    ) { month, transactions ->
        val totalIncome = transactions
            .filter { it.transactionType == TransactionType.INCOME }
            .sumOf { it.amount }
        val expenseItems = transactions
            .filter { it.transactionType == TransactionType.EXPENSE }
        val totalExpense = expenseItems.sumOf { it.amount }

        val breakdowns = if (totalExpense > 0L) {
            expenseItems
                .groupBy { it.category }
                .map { (category, list) ->
                    val amount = list.sumOf { it.amount }
                    CategoryBreakdown(
                        category = category,
                        amount = amount,
                        percentage = amount.toFloat() / totalExpense.toFloat()
                    )
                }
                .sortedByDescending { it.amount }
        } else {
            emptyList()
        }

        StatsUiState(
            selectedMonth = month,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            expenseByCategory = breakdowns
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatsUiState()
    )

    fun previousMonth() {
        selectedMonth.value = selectedMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        selectedMonth.value = selectedMonth.value.plusMonths(1)
    }

    class Factory(private val repository: TransactionRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StatsViewModel(repository) as T
        }
    }
}
