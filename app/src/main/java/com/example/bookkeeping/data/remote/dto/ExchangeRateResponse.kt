package com.example.bookkeeping.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 汇率 API 响应
 */
@Serializable
data class ExchangeRateResponse(
    @SerialName("result")
    val result: String,

    @SerialName("base_code")
    val baseCode: String,

    @SerialName("conversion_rates")
    val conversionRates: Map<String, Double>
)
