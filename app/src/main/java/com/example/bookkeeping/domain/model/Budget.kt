package com.example.bookkeeping.domain.model

/**
 * 预算
 */
data class Budget(
    val id: Long = 0,
    val yearMonth: String,           // "YYYY-MM" 格式
    val categoryId: Long?,           // null 表示总预算
    val categoryName: String = "",   // 冗余字段，方便显示
    val amountLimit: Long,           // 预算金额 (最小货币单位)
    val spent: Long = 0,             // 已花费金额
    val currencyCode: String = "CNY"
) {
    /**
     * 剩余预算
     */
    fun remaining(): Long = amountLimit - spent

    /**
     * 预算进度 (0.0 - 1.0+)
     */
    fun progress(): Float = if (amountLimit > 0) spent.toFloat() / amountLimit.toFloat() else 0f

    /**
     * 是否超支
     */
    fun isOverBudget(): Boolean = spent > amountLimit

    /**
     * 预算状态颜色
     */
    fun statusColor(): BudgetStatus = when {
        progress() < 0.7f -> BudgetStatus.GOOD
        progress() < 0.9f -> BudgetStatus.WARNING
        else -> BudgetStatus.DANGER
    }

    /**
     * 格式化金额显示
     */
    fun formattedLimit(currency: Currency = Currencies.getByCode(currencyCode) ?: Currencies.CNY): String {
        val divisor = Math.pow(10.0, currency.decimalPlaces.toDouble()).toLong()
        val whole = amountLimit / divisor
        val decimal = amountLimit % divisor
        return if (currency.decimalPlaces == 0) {
            "${currency.symbol}$whole"
        } else {
            "${currency.symbol}$whole.${decimal.toString().padStart(currency.decimalPlaces, '0')}"
        }
    }

    fun formattedSpent(currency: Currency = Currencies.getByCode(currencyCode) ?: Currencies.CNY): String {
        val divisor = Math.pow(10.0, currency.decimalPlaces.toDouble()).toLong()
        val whole = spent / divisor
        val decimal = spent % divisor
        return if (currency.decimalPlaces == 0) {
            "${currency.symbol}$whole"
        } else {
            "${currency.symbol}$whole.${decimal.toString().padStart(currency.decimalPlaces, '0')}"
        }
    }
}

/**
 * 预算状态
 */
enum class BudgetStatus {
    GOOD,     // 绿色 (< 70%)
    WARNING,  // 黄色 (70% - 90%)
    DANGER    // 红色 (> 90%)
}
