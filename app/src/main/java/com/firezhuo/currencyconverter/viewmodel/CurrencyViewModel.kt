package com.firezhuo.currencyconverter.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.firezhuo.currencyconverter.data.CurrencyRepository
import com.firezhuo.currencyconverter.data.CurrencyResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

sealed interface CurrencyUiState {
    data object Loading : CurrencyUiState
    data class Success(val response: CurrencyResponse) : CurrencyUiState
    data class Error(val message: String) : CurrencyUiState
}

class CurrencyViewModel : ViewModel() {

    private val repository = CurrencyRepository()

    private val _uiState = MutableStateFlow<CurrencyUiState>(CurrencyUiState.Loading)
    val uiState: StateFlow<CurrencyUiState> = _uiState.asStateFlow()

    var baseAmount by mutableStateOf("100")
    var targetAmount by mutableStateOf("")
    var baseCurrency by mutableStateOf("USD")
    var targetCurrency by mutableStateOf("CNY")

    private var lastEdited: EditField = EditField.FROM

    private enum class EditField { FROM, TO }

    private val currentRate: Double
        get() {
            val state = _uiState.value
            return if (state is CurrencyUiState.Success)
                state.response.rates[targetCurrency] ?: 0.0
            else 0.0
        }

    init {
        fetchRates()
    }

    fun fetchRates() {
        _uiState.value = CurrencyUiState.Loading
        viewModelScope.launch {
            repository.getRates(base = baseCurrency)
                .onSuccess { response ->
                    _uiState.value = CurrencyUiState.Success(response)
                    // Recalculate the dependent field after getting new rates
                    recalculate()
                }
                .onFailure { throwable ->
                    _uiState.value = CurrencyUiState.Error(
                        throwable.localizedMessage ?: "Network error"
                    )
                }
        }
    }

    /**
     * Called when user types in the "From" (base) amount field.
     */
    fun updateAmount(amount: String) {
        if (amount.isEmpty()) {
            baseAmount = ""
            targetAmount = ""
            return
        }
        val regex = Regex("^\\d*\\.?\\d{0,2}$")
        if (regex.matches(amount)) {
            baseAmount = amount
            lastEdited = EditField.FROM
            recalculate()
        }
    }

    /**
     * Called when user types in the "To" (target) amount field.
     */
    fun updateTargetAmount(amount: String) {
        if (amount.isEmpty()) {
            baseAmount = ""
            targetAmount = ""
            return
        }
        val regex = Regex("^\\d*\\.?\\d{0,2}$")
        if (regex.matches(amount)) {
            targetAmount = amount
            lastEdited = EditField.TO
            recalculate()
        }
    }

    fun swapCurrencies() {
        val tempCurrency = baseCurrency
        baseCurrency = targetCurrency
        targetCurrency = tempCurrency

        // Also swap the amounts — what was the target becomes the base
        // Keep the numeric values but swap which is edited
        val tempAmount = targetAmount
        targetAmount = baseAmount
        baseAmount = tempAmount

        lastEdited = EditField.FROM
        fetchRates()
    }

    /**
     * Recalculate the dependent field based on which field was last edited.
     */
    private fun recalculate() {
        val rate = currentRate
        if (rate <= 0.0) return

        when (lastEdited) {
            EditField.FROM -> {
                val base = baseAmount.toDoubleOrNull() ?: 0.0
                targetAmount = formatAmount(base * rate)
            }
            EditField.TO -> {
                val target = targetAmount.toDoubleOrNull() ?: 0.0
                baseAmount = formatAmount(target / rate)
            }
        }
    }

    private fun formatAmount(value: Double): String {
        val format = NumberFormat.getNumberInstance(Locale.US)
        format.minimumFractionDigits = 2
        format.maximumFractionDigits = 2
        format.isGroupingUsed = false
        return format.format(value)
    }
}
