package com.example.unipay.network

import retrofit2.http.GET
import retrofit2.http.Query

interface CurrencyService {
    @GET("latest")
    suspend fun getExchangeRates(
        @Query("base") base: String = "USD",
        @Query("symbols") symbols: String = "INR"
    ): CurrencyResponse
}

data class CurrencyResponse(
    val rates: Map<String, Double>,
    val base: String,
    val date: String
)
