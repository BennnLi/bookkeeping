package com.example.bookkeeping.presentation.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookkeeping.data.repository.TransactionRepository
import com.example.bookkeeping.domain.model.TransactionType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

/**
 * 统计页面 ViewModel
 */
@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatisticsUiState())
    val uiState: StateFlow<StatisticsUiState> = _uiState.asStateFlow()

    private var currentDate = LocalDate.now()

    init {
        updateMonth()
        loadStatistics()
    }

    private fun updateMonth() {
        val formatter = DateTimeFormatter.ofPattern("yyyy年MM月")
        _uiState.update { it.copy(currentMonth = currentDate.format(formatter)) }
    }

    private fun loadStatistics() {
        viewModelScope.launch {
            val startDate = currentDate.withDayOfMonth(1)
            val endDate = currentDate.withDayOfMonth(currentDate.lengthOfMonth())

            val income = transactionRepository.getTotalByType(
                TransactionType.INCOME,
                startDate,
                endDate
            )
            val expense = transactionRepository.getTotalByType(
                TransactionType.EXPENSE,
                startDate,
                endDate
            )
            val balance = income - expense

            _uiState.update { state ->
                state.copy(
                    totalIncome = formatAmount(income),
                    totalExpense = formatAmount(expense),
                    balance = formatAmount(balance),
                    isLoading = false
                )
            }
        }
    }

    fun onPreviousMonth() {
        currentDate = currentDate.minusMonths(1)
        updateMonth()
        loadStatistics()
    }

    fun onNextMonth() {
        currentDate = currentDate.plusMonths(1)
        updateMonth()
        loadStatistics()
    }

    private fun formatAmount(amount: Long): String {
        val yuan = amount / 100
        val fen = amount % 100
        return "¥$yuan.${fen.toString().padStart(2, '0')}"
    }
}
