package com.visinhvien.app.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.visinhvien.app.data.local.TransactionEntity
import com.visinhvien.app.data.model.TransactionType
import com.visinhvien.app.data.repository.TransactionRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth

enum class HistoryFilter(val label: String) {
    ALL("Tất cả"),
    INCOME("Thu"),
    EXPENSE("Chi")
}

data class DailyGroup(
    val epochDay: Long,
    val transactions: List<TransactionEntity>,
    val dailyIncome: Long,
    val dailyExpense: Long
) {
    val net: Long get() = dailyIncome - dailyExpense
}

data class HistoryUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    val selectedFilter: HistoryFilter = HistoryFilter.ALL,
    val monthIncome: Long = 0L,
    val monthExpense: Long = 0L,
    val groups: List<DailyGroup> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModel(private val repository: TransactionRepository) : ViewModel() {
    private val selectedMonth = MutableStateFlow(YearMonth.now())
    private val selectedFilter = MutableStateFlow(HistoryFilter.ALL)

    private val monthTransactions = selectedMonth.flatMapLatest { month ->
        repository.observeMonthTransactions(month)
    }

    val uiState: StateFlow<HistoryUiState> = combine(
        selectedMonth,
        selectedFilter,
        monthTransactions
    ) { month, filter, transactions ->
        val monthIncome = transactions
            .filter { it.transactionType == TransactionType.INCOME }
            .sumOf { it.amount }
        val monthExpense = transactions
            .filter { it.transactionType == TransactionType.EXPENSE }
            .sumOf { it.amount }

        val filtered = when (filter) {
            HistoryFilter.ALL -> transactions
            HistoryFilter.INCOME -> transactions.filter { it.transactionType == TransactionType.INCOME }
            HistoryFilter.EXPENSE -> transactions.filter { it.transactionType == TransactionType.EXPENSE }
        }

        val groups = filtered
            .groupBy { it.dateEpochDay }
            .entries
            .sortedByDescending { it.key }
            .map { (epochDay, items) ->
                DailyGroup(
                    epochDay = epochDay,
                    transactions = items,
                    dailyIncome = items.filter { it.transactionType == TransactionType.INCOME }.sumOf { it.amount },
                    dailyExpense = items.filter { it.transactionType == TransactionType.EXPENSE }.sumOf { it.amount }
                )
            }

        HistoryUiState(
            selectedMonth = month,
            selectedFilter = filter,
            monthIncome = monthIncome,
            monthExpense = monthExpense,
            groups = groups
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HistoryUiState()
    )

    fun previousMonth() {
        selectedMonth.value = selectedMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        selectedMonth.value = selectedMonth.value.plusMonths(1)
    }

    fun setFilter(filter: HistoryFilter) {
        selectedFilter.value = filter
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    class Factory(private val repository: TransactionRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HistoryViewModel(repository) as T
        }
    }
}
