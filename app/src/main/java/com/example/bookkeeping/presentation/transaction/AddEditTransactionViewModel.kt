package com.example.bookkeeping.presentation.transaction

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookkeeping.data.repository.TransactionRepository
import com.example.bookkeeping.domain.model.Transaction
import com.example.bookkeeping.domain.model.TransactionType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/**
 * 添加/编辑交易 ViewModel
 */
@HiltViewModel
class AddEditTransactionViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val transactionId: Long? = savedStateHandle.get<Long>("transactionId")

    private val _uiState = MutableStateFlow(AddEditTransactionUiState())
    val uiState: StateFlow<AddEditTransactionUiState> = _uiState.asStateFlow()

    init {
        if (transactionId != null) {
            loadTransaction(transactionId)
        }
    }

    private fun loadTransaction(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val transaction = transactionRepository.getTransactionById(id)
            if (transaction != null) {
                _uiState.update { state ->
                    state.copy(
                        type = transaction.type,
                        amount = (transaction.amount / 100.0).toString(),
                        date = transaction.date,
                        note = transaction.note,
                        categoryId = transaction.categoryId,
                        currencyCode = transaction.currencyCode,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onTypeChange(type: TransactionType) {
        _uiState.update { it.copy(type = type) }
    }

    fun onAmountChange(amount: String) {
        // 只允许数字和小数点
        if (amount.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
            _uiState.update { it.copy(amount = amount) }
        }
    }

    fun onDateChange(date: LocalDate) {
        _uiState.update { it.copy(date = date) }
    }

    fun onNoteChange(note: String) {
        _uiState.update { it.copy(note = note) }
    }

    fun onCategoryChange(categoryId: Long?) {
        _uiState.update { it.copy(categoryId = categoryId) }
    }

    fun saveTransaction() {
        viewModelScope.launch {
            val state = _uiState.value
            val amountInCents = (state.amount.toDoubleOrNull() ?: 0.0).toLong() * 100

            if (amountInCents <= 0) return@launch

            _uiState.update { it.copy(isSaving = true) }

            val transaction = Transaction(
                id = transactionId ?: 0,
                amount = amountInCents,
                type = state.type,
                categoryId = state.categoryId,
                note = state.note,
                date = state.date,
                currencyCode = state.currencyCode
            )

            if (transactionId != null) {
                transactionRepository.update(transaction)
            } else {
                transactionRepository.insert(transaction)
            }

            _uiState.update { it.copy(isSaving = false) }
        }
    }
}
