package com.example.bookkeeping.presentation.home

import com.example.bookkeeping.domain.model.Transaction

/**
 * 首页 UI 状态
 */
data class HomeUiState(
    val monthIncome: String = "¥0.00",
    val monthExpense: String = "¥0.00",
    val monthBalance: String = "¥0.00",
    val monthBudget: String = "¥0.00",
    val budgetProgress: Float = 0f,
    val recentTransactions: List<Transaction> = emptyList(),
    val isLoading: Boolean = true
)
