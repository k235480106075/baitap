package com.visinhvien.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.visinhvien.app.data.model.Category
import com.visinhvien.app.data.model.TransactionType

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val type: String,
    val amount: Long,
    val categoryId: String,
    val dateEpochDay: Long,
    val note: String = "",
    val imagePath: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    val transactionType: TransactionType
        get() = TransactionType.fromName(type)

    val category: Category
        get() = Category.fromId(categoryId)
}
