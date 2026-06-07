package com.example.bookkeeping.domain.model

/**
 * 货币信息
 */
data class Currency(
    val code: String,        // ISO 4217 货币代码 (如 "CNY", "USD")
    val name: String,        // 货币名称 (如 "人民币", "美元")
    val symbol: String,      // 货币符号 (如 "¥", "$")
    val decimalPlaces: Int = 2  // 小数位数
)

/**
 * 预置货币列表
 */
object Currencies {
    val CNY = Currency("CNY", "人民币", "¥", 2)
    val USD = Currency("USD", "美元", "$", 2)
    val EUR = Currency("EUR", "欧元", "€", 2)
    val GBP = Currency("GBP", "英镑", "£", 2)
    val JPY = Currency("JPY", "日元", "¥", 0)
    val KRW = Currency("KRW", "韩元", "₩", 0)
    val HKD = Currency("HKD", "港币", "HK$", 2)
    val TWD = Currency("TWD", "新台币", "NT$", 2)
    val SGD = Currency("SGD", "新加坡元", "S$", 2)
    val AUD = Currency("AUD", "澳元", "A$", 2)
    val CAD = Currency("CAD", "加元", "C$", 2)

    val all = listOf(CNY, USD, EUR, GBP, JPY, KRW, HKD, TWD, SGD, AUD, CAD)

    fun getByCode(code: String): Currency? = all.find { it.code == code }

    fun getDefault(): Currency = CNY
}
