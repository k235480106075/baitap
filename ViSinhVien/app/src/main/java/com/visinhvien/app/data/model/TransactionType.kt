package com.visinhvien.app.data.model

enum class TransactionType(val label: String) {
    INCOME("Thu"),
    EXPENSE("Chi");

    companion object {
        fun fromName(value: String): TransactionType =
            entries.firstOrNull { it.name == value } ?: EXPENSE
    }
}
