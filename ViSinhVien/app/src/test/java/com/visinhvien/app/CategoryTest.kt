package com.visinhvien.app

import com.visinhvien.app.data.model.Category
import com.visinhvien.app.data.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryTest {

    @Test
    fun expenseCategories_matchSpecification() {
        val labels = Category.forType(TransactionType.EXPENSE).map { it.label }
        assertEquals(
            listOf("Ăn uống", "Đi lại", "Học tập", "Nhà trọ", "Giải trí", "Khác"),
            labels
        )
    }

    @Test
    fun incomeCategories_matchSpecification() {
        val labels = Category.forType(TransactionType.INCOME).map { it.label }
        assertEquals(
            listOf("Gia đình gửi", "Làm thêm", "Học bổng", "Khác"),
            labels
        )
    }

    @Test
    fun fromId_returnsMatchingCategoryOrFallback() {
        assertEquals(Category.FOOD, Category.fromId("food"))
        assertEquals(Category.SCHOLARSHIP, Category.fromId("scholarship"))
        assertEquals(Category.EXPENSE_OTHER, Category.fromId("unknown_id"))
    }
}
