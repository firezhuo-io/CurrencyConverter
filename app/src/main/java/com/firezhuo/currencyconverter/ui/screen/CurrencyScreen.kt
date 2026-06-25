package com.firezhuo.currencyconverter.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.firezhuo.currencyconverter.data.Currency
import com.firezhuo.currencyconverter.R
import com.firezhuo.currencyconverter.util.LocaleHelper
import com.firezhuo.currencyconverter.viewmodel.CurrencyUiState
import com.firezhuo.currencyconverter.viewmodel.CurrencyViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyScreen(viewModel: CurrencyViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.top_bar_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    // Language selector
                    var langExpanded by remember { mutableStateOf(false) }
                    Box {
                        IconButton(onClick = { langExpanded = true }) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = stringResource(R.string.language_selector),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        DropdownMenu(
                            expanded = langExpanded,
                            onDismissRequest = { langExpanded = false }
                        ) {
                            LocaleHelper.supportedLocales.forEach { (code, label) ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = label,
                                            fontWeight = if (LocaleHelper.getCurrentLanguage(context) == code)
                                                FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    onClick = {
                                        LocaleHelper.setLocale(context, code)
                                        // Recreate activity to apply language change
                                        (context as? android.app.Activity)?.recreate()
                                    }
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val state = uiState) {
                is CurrencyUiState.Loading -> {
                    LoadingContent()
                }
                is CurrencyUiState.Error -> {
                    ErrorContent(
                        message = state.message,
                        onRetry = { viewModel.fetchRates() }
                    )
                }
                is CurrencyUiState.Success -> {
                    CurrencyConverterContent(
                        viewModel = viewModel,
                        response = state.response
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.loading),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "⚠",
                    style = MaterialTheme.typography.displaySmall,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.error_retry_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                TextButton(onClick = onRetry) {
                    Text(stringResource(R.string.retry))
                }
            }
        }
    }
}

@Composable
private fun CurrencyConverterContent(
    viewModel: CurrencyViewModel,
    response: com.firezhuo.currencyconverter.data.CurrencyResponse
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Rate summary header
        RateSummaryHeader(
            baseCode = response.base,
            targetCode = viewModel.targetCurrency,
            rate = response.rates[viewModel.targetCurrency] ?: 0.0
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Main converter card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // FROM section
                SectionLabel(text = stringResource(R.string.from_label))
                CurrencyInputRow(
                    selectedCurrencyCode = viewModel.baseCurrency,
                    onCurrencySelected = { code ->
                        viewModel.baseCurrency = code
                        viewModel.fetchRates()
                    },
                    amountText = viewModel.baseAmount,
                    onAmountChange = { viewModel.updateAmount(it) },
                    isAmountEditable = true
                )

                // SWAP button
                SwapButton(onClick = { viewModel.swapCurrencies() })

                // TO section
                SectionLabel(text = stringResource(R.string.to_label))
                CurrencyInputRow(
                    selectedCurrencyCode = viewModel.targetCurrency,
                    onCurrencySelected = { code ->
                        viewModel.targetCurrency = code
                    },
                    amountText = viewModel.targetAmount,
                    onAmountChange = { viewModel.updateTargetAmount(it) },
                    isAmountEditable = true
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Last updated
        Text(
            text = stringResource(R.string.updated_label, response.date),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RateSummaryHeader(baseCode: String, targetCode: String, rate: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Text(
            text = stringResource(R.string.rate_summary, baseCode, formatRate(rate), targetCode),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CurrencyInputRow(
    selectedCurrencyCode: String,
    onCurrencySelected: (String) -> Unit,
    amountText: String,
    onAmountChange: (String) -> Unit,
    isAmountEditable: Boolean
) {
    val context = LocalContext.current
    var showPicker by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }

    val selectedCurrency = Currency.findByCode(selectedCurrencyCode)

    val filteredCurrencies = remember(searchText) {
        if (searchText.isEmpty()) Currency.allCurrencies
        else Currency.allCurrencies.filter { c ->
            c.code.contains(searchText.uppercase()) ||
                    context.getString(c.nameResId).contains(searchText, ignoreCase = true)
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Currency picker button
        Box(
            modifier = Modifier
                .width(150.dp)
                .clickable { showPicker = true }
        ) {
            OutlinedTextField(
                value = "${selectedCurrency?.flag ?: ""} $selectedCurrencyCode  ▾",
                onValueChange = {},
                readOnly = true,
                enabled = false,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                )
            )

            // Currency picker dialog
            if (showPicker) {
                androidx.compose.material3.AlertDialog(
                    onDismissRequest = {
                        showPicker = false
                        searchText = ""
                    },
                    title = {
                        Text(
                            text = stringResource(R.string.search_currency),
                            style = MaterialTheme.typography.titleMedium
                        )
                    },
                    text = {
                        Column {
                            OutlinedTextField(
                                value = searchText,
                                onValueChange = { searchText = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text(stringResource(R.string.search_currency)) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Search,
                                        contentDescription = null
                                    )
                                },
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(300.dp)
                            ) {
                                items(filteredCurrencies) { currency ->
                                    val name = context.getString(currency.nameResId)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                onCurrencySelected(currency.code)
                                                showPicker = false
                                                searchText = ""
                                            }
                                            .padding(horizontal = 8.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = currency.flag,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Column {
                                            Text(
                                                text = currency.code,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = name,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                if (filteredCurrencies.isEmpty()) {
                                    item {
                                        Text(
                                            text = stringResource(R.string.error_default),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {},
                    dismissButton = {
                        TextButton(onClick = {
                            showPicker = false
                            searchText = ""
                        }) {
                            Text(
                                text = stringResource(android.R.string.cancel),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                )
            }
        }

        // Amount field
        OutlinedTextField(
            value = amountText,
            onValueChange = onAmountChange,
            modifier = Modifier.weight(1f),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            readOnly = !isAmountEditable,
            label = {
                Text(
                    if (isAmountEditable) stringResource(R.string.amount_label)
                    else stringResource(R.string.converted_label)
                )
            },
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (!isAmountEditable) FontWeight.Bold else FontWeight.Normal,
                color = if (!isAmountEditable) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface
            ),
            enabled = isAmountEditable
        )
    }
}

@Composable
private fun SwapButton(onClick: () -> Unit) {
    var rotation by remember { mutableFloatStateOf(0f) }
    val animatedRotation by animateFloatAsState(
        targetValue = rotation,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "swapRotation"
    )

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        FilledIconButton(
            onClick = {
                rotation += 180f
                onClick()
            },
            modifier = Modifier
                .size(48.dp)
                .rotate(animatedRotation)
        ) {
            Icon(
                imageVector = Icons.Default.SwapVert,
                contentDescription = stringResource(R.string.swap_desc),
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

private fun formatRate(rate: Double): String {
    val format = NumberFormat.getNumberInstance(Locale.US)
    format.minimumFractionDigits = 4
    format.maximumFractionDigits = 4
    return format.format(rate)
}
