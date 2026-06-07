package com.example.bookkeeping.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.bookkeeping.data.local.entity.ExchangeRateEntity
import kotlinx.coroutines.flow.Flow

/**
 * 货币汇率 DAO
 */
@Dao
interface CurrencyDao {

    @Query("SELECT * FROM exchange_rates ORDER BY baseCurrency, targetCurrency")
    fun getAllExchangeRates(): Flow<List<ExchangeRateEntity>>

    @Query("SELECT * FROM exchange_rates WHERE baseCurrency = :baseCurrency")
    fun getExchangeRatesByBase(baseCurrency: String): Flow<List<ExchangeRateEntity>>

    @Query("""
        SELECT * FROM exchange_rates
        WHERE baseCurrency = :baseCurrency AND targetCurrency = :targetCurrency
        LIMIT 1
    """)
    suspend fun getExchangeRate(baseCurrency: String, targetCurrency: String): ExchangeRateEntity?

    @Query("""
        SELECT * FROM exchange_rates
        WHERE baseCurrency = :baseCurrency AND targetCurrency = :targetCurrency
        LIMIT 1
    """)
    fun getExchangeRateFlow(baseCurrency: String, targetCurrency: String): Flow<ExchangeRateEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRate(rate: ExchangeRateEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRates(rates: List<ExchangeRateEntity>)

    @Update
    suspend fun updateRate(rate: ExchangeRateEntity)

    @Query("DELETE FROM exchange_rates")
    suspend fun deleteAll()

    @Query("SELECT * FROM exchange_rates WHERE updatedAt < :timestamp")
    suspend fun getOutdatedRates(timestamp: Long): List<ExchangeRateEntity>
}
