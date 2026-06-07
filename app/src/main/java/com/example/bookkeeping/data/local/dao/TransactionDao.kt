package com.example.bookkeeping.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.bookkeeping.data.local.entity.TransactionEntity
import com.example.bookkeeping.domain.model.CategoryTotal
import com.example.bookkeeping.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow

/**
 * 交易记录 DAO
 */
@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions ORDER BY date DESC, createdAt DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Query("""
        SELECT * FROM transactions
        WHERE date >= :startEpochDay AND date <= :endEpochDay
        ORDER BY date DESC
    """)
    fun getTransactionsByDateRange(startEpochDay: Long, endEpochDay: Long): Flow<List<TransactionEntity>>

    @Query("""
        SELECT * FROM transactions
        WHERE note LIKE '%' || :query || '%'
        ORDER BY date DESC
    """)
    fun searchTransactions(query: String): Flow<List<TransactionEntity>>

    @Query("""
        SELECT * FROM transactions
        WHERE type = :type
        ORDER BY date DESC
    """)
    fun getTransactionsByType(type: TransactionType): Flow<List<TransactionEntity>>

    @Query("""
        SELECT * FROM transactions
        WHERE date >= :startEpochDay AND date <= :endEpochDay AND type = :type
        ORDER BY date DESC
    """)
    fun getTransactionsByDateRangeAndType(
        startEpochDay: Long,
        endEpochDay: Long,
        type: TransactionType
    ): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: Long): TransactionEntity?

    @Query("""
        SELECT * FROM transactions
        ORDER BY date DESC
        LIMIT :limit
    """)
    fun getRecentTransactions(limit: Int = 10): Flow<List<TransactionEntity>>

    // 聚合查询

    @Query("""
        SELECT categoryId, type, SUM(amount) as total
        FROM transactions
        WHERE date >= :startEpochDay AND date <= :endEpochDay
        GROUP BY categoryId, type
    """)
    suspend fun getCategoryTotals(startEpochDay: Long, endEpochDay: Long): List<CategoryTotal>

    @Query("""
        SELECT SUM(amount) FROM transactions
        WHERE type = :type AND date >= :startEpochDay AND date <= :endEpochDay
    """)
    suspend fun getTotalByType(type: TransactionType, startEpochDay: Long, endEpochDay: Long): Long?

    @Query("""
        SELECT categoryId, type, SUM(amount) as total FROM transactions
        WHERE type = 'EXPENSE' AND date >= :startEpochDay AND date <= :endEpochDay
        GROUP BY categoryId, type ORDER BY total DESC
    """)
    suspend fun getExpenseByCategory(startEpochDay: Long, endEpochDay: Long): List<CategoryTotal>

    @Query("""
        SELECT categoryId, type, SUM(amount) as total FROM transactions
        WHERE type = 'INCOME' AND date >= :startEpochDay AND date <= :endEpochDay
        GROUP BY categoryId, type ORDER BY total DESC
    """)
    suspend fun getIncomeByCategory(startEpochDay: Long, endEpochDay: Long): List<CategoryTotal>

    @Query("""
        SELECT SUM(amount) FROM transactions
        WHERE type = 'EXPENSE' AND categoryId = :categoryId AND date >= :startEpochDay AND date <= :endEpochDay
    """)
    suspend fun getExpenseByCategoryAndDateRange(
        categoryId: Long,
        startEpochDay: Long,
        endEpochDay: Long
    ): Long?

    @Query("""
        SELECT SUM(amount) FROM transactions
        WHERE type = 'EXPENSE' AND date >= :startEpochDay AND date <= :endEpochDay
    """)
    suspend fun getTotalExpense(startEpochDay: Long, endEpochDay: Long): Long?

    @Insert
    suspend fun insert(transaction: TransactionEntity): Long

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Delete
    suspend fun delete(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM transactions")
    suspend fun deleteAll()
}
