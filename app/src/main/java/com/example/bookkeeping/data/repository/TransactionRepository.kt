package com.example.bookkeeping.data.repository

import com.example.bookkeeping.data.local.dao.CategoryDao
import com.example.bookkeeping.data.local.dao.TransactionDao
import com.example.bookkeeping.data.local.entity.TransactionEntity
import com.example.bookkeeping.domain.model.CategoryTotal
import com.example.bookkeeping.domain.model.Transaction
import com.example.bookkeeping.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 交易记录仓库
 */
@Singleton
class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao
) {
    fun getAllTransactions(): Flow<List<Transaction>> {
        return transactionDao.getAllTransactions().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun getTransactionsByDateRange(startDate: LocalDate, endDate: LocalDate): Flow<List<Transaction>> {
        return transactionDao.getTransactionsByDateRange(
            startDate.toEpochDay(),
            endDate.toEpochDay()
        ).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun getTransactionsByMonth(yearMonth: String): Flow<List<Transaction>> {
        val parts = yearMonth.split("-")
        val year = parts[0].toInt()
        val month = parts[1].toInt()
        val startDate = LocalDate.of(year, month, 1)
        val endDate = startDate.plusMonths(1).minusDays(1)
        return getTransactionsByDateRange(startDate, endDate)
    }

    fun searchTransactions(query: String): Flow<List<Transaction>> {
        return transactionDao.searchTransactions(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun getTransactionsByType(type: TransactionType): Flow<List<Transaction>> {
        return transactionDao.getTransactionsByType(type).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun getRecentTransactions(limit: Int = 10): Flow<List<Transaction>> {
        return transactionDao.getRecentTransactions(limit).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun getTransactionById(id: Long): Transaction? {
        return transactionDao.getTransactionById(id)?.toDomain()
    }

    suspend fun insert(transaction: Transaction): Long {
        return transactionDao.insert(transaction.toEntity())
    }

    suspend fun update(transaction: Transaction) {
        transactionDao.update(transaction.toEntity())
    }

    suspend fun delete(transaction: Transaction) {
        transactionDao.delete(transaction.toEntity())
    }

    suspend fun deleteById(id: Long) {
        transactionDao.deleteById(id)
    }

    suspend fun deleteAll() {
        transactionDao.deleteAll()
    }

    // 聚合查询

    suspend fun getCategoryTotals(startDate: LocalDate, endDate: LocalDate): List<CategoryTotal> {
        return transactionDao.getCategoryTotals(startDate.toEpochDay(), endDate.toEpochDay())
    }

    suspend fun getTotalByType(type: TransactionType, startDate: LocalDate, endDate: LocalDate): Long {
        return transactionDao.getTotalByType(type, startDate.toEpochDay(), endDate.toEpochDay()) ?: 0L
    }

    suspend fun getExpenseByCategory(startDate: LocalDate, endDate: LocalDate): List<CategoryTotal> {
        return transactionDao.getExpenseByCategory(startDate.toEpochDay(), endDate.toEpochDay())
    }

    suspend fun getIncomeByCategory(startDate: LocalDate, endDate: LocalDate): List<CategoryTotal> {
        return transactionDao.getIncomeByCategory(startDate.toEpochDay(), endDate.toEpochDay())
    }

    suspend fun getExpenseByCategoryAndDateRange(
        categoryId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): Long {
        return transactionDao.getExpenseByCategoryAndDateRange(
            categoryId,
            startDate.toEpochDay(),
            endDate.toEpochDay()
        ) ?: 0L
    }

    suspend fun getTotalExpense(startDate: LocalDate, endDate: LocalDate): Long {
        return transactionDao.getTotalExpense(startDate.toEpochDay(), endDate.toEpochDay()) ?: 0L
    }

    // 扩展函数：Entity 转 Domain
    private suspend fun TransactionEntity.toDomain(): Transaction {
        val category = categoryId?.let { categoryDao.getCategoryById(it) }
        return Transaction(
            id = id,
            amount = amount,
            type = type,
            categoryId = categoryId,
            categoryName = category?.name ?: "",
            categoryIcon = category?.icon ?: "",
            categoryColor = category?.color ?: 0,
            note = note,
            date = LocalDate.ofEpochDay(date),
            currencyCode = currencyCode,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    // 扩展函数：Domain 转 Entity
    private fun Transaction.toEntity(): TransactionEntity {
        return TransactionEntity(
            id = id,
            amount = amount,
            type = type,
            categoryId = categoryId,
            note = note,
            date = date.toEpochDay(),
            currencyCode = currencyCode,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}
