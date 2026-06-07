package com.example.bookkeeping.presentation.budget

import com.example.bookkeeping.domain.model.Budget

/**
 * 预算页面 UI 状态
 */
data class BudgetUiState(
    val currentMonth: String = "",
    val overallBudget: Budget? = null,
    val categoryBudgets: List<Budget> = emptyList(),
    val isLoading: Boolean = true
)
