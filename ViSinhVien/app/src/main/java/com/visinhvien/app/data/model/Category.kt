package com.visinhvien.app.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class Category(
    val id: String,
    val label: String,
    val type: TransactionType,
    val icon: ImageVector,
    val color: Color,
    val containerColor: Color
) {
    // Danh mục Chi
    FOOD(
        id = "food",
        label = "Ăn uống",
        type = TransactionType.EXPENSE,
        icon = Icons.Rounded.Restaurant,
        color = Color(0xFFEA580C),
        containerColor = Color(0xFFFFEDD5)
    ),
    TRANSPORT(
        id = "transport",
        label = "Đi lại",
        type = TransactionType.EXPENSE,
        icon = Icons.Rounded.DirectionsBus,
        color = Color(0xFF0284C7),
        containerColor = Color(0xFFE0F2FE)
    ),
    STUDY(
        id = "study",
        label = "Học tập",
        type = TransactionType.EXPENSE,
        icon = Icons.AutoMirrored.Rounded.MenuBook,
        color = Color(0xFF4F46E5),
        containerColor = Color(0xFFE0E7FF)
    ),
    RENT(
        id = "rent",
        label = "Nhà trọ",
        type = TransactionType.EXPENSE,
        icon = Icons.Rounded.Home,
        color = Color(0xFF0D9488),
        containerColor = Color(0xFFCCFBF1)
    ),
    ENTERTAINMENT(
        id = "entertainment",
        label = "Giải trí",
        type = TransactionType.EXPENSE,
        icon = Icons.Rounded.SportsEsports,
        color = Color(0xFF9333EA),
        containerColor = Color(0xFFF3E8FF)
    ),
    EXPENSE_OTHER(
        id = "expense_other",
        label = "Khác",
        type = TransactionType.EXPENSE,
        icon = Icons.Rounded.Category,
        color = Color(0xFF475569),
        containerColor = Color(0xFFE2E8F0)
    ),

    // Danh mục Thu
    FAMILY(
        id = "family",
        label = "Gia đình gửi",
        type = TransactionType.INCOME,
        icon = Icons.Rounded.FamilyRestroom,
        color = Color(0xFF15803D),
        containerColor = Color(0xFFDCFCE7)
    ),
    PART_TIME(
        id = "part_time",
        label = "Làm thêm",
        type = TransactionType.INCOME,
        icon = Icons.Rounded.Work,
        color = Color(0xFF059669),
        containerColor = Color(0xFFD1FAE5)
    ),
    SCHOLARSHIP(
        id = "scholarship",
        label = "Học bổng",
        type = TransactionType.INCOME,
        icon = Icons.Rounded.School,
        color = Color(0xFF0F766E),
        containerColor = Color(0xFFCCFBF1)
    ),
    INCOME_OTHER(
        id = "income_other",
        label = "Khác",
        type = TransactionType.INCOME,
        icon = Icons.Rounded.Savings,
        color = Color(0xFF4D7C0F),
        containerColor = Color(0xFFECFCCB)
    );

    companion object {
        val expenseCategories: List<Category>
            get() = entries.filter { it.type == TransactionType.EXPENSE }

        val incomeCategories: List<Category>
            get() = entries.filter { it.type == TransactionType.INCOME }

        fun forType(type: TransactionType): List<Category> =
            if (type == TransactionType.INCOME) incomeCategories else expenseCategories

        fun fromId(id: String): Category =
            entries.firstOrNull { it.id == id } ?: EXPENSE_OTHER
    }
}
