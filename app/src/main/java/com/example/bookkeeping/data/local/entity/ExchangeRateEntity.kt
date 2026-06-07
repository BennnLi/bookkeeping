package com.example.bookkeeping.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 汇率实体
 */
@Entity(
    tableName = "exchange_rates",
    indices = [
        Index(value = ["baseCurrency", "targetCurrency"], unique = true)
    ]
)
data class ExchangeRateEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val baseCurrency: String,        // 基准货币代码
    val targetCurrency: String,      // 目标货币代码
    val rate: Double,                // 汇率
    val updatedAt: Long = System.currentTimeMillis()
)
