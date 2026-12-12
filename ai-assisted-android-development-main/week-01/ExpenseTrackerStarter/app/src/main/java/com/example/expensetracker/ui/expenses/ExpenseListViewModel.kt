package com.example.expensetracker.ui.expenses

import androidx.lifecycle.ViewModel
import com.example.expensetracker.data.Expense
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Holds the in-memory expense list shown by [ExpenseListScreen]. */
class ExpenseListViewModel : ViewModel() {

    private val _expenses = MutableStateFlow(
        listOf(
            Expense(id = 1, title = "Groceries", amount = 42.50),
            Expense(id = 2, title = "Bus ticket", amount = 2.75)
        )
    )
    val expenses: StateFlow<List<Expense>> = _expenses.asStateFlow()
}
