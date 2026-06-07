package com.example.bookkeeping.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookkeeping.data.repository.BudgetRepository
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
 * 首页 ViewModel
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val budgetRepository: BudgetRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val now = LocalDate.now()
            val startDate = now.withDayOfMonth(1)
            val endDate = now.withDayOfMonth(now.lengthOfMonth())
            val yearMonth = now.format(DateTimeFormatter.ofPattern("yyyy-MM"))

            // 加载月度汇总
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

            // 加载预算
            val overallBudget = budgetRepository.getOverallBudget(yearMonth)
            val budgetAmount = overallBudget?.amountLimit ?: 0L
            val budgetProgress = if (budgetAmount > 0) {
                expense.toFloat() / budgetAmount.toFloat()
            } else {
                0f
            }

            // 加载最近交易
            transactionRepository.getRecentTransactions(10).collect { transactions ->
                _uiState.update { state ->
                    state.copy(
                        monthIncome = formatAmount(income),
                        monthExpense = formatAmount(expense),
                        monthBalance = formatAmount(balance),
                        monthBudget = formatAmount(budgetAmount),
                        budgetProgress = budgetProgress,
                        recentTransactions = transactions,
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun formatAmount(amount: Long): String {
        val yuan = amount / 100
        val fen = amount % 100
        return "¥$yuan.${fen.toString().padStart(2, '0')}"
    }
}
