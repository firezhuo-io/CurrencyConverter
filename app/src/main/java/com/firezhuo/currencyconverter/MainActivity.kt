package com.firezhuo.currencyconverter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.firezhuo.currencyconverter.ui.screen.CurrencyScreen
import com.firezhuo.currencyconverter.ui.theme.CurrencyConverterTheme
import com.firezhuo.currencyconverter.util.LocaleHelper
import com.firezhuo.currencyconverter.viewmodel.CurrencyViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Apply saved language preference
        LocaleHelper.applySavedLocale(this)

        enableEdgeToEdge()
        setContent {
            CurrencyConverterTheme {
                val viewModel = viewModel<CurrencyViewModel>()
                CurrencyScreen(viewModel = viewModel)
            }
        }
    }
}
