package com.example.bookkeeping.presentation.transaction

import com.example.bookkeeping.domain.model.Transaction
import com.example.bookkeeping.domain.model.TransactionType

/**
 * 交易列表 UI 状态
 */
data class TransactionListUiState(
    val transactions: List<Transaction> = emptyList(),
    val searchQuery: String = "",
    val filterType: TransactionType? = null,
    val isLoading: Boolean = true
)
