package com.visinhvien.app

import android.app.Application
import com.visinhvien.app.data.local.AppDatabase
import com.visinhvien.app.data.local.BudgetPreferences
import com.visinhvien.app.data.repository.TransactionRepository
import com.visinhvien.app.data.storage.ReceiptImageStorage

class ViSinhVienApp : Application() {
    lateinit var database: AppDatabase
        private set
    lateinit var budgetPreferences: BudgetPreferences
        private set
    lateinit var receiptImageStorage: ReceiptImageStorage
        private set
    lateinit var repository: TransactionRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        budgetPreferences = BudgetPreferences(this)
        receiptImageStorage = ReceiptImageStorage(this)
        repository = TransactionRepository(
            dao = database.transactionDao(),
            budgetPreferences = budgetPreferences,
            imageStorage = receiptImageStorage
        )
    }
}
