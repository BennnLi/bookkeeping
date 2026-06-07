package com.example.bookkeeping.data.repository

import com.example.bookkeeping.data.local.dao.TransactionDao
import com.example.bookkeeping.domain.model.CategoryTotal
import com.example.bookkeeping.domain.model.TransactionType
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 统计仓库
 */
@Singleton
class StatisticsRepository @Inject constructor(
    private val transactionDao: TransactionDao
) {
    /**
     * 获取分类汇总
     */
    suspend fun getCategoryTotals(startDate: LocalDate, endDate: LocalDate): List<CategoryTotal> {
        return transactionDao.getCategoryTotals(startDate.toEpochDay(), endDate.toEpochDay())
    }

    /**
     * 获取收入分类汇总
     */
    suspend fun getIncomeByCategory(startDate: LocalDate, endDate: LocalDate): List<CategoryTotal> {
        return transactionDao.getIncomeByCategory(startDate.toEpochDay(), endDate.toEpochDay())
    }

    /**
     * 获取支出分类汇总
     */
    suspend fun getExpenseByCategory(startDate: LocalDate, endDate: LocalDate): List<CategoryTotal> {
        return transactionDao.getExpenseByCategory(startDate.toEpochDay(), endDate.toEpochDay())
    }

    /**
     * 获取总收入
     */
    suspend fun getTotalIncome(startDate: LocalDate, endDate: LocalDate): Long {
        return transactionDao.getTotalByType(TransactionType.INCOME, startDate.toEpochDay(), endDate.toEpochDay()) ?: 0L
    }

    /**
     * 获取总支出
     */
    suspend fun getTotalExpense(startDate: LocalDate, endDate: LocalDate): Long {
        return transactionDao.getTotalByType(TransactionType.EXPENSE, startDate.toEpochDay(), endDate.toEpochDay()) ?: 0L
    }

    /**
     * 获取月度趋势数据
     */
    suspend fun getMonthlyTrend(months: Int = 6): List<Pair<String, Long>> {
        val result = mutableListOf<Pair<String, Long>>()
        val now = LocalDate.now()

        for (i in months - 1 downTo 0) {
            val date = now.minusMonths(i.toLong())
            val startDate = date.withDayOfMonth(1)
            val endDate = date.withDayOfMonth(date.lengthOfMonth())
            val expense = getTotalExpense(startDate, endDate)
            val monthLabel = "${date.monthValue}月"
            result.add(Pair(monthLabel, expense))
        }

        return result
    }
}
