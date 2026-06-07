package com.example.bookkeeping.data.local.database

import com.example.bookkeeping.data.local.entity.CategoryEntity
import com.example.bookkeeping.data.local.entity.ExchangeRateEntity
import com.example.bookkeeping.domain.model.PredefinedCategories
import com.example.bookkeeping.domain.model.TransactionType

/**
 * 预置数据
 */
object PredefinedData {

    /**
     * 获取预置分类实体列表
     */
    fun getPredefinedCategories(): List<CategoryEntity> {
        return PredefinedCategories.all.map { category ->
            CategoryEntity(
                id = category.id,
                name = category.name,
                icon = category.icon,
                color = category.color,
                type = category.type,
                isPredefined = category.isPredefined,
                sortOrder = category.sortOrder
            )
        }
    }

    /**
     * 获取预置汇率 (以 CNY 为基准)
     */
    fun getPredefinedExchangeRates(): List<ExchangeRateEntity> {
        val baseCurrency = "CNY"
        val rates = mapOf(
            "USD" to 0.14,   // 1 CNY = 0.14 USD
            "EUR" to 0.13,   // 1 CNY = 0.13 EUR
            "GBP" to 0.11,   // 1 CNY = 0.11 GBP
            "JPY" to 21.0,   // 1 CNY = 21 JPY
            "KRW" to 185.0,  // 1 CNY = 185 KRW
            "HKD" to 1.09,   // 1 CNY = 1.09 HKD
            "TWD" to 4.45,   // 1 CNY = 4.45 TWD
            "SGD" to 0.19,   // 1 CNY = 0.19 SGD
            "AUD" to 0.21,   // 1 CNY = 0.21 AUD
            "CAD" to 0.19    // 1 CNY = 0.19 CAD
        )

        val exchangeRates = mutableListOf<ExchangeRateEntity>()

        // 添加以 CNY 为基准的汇率
        rates.forEach { (target, rate) ->
            exchangeRates.add(
                ExchangeRateEntity(
                    baseCurrency = baseCurrency,
                    targetCurrency = target,
                    rate = rate
                )
            )
        }

        // 添加反向汇率
        rates.forEach { (target, rate) ->
            exchangeRates.add(
                ExchangeRateEntity(
                    baseCurrency = target,
                    targetCurrency = baseCurrency,
                    rate = 1.0 / rate
                )
            )
        }

        // 添加 CNY 到 CNY 的汇率 (1:1)
        exchangeRates.add(
            ExchangeRateEntity(
                baseCurrency = baseCurrency,
                targetCurrency = baseCurrency,
                rate = 1.0
            )
        )

        return exchangeRates
    }
}
