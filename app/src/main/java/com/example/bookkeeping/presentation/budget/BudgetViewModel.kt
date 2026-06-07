package com.example.bookkeeping.presentation.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookkeeping.data.repository.BudgetRepository
import com.example.bookkeeping.data.repository.TransactionRepository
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
 * 预算页面 ViewModel
 */
@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BudgetUiState())
    val uiState: StateFlow<BudgetUiState> = _uiState.asStateFlow()

    private val currentYearMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"))

    init {
        updateMonth()
        loadBudgets()
    }

    private fun updateMonth() {
        val formatter = DateTimeFormatter.ofPattern("yyyy年MM月")
        val month = LocalDate.now().format(formatter)
        _uiState.update { it.copy(currentMonth = month) }
    }

    private fun loadBudgets() {
        viewModelScope.launch {
            val startDate = LocalDate.now().withDayOfMonth(1)
            val endDate = LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth())

            // 加载总预算
            val overallBudget = budgetRepository.getOverallBudget(currentYearMonth)
            val overallSpent = transactionRepository.getTotalExpense(startDate, endDate)
            val overallBudgetWithSpent = overallBudget?.copy(spent = overallSpent)

            // 加载分类预算
            budgetRepository.getBudgetsForMonth(currentYearMonth).collect { budgets ->
                val categoryBudgetsWithSpent = budgets.map { budget ->
                    val spent = if (budget.categoryId != null) {
                        transactionRepository.getExpenseByCategoryAndDateRange(
                            budget.categoryId,
                            startDate,
                            endDate
                        )
                    } else {
                        0L
                    }
                    budget.copy(spent = spent)
                }

                _uiState.update { state ->
                    state.copy(
                        overallBudget = overallBudgetWithSpent,
                        categoryBudgets = categoryBudgetsWithSpent,
                        isLoading = false
                    )
                }
            }
        }
    }
}
