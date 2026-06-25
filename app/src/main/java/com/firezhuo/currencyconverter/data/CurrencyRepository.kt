package com.firezhuo.currencyconverter.data

class CurrencyRepository {

    private val apiService = RetrofitClient.apiService

    suspend fun getRates(base: String): Result<CurrencyResponse> {
        return runCatching {
            apiService.getRates(base)
        }
    }
}
