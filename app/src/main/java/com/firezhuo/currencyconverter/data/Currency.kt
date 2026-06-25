package com.firezhuo.currencyconverter.data

import com.firezhuo.currencyconverter.R

data class Currency(
    val code: String,
    val flag: String,
    val nameResId: Int
) {
    companion object {
        val allCurrencies: List<Currency> = listOf(
            Currency("AUD", "🇦🇺", R.string.currency_aud),
            Currency("BGN", "🇧🇬", R.string.currency_bgn),
            Currency("BRL", "🇧🇷", R.string.currency_brl),
            Currency("CAD", "🇨🇦", R.string.currency_cad),
            Currency("CHF", "🇨🇭", R.string.currency_chf),
            Currency("CNY", "🇨🇳", R.string.currency_cny),
            Currency("CZK", "🇨🇿", R.string.currency_czk),
            Currency("DKK", "🇩🇰", R.string.currency_dkk),
            Currency("EUR", "🇪🇺", R.string.currency_eur),
            Currency("GBP", "🇬🇧", R.string.currency_gbp),
            Currency("HKD", "🇭🇰", R.string.currency_hkd),
            Currency("HUF", "🇭🇺", R.string.currency_huf),
            Currency("IDR", "🇮🇩", R.string.currency_idr),
            Currency("ILS", "🇮🇱", R.string.currency_ils),
            Currency("INR", "🇮🇳", R.string.currency_inr),
            Currency("ISK", "🇮🇸", R.string.currency_isk),
            Currency("JPY", "🇯🇵", R.string.currency_jpy),
            Currency("KRW", "🇰🇷", R.string.currency_krw),
            Currency("MXN", "🇲🇽", R.string.currency_mxn),
            Currency("MYR", "🇲🇾", R.string.currency_myr),
            Currency("NOK", "🇳🇴", R.string.currency_nok),
            Currency("NZD", "🇳🇿", R.string.currency_nzd),
            Currency("PHP", "🇵🇭", R.string.currency_php),
            Currency("PLN", "🇵🇱", R.string.currency_pln),
            Currency("RON", "🇷🇴", R.string.currency_ron),
            Currency("SEK", "🇸🇪", R.string.currency_sek),
            Currency("SGD", "🇸🇬", R.string.currency_sgd),
            Currency("THB", "🇹🇭", R.string.currency_thb),
            Currency("TRY", "🇹🇷", R.string.currency_try),
            Currency("USD", "🇺🇸", R.string.currency_usd),
            Currency("ZAR", "🇿🇦", R.string.currency_zar),
        )

        fun findByCode(code: String): Currency? = allCurrencies.find { it.code == code }
    }
}
