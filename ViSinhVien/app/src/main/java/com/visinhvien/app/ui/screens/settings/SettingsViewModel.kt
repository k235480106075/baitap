package com.visinhvien.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.visinhvien.app.data.repository.TransactionRepository
import com.visinhvien.app.domain.TransactionFormatters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SettingsUiState(
    val savedLimit: Long = 0L,
    val limitInputDigits: String = "",
    val inputError: String? = null,
    val message: String? = null
)

class SettingsViewModel(private val repository: TransactionRepository) : ViewModel() {
    private val initialLimit = repository.monthlyLimit.value

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            savedLimit = initialLimit,
            limitInputDigits = if (initialLimit > 0L) initialLimit.toString() else ""
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun onLimitInputChange(raw: String) {
        val sanitized = TransactionFormatters.sanitizeAmountDigits(raw)
        _uiState.update { it.copy(limitInputDigits = sanitized, inputError = null) }
    }

    fun onPresetSelected(amount: Long) {
        _uiState.update { it.copy(limitInputDigits = amount.toString(), inputError = null) }
    }

    fun saveMonthlyLimit() {
        val amount = TransactionFormatters.parseAmount(_uiState.value.limitInputDigits)
        if (amount <= 0L) {
            _uiState.update {
                it.copy(inputError = "Vui lòng nhập hạn mức lớn hơn 0 đ (hoặc bấm Xóa hạn mức).")
            }
            return
        }
        repository.setMonthlyLimit(amount)
        _uiState.update {
            it.copy(
                savedLimit = amount,
                inputError = null,
                message = "Đã lưu hạn mức: ${TransactionFormatters.formatVnd(amount)}/tháng"
            )
        }
    }

    fun clearMonthlyLimit() {
        repository.clearMonthlyLimit()
        _uiState.update {
            it.copy(
                savedLimit = 0L,
                limitInputDigits = "",
                inputError = null,
                message = "Đã xóa hạn mức chi tiêu hàng tháng"
            )
        }
    }

    fun consumeMessage() {
        _uiState.update { it.copy(message = null) }
    }

    class Factory(private val repository: TransactionRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(repository) as T
        }
    }
}
