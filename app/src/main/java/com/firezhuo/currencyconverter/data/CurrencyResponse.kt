package com.firezhuo.currencyconverter.data

import com.google.gson.annotations.SerializedName

data class CurrencyResponse(
    val amount: Double,
    val base: String,
    val date: String,
    val rates: Map<String, Double>
)
