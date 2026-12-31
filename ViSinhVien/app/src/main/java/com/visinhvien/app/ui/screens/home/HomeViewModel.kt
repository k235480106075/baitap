package com.visinhvien.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.visinhvien.app.data.local.TransactionEntity
import com.visinhvien.app.data.repository.TransactionRepository
import com.visinhvien.app.domain.BudgetEvaluator
import com.visinhvien.app.domain.BudgetStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.YearMonth

data class HomeUiState(
    val currentMonth: YearMonth = YearMonth.now(),
    val balance: Long = 0L,
    val monthIncome: Long = 0L,
    val monthExpense: Long = 0L,
    val budgetStatus: BudgetStatus = BudgetEvaluator.evaluate(0L, 0L),
    val recentTransactions: List<TransactionEntity> = emptyList()
)

class HomeViewModel(repository: TransactionRepository) : ViewModel() {
    private val currentMonth = YearMonth.now()

    val uiState: StateFlow<HomeUiState> = combine(
        repository.observeBalance(),
        repository.observeMonthIncome(currentMonth),
        repository.observeMonthExpense(currentMonth),
        repository.monthlyLimit,
        repository.observeRecent(limit = 5)
    ) { balance, monthIncome, monthExpense, monthlyLimit, recent ->
        HomeUiState(
            currentMonth = currentMonth,
            balance = balance,
            monthIncome = monthIncome,
            monthExpense = monthExpense,
            budgetStatus = BudgetEvaluator.evaluate(monthExpense, monthlyLimit),
            recentTransactions = recent
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(currentMonth = currentMonth)
    )

    class Factory(private val repository: TransactionRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(repository) as T
        }
    }
}
