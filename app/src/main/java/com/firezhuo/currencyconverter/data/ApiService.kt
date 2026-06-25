package com.firezhuo.currencyconverter.data

import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {

    @GET("latest")
    suspend fun getRates(
        @Query("from") base: String
    ): CurrencyResponse
}
