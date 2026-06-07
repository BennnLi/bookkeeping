package com.example.bookkeeping.data.repository

import com.example.bookkeeping.data.local.dao.CurrencyDao
import com.example.bookkeeping.data.local.entity.ExchangeRateEntity
import com.example.bookkeeping.domain.model.Currency
import com.example.bookkeeping.domain.model.Currencies
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 货币仓库
 */
@Singleton
class CurrencyRepository @Inject constructor(
    private val currencyDao: CurrencyDao
) {
    fun getAllExchangeRates(): Flow<List<ExchangeRateEntity>> {
        return currencyDao.getAllExchangeRates()
    }

    fun getExchangeRatesByBase(baseCurrency: String): Flow<List<ExchangeRateEntity>> {
        return currencyDao.getExchangeRatesByBase(baseCurrency)
    }

    suspend fun getExchangeRate(baseCurrency: String, targetCurrency: String): ExchangeRateEntity? {
        return currencyDao.getExchangeRate(baseCurrency, targetCurrency)
    }

    fun getExchangeRateFlow(baseCurrency: String, targetCurrency: String): Flow<ExchangeRateEntity?> {
        return currencyDao.getExchangeRateFlow(baseCurrency, targetCurrency)
    }

    suspend fun insertRate(rate: ExchangeRateEntity): Long {
        return currencyDao.insertRate(rate)
    }

    suspend fun insertRates(rates: List<ExchangeRateEntity>) {
        currencyDao.insertRates(rates)
    }

    suspend fun updateRate(rate: ExchangeRateEntity) {
        currencyDao.updateRate(rate)
    }

    suspend fun deleteAll() {
        currencyDao.deleteAll()
    }

    suspend fun getOutdatedRates(maxAgeMillis: Long = 24 * 60 * 60 * 1000): List<ExchangeRateEntity> {
        val threshold = System.currentTimeMillis() - maxAgeMillis
        return currencyDao.getOutdatedRates(threshold)
    }

    /**
     * 转换金额
     */
    suspend fun convertAmount(
        amount: Long,
        fromCurrency: String,
        toCurrency: String
    ): Long? {
        if (fromCurrency == toCurrency) return amount

        val rate = getExchangeRate(fromCurrency, toCurrency) ?: return null
        return (amount * rate.rate).toLong()
    }

    /**
     * 获取货币信息
     */
    fun getCurrencyByCode(code: String): Currency? {
        return Currencies.getByCode(code)
    }

    /**
     * 获取所有可用货币
     */
    fun getAllCurrencies(): List<Currency> {
        return Currencies.all
    }
}
