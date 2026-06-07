package com.example.bookkeeping.domain.model

import java.time.LocalDate

/**
 * 交易记录
 */
data class Transaction(
    val id: Long = 0,
    val amount: Long,                // 金额 (最小货币单位，如分)
    val type: TransactionType,
    val categoryId: Long?,
    val categoryName: String = "",   // 冗余字段，方便显示
    val categoryIcon: String = "",   // 冗余字段，方便显示
    val categoryColor: Long = 0,     // 冗余字段，方便显示
    val note: String = "",
    val date: LocalDate,
    val currencyCode: String = "CNY",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    /**
     * 格式化金额显示
     */
    fun formattedAmount(currency: Currency = Currencies.getByCode(currencyCode) ?: Currencies.CNY): String {
        val divisor = Math.pow(10.0, currency.decimalPlaces.toDouble()).toLong()
        val whole = amount / divisor
        val decimal = amount % divisor
        return if (currency.decimalPlaces == 0) {
            "${currency.symbol}$whole"
        } else {
            "${currency.symbol}$whole.${decimal.toString().padStart(currency.decimalPlaces, '0')}"
        }
    }

    /**
     * 获取带符号的金额 (收入为正，支出为负)
     */
    fun signedAmount(): Long = if (type == TransactionType.INCOME) amount else -amount
}

/**
 * 分类汇总
 */
data class CategoryTotal(
    val categoryId: Long?,
    val type: TransactionType,
    val total: Long
)
