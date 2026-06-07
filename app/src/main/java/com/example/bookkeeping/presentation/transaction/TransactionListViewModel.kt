package com.example.bookkeeping.presentation.transaction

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
import javax.inject.Inject

/**
 * 交易列表 ViewModel
 */
@HiltViewModel
class TransactionListViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionListUiState())
    val uiState: StateFlow<TransactionListUiState> = _uiState.asStateFlow()

    init {
        loadTransactions()
    }

    private fun loadTransactions() {
        viewModelScope.launch {
            transactionRepository.getAllTransactions().collect { transactions ->
                _uiState.update { state ->
                    state.copy(
                        transactions = filterTransactions(transactions, state.searchQuery, state.filterType),
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            state.copy(searchQuery = query)
        }
        applyFilters()
    }

    fun onFilterTypeChange(type: TransactionType?) {
        _uiState.update { state ->
            state.copy(filterType = type)
        }
        applyFilters()
    }

    private fun applyFilters() {
        viewModelScope.launch {
            val state = _uiState.value
            transactionRepository.getAllTransactions().collect { transactions ->
                _uiState.update { currentState ->
                    currentState.copy(
                        transactions = filterTransactions(transactions, currentState.searchQuery, currentState.filterType)
                    )
                }
            }
        }
    }

    private fun filterTransactions(
        transactions: List<Transaction>,
        searchQuery: String,
        filterType: TransactionType?
    ): List<Transaction> {
        return transactions.filter { transaction ->
            val matchesSearch = searchQuery.isBlank() ||
                    transaction.note.contains(searchQuery, ignoreCase = true) ||
                    transaction.categoryName.contains(searchQuery, ignoreCase = true)

            val matchesType = filterType == null || transaction.type == filterType

            matchesSearch && matchesType
        }
    }
}
