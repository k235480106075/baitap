package com.visinhvien.app.data.repository

import com.visinhvien.app.data.local.BudgetPreferences
import com.visinhvien.app.data.local.TransactionDao
import com.visinhvien.app.data.local.TransactionEntity
import com.visinhvien.app.data.model.TransactionType
import com.visinhvien.app.data.storage.ReceiptImageStorage
import com.visinhvien.app.domain.BudgetEvaluator
import com.visinhvien.app.domain.BudgetStatus
import com.visinhvien.app.domain.DateRanges
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import java.time.YearMonth

data class SaveTransactionResult(
    val id: Long,
    val warningBudgetStatus: BudgetStatus?
)

class TransactionRepository(
    private val dao: TransactionDao,
    private val budgetPreferences: BudgetPreferences,
    private val imageStorage: ReceiptImageStorage
) {
    val monthlyLimit: StateFlow<Long> = budgetPreferences.monthlyLimit

    fun observeBalance(): Flow<Long> = combine(
        dao.observeTotalByType(TransactionType.INCOME.name),
        dao.observeTotalByType(TransactionType.EXPENSE.name)
    ) { totalIncome, totalExpense ->
        totalIncome - totalExpense
    }

    fun observeRecent(limit: Int = 5): Flow<List<TransactionEntity>> = dao.observeRecent(limit)

    fun observeMonthTransactions(month: YearMonth): Flow<List<TransactionEntity>> {
        val (start, end) = DateRanges.monthBounds(month)
        return dao.observeByDateRange(start, end)
    }

    fun observeMonthIncome(month: YearMonth): Flow<Long> {
        val (start, end) = DateRanges.monthBounds(month)
        return dao.observeTotalByTypeInRange(TransactionType.INCOME.name, start, end)
    }

    fun observeMonthExpense(month: YearMonth): Flow<Long> {
        val (start, end) = DateRanges.monthBounds(month)
        return dao.observeTotalByTypeInRange(TransactionType.EXPENSE.name, start, end)
    }

    suspend fun getById(id: Long): TransactionEntity? = dao.getById(id)

    suspend fun saveTransaction(
        existing: TransactionEntity?,
        type: TransactionType,
        amount: Long,
        categoryId: String,
        dateEpochDay: Long,
        note: String,
        imagePath: String?
    ): SaveTransactionResult {
        val month = YearMonth.from(LocalDate.ofEpochDay(dateEpochDay))
        val (start, end) = DateRanges.monthBounds(month)
        val oldMonthSpent = dao.getTotalByTypeInRange(TransactionType.EXPENSE.name, start, end)
        val limit = budgetPreferences.getCurrentLimit()

        val finalImagePath = if (type == TransactionType.EXPENSE) imagePath else null
        val entity = TransactionEntity(
            id = existing?.id ?: 0L,
            type = type.name,
            amount = amount,
            categoryId = categoryId,
            dateEpochDay = dateEpochDay,
            note = note.trim(),
            imagePath = finalImagePath,
            createdAt = existing?.createdAt ?: System.currentTimeMillis()
        )

        val savedId = if (existing == null) {
            dao.insert(entity)
        } else {
            dao.update(entity)
            existing.id
        }

        // Xóa file ảnh cũ nếu người dùng bỏ ảnh, đổi ảnh mới, hoặc chuyển từ Chi sang Thu.
        val oldImagePath = existing?.imagePath
        if (!oldImagePath.isNullOrBlank() && oldImagePath != finalImagePath) {
            imageStorage.deleteImage(oldImagePath)
        }

        val warningStatus = if (type == TransactionType.EXPENSE) {
            val newMonthSpent = dao.getTotalByTypeInRange(TransactionType.EXPENSE.name, start, end)
            BudgetEvaluator.checkWarningOnSave(
                oldSpent = oldMonthSpent,
                newSpent = newMonthSpent,
                limit = limit,
                isNew = existing == null
            )
        } else {
            null
        }

        return SaveTransactionResult(id = savedId, warningBudgetStatus = warningStatus)
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        dao.delete(transaction)
        imageStorage.deleteImage(transaction.imagePath)
    }

    fun setMonthlyLimit(limit: Long) {
        budgetPreferences.setMonthlyLimit(limit)
    }

    fun clearMonthlyLimit() {
        budgetPreferences.clearMonthlyLimit()
    }
}
