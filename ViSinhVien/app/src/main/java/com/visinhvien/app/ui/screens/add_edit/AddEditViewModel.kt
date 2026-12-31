package com.visinhvien.app.ui.screens.add_edit

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.visinhvien.app.data.local.TransactionEntity
import com.visinhvien.app.data.model.Category
import com.visinhvien.app.data.model.TransactionType
import com.visinhvien.app.data.repository.TransactionRepository
import com.visinhvien.app.data.storage.ReceiptImageStorage
import com.visinhvien.app.domain.BudgetStatus
import com.visinhvien.app.domain.TransactionFormatters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.YearMonth

data class AddEditUiState(
    val isLoading: Boolean = false,
    val isEditing: Boolean = false,
    val isSaving: Boolean = false,
    val type: TransactionType = TransactionType.EXPENSE,
    val amountDigits: String = "",
    val selectedCategoryId: String? = null,
    val dateEpochDay: Long = LocalDate.now().toEpochDay(),
    val note: String = "",
    val displayedImagePath: String? = null,
    val amountError: String? = null,
    val categoryError: String? = null,
    val budgetWarning: BudgetStatus? = null,
    val warningMonth: YearMonth = YearMonth.now(),
    val saveCompleted: Boolean = false
)

class AddEditViewModel(
    private val transactionId: Long?,
    private val repository: TransactionRepository,
    private val imageStorage: ReceiptImageStorage
) : ViewModel() {

    private var existingTransaction: TransactionEntity? = null
    private var pendingTempPhotoPath: String? = null
    private var pendingCameraCapturePath: String? = null
    private var savedSuccessfully = false

    private val _uiState = MutableStateFlow(
        AddEditUiState(
            isLoading = transactionId != null && transactionId > 0L,
            isEditing = transactionId != null && transactionId > 0L
        )
    )
    val uiState: StateFlow<AddEditUiState> = _uiState.asStateFlow()

    init {
        if (transactionId != null && transactionId > 0L) {
            loadTransaction(transactionId)
        }
    }

    private fun loadTransaction(id: Long) {
        viewModelScope.launch {
            val entity = repository.getById(id)
            if (entity != null) {
                existingTransaction = entity
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isEditing = true,
                        type = entity.transactionType,
                        amountDigits = entity.amount.toString(),
                        selectedCategoryId = entity.categoryId,
                        dateEpochDay = entity.dateEpochDay,
                        note = entity.note,
                        displayedImagePath = entity.imagePath?.takeIf { path -> File(path).exists() }
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false, isEditing = false) }
            }
        }
    }

    fun onTypeChange(newType: TransactionType) {
        _uiState.update { current ->
            if (current.type == newType) return@update current
            val validCategories = Category.forType(newType).map { it.id }
            val nextCategory = current.selectedCategoryId?.takeIf { it in validCategories }
            // Ảnh chỉ áp dụng cho khoản Chi; ẩn ảnh tạm khi chuyển sang Thu.
            val nextImage = if (newType == TransactionType.EXPENSE) {
                current.displayedImagePath
            } else {
                null
            }
            current.copy(
                type = newType,
                selectedCategoryId = nextCategory,
                displayedImagePath = nextImage,
                categoryError = null
            )
        }
    }

    fun onAmountInputChange(raw: String) {
        val sanitized = TransactionFormatters.sanitizeAmountDigits(raw)
        _uiState.update {
            it.copy(amountDigits = sanitized, amountError = null)
        }
    }

    fun onQuickAmountSelected(amount: Long) {
        _uiState.update {
            it.copy(amountDigits = amount.toString(), amountError = null)
        }
    }

    fun onCategorySelected(categoryId: String) {
        _uiState.update {
            it.copy(selectedCategoryId = categoryId, categoryError = null)
        }
    }

    fun onDateSelected(epochDay: Long) {
        _uiState.update { it.copy(dateEpochDay = epochDay) }
    }

    fun onNoteChange(note: String) {
        _uiState.update { it.copy(note = note) }
    }

    fun prepareCameraCaptureUri(): Uri {
        // Xóa file tạm chưa dùng từ lần mở camera trước (nếu có).
        pendingCameraCapturePath?.let { path ->
            if (path != pendingTempPhotoPath) {
                imageStorage.deleteImage(path)
            }
        }
        val file = imageStorage.createTempPhotoFile()
        pendingCameraCapturePath = file.absolutePath
        return imageStorage.getUriForFile(file)
    }

    fun onCameraCaptureResult(success: Boolean) {
        val capturedPath = pendingCameraCapturePath
        pendingCameraCapturePath = null
        if (capturedPath == null) return

        val capturedFile = File(capturedPath)
        if (success && capturedFile.exists() && capturedFile.length() > 0L) {
            // Xóa ảnh tạm cũ trước khi thay thế bằng ảnh vừa chụp lại.
            pendingTempPhotoPath?.let { oldTemp ->
                if (oldTemp != capturedPath) {
                    imageStorage.deleteImage(oldTemp)
                }
            }
            pendingTempPhotoPath = capturedPath
            _uiState.update { it.copy(displayedImagePath = capturedPath) }
        } else {
            imageStorage.deleteImage(capturedPath)
        }
    }

    fun onRemovePhoto() {
        pendingTempPhotoPath?.let {
            imageStorage.deleteImage(it)
            pendingTempPhotoPath = null
        }
        _uiState.update { it.copy(displayedImagePath = null) }
    }

    fun save() {
        val current = _uiState.value
        if (current.isSaving) return

        val amount = TransactionFormatters.parseAmount(current.amountDigits)
        val amountError = if (amount <= 0L) "Vui lòng nhập số tiền lớn hơn 0" else null
        val categoryId = current.selectedCategoryId
        val categoryError = if (categoryId.isNullOrBlank()) "Vui lòng chọn danh mục" else null

        if (amountError != null || categoryError != null) {
            _uiState.update {
                it.copy(amountError = amountError, categoryError = categoryError)
            }
            return
        }

        _uiState.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            val finalImagePath = if (current.type == TransactionType.EXPENSE) {
                val tempPath = pendingTempPhotoPath
                if (tempPath != null && current.displayedImagePath == tempPath) {
                    imageStorage.persistTempPhoto(tempPath)
                } else {
                    current.displayedImagePath
                }
            } else {
                // Nếu chuyển từ Chi sang Thu thì xóa file tạm nếu có.
                pendingTempPhotoPath?.let { imageStorage.deleteImage(it) }
                null
            }
            pendingTempPhotoPath = null

            val result = repository.saveTransaction(
                existing = existingTransaction,
                type = current.type,
                amount = amount,
                categoryId = categoryId!!,
                dateEpochDay = current.dateEpochDay,
                note = current.note,
                imagePath = finalImagePath
            )
            savedSuccessfully = true

            val savedMonth = YearMonth.from(LocalDate.ofEpochDay(current.dateEpochDay))
            if (result.warningBudgetStatus != null) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        budgetWarning = result.warningBudgetStatus,
                        warningMonth = savedMonth
                    )
                }
            } else {
                _uiState.update {
                    it.copy(isSaving = false, saveCompleted = true)
                }
            }
        }
    }

    fun dismissWarningAndFinish() {
        _uiState.update {
            it.copy(budgetWarning = null, saveCompleted = true)
        }
    }

    override fun onCleared() {
        super.onCleared()
        if (!savedSuccessfully) {
            pendingTempPhotoPath?.let { imageStorage.deleteImage(it) }
            pendingCameraCapturePath?.let { imageStorage.deleteImage(it) }
        }
    }

    class Factory(
        private val transactionId: Long?,
        private val repository: TransactionRepository,
        private val imageStorage: ReceiptImageStorage
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AddEditViewModel(transactionId, repository, imageStorage) as T
        }
    }
}
