package com.example.bookkeeping.presentation.statistics

/**
 * 统计页面 UI 状态
 */
data class StatisticsUiState(
    val currentMonth: String = "",
    val totalIncome: String = "¥0.00",
    val totalExpense: String = "¥0.00",
    val balance: String = "¥0.00",
    val categoryBreakdown: List<CategoryBreakdown> = emptyList(),
    val monthlyTrend: List<TrendPoint> = emptyList(),
    val isLoading: Boolean = true
)

/**
 * 分类明细
 */
data class CategoryBreakdown(
    val categoryId: Long?,
    val categoryName: String,
    val categoryColor: Long,
    val amount: Long,
    val percentage: Float
)

/**
 * 趋势点
 */
data class TrendPoint(
    val label: String,
    val value: Long
)
