package com.example.bookkeeping.data.remote.api

import com.example.bookkeeping.data.remote.dto.ExchangeRateResponse
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * 汇率 API 接口
 */
interface ExchangeRateApi {

    /**
     * 获取指定货币的汇率
     * 使用 ExchangeRate-API (https://www.exchangerate-api.com/)
     */
    @GET("v6/{apiKey}/latest/{baseCurrency}")
    suspend fun getExchangeRates(
        @Path("apiKey") apiKey: String,
        @Path("baseCurrency") baseCurrency: String
    ): ExchangeRateResponse
}
