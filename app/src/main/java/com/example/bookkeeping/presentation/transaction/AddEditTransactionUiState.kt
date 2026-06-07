package com.example.bookkeeping.presentation.transaction

import com.example.bookkeeping.domain.model.TransactionType
import java.time.LocalDate

/**
 * 添加/编辑交易 UI 状态
 */
data class AddEditTransactionUiState(
    val type: TransactionType = TransactionType.EXPENSE,
    val amount: String = "",
    val date: LocalDate = LocalDate.now(),
    val note: String = "",
    val categoryId: Long? = null,
    val currencyCode: String = "CNY",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false
)
