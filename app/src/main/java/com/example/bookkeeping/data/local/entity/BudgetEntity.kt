package com.example.bookkeeping.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 预算实体
 */
@Entity(
    tableName = "budgets",
    indices = [
        Index(value = ["yearMonth", "categoryId"], unique = true)
    ]
)
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val yearMonth: String,           // "YYYY-MM" 格式
    val categoryId: Long?,           // null 表示总预算
    val amountLimit: Long,           // 预算金额 (最小货币单位)
    val currencyCode: String = "CNY", // 货币代码
    val createdAt: Long = System.currentTimeMillis()
)
