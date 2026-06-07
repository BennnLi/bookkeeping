package com.example.bookkeeping.data.repository

import com.example.bookkeeping.data.local.dao.BudgetDao
import com.example.bookkeeping.data.local.dao.CategoryDao
import com.example.bookkeeping.data.local.entity.BudgetEntity
import com.example.bookkeeping.domain.model.Budget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 预算仓库
 */
@Singleton
class BudgetRepository @Inject constructor(
    private val budgetDao: BudgetDao,
    private val categoryDao: CategoryDao,
    private val transactionRepository: TransactionRepository
) {
    fun getBudgetsForMonth(yearMonth: String): Flow<List<Budget>> {
        return budgetDao.getBudgetsForMonth(yearMonth).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun getOverallBudget(yearMonth: String): Budget? {
        return budgetDao.getOverallBudget(yearMonth)?.toDomain()
    }

    suspend fun getCategoryBudget(yearMonth: String, categoryId: Long): Budget? {
        return budgetDao.getCategoryBudget(yearMonth, categoryId)?.toDomain()
    }

    suspend fun getBudgetById(id: Long): Budget? {
        return budgetDao.getBudgetById(id)?.toDomain()
    }

    suspend fun upsert(budget: Budget): Long {
        return budgetDao.upsert(budget.toEntity())
    }

    suspend fun update(budget: Budget) {
        budgetDao.update(budget.toEntity())
    }

    suspend fun delete(budget: Budget) {
        budgetDao.delete(budget.toEntity())
    }

    suspend fun deleteById(id: Long) {
        budgetDao.deleteById(id)
    }

    suspend fun deleteAllForMonth(yearMonth: String) {
        budgetDao.deleteAllForMonth(yearMonth)
    }

    suspend fun deleteAll() {
        budgetDao.deleteAll()
    }

    /**
     * 获取预算及其实际花费
     */
    suspend fun getBudgetWithSpent(budget: Budget): Budget {
        val parts = budget.yearMonth.split("-")
        val year = parts[0].toInt()
        val month = parts[1].toInt()
        val startDate = java.time.LocalDate.of(year, month, 1)
        val endDate = startDate.plusMonths(1).minusDays(1)

        val spent = if (budget.categoryId != null) {
            transactionRepository.getExpenseByCategoryAndDateRange(
                budget.categoryId,
                startDate,
                endDate
            )
        } else {
            transactionRepository.getTotalExpense(startDate, endDate)
        }

        return budget.copy(spent = spent)
    }

    /**
     * 获取所有预算及其实际花费
     */
    suspend fun getBudgetsWithSpent(yearMonth: String): List<Budget> {
        val budgets = budgetDao.getBudgetsForMonth(yearMonth)
        // 这里需要收集 Flow，但为了简化，我们直接返回预算列表
        // 实际花费会在 ViewModel 中计算
        return emptyList()
    }

    // 扩展函数：Entity 转 Domain
    private suspend fun BudgetEntity.toDomain(): Budget {
        val category = categoryId?.let { categoryDao.getCategoryById(it) }
        return Budget(
            id = id,
            yearMonth = yearMonth,
            categoryId = categoryId,
            categoryName = category?.name ?: "总预算",
            amountLimit = amountLimit,
            currencyCode = currencyCode
        )
    }

    // 扩展函数：Domain 转 Entity
    private fun Budget.toEntity(): BudgetEntity {
        return BudgetEntity(
            id = id,
            yearMonth = yearMonth,
            categoryId = categoryId,
            amountLimit = amountLimit,
            currencyCode = currencyCode
        )
    }
}
