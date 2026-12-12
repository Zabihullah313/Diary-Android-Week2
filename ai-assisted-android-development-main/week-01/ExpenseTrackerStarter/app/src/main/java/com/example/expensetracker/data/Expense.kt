package com.example.expensetracker.data

/** One recorded expense. The Week 1 starter keeps expenses in memory only. */
data class Expense(
    val id: Long,
    val title: String,
    val amount: Double
)
