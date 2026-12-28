package com.bengalbytes.calpro.ui.solutions

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bengalbytes.calpro.currency.CurrencyData
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TravelPriceSolution(
    onNavigateBack: () -> Unit
) {
    var foreignPriceInput by remember { mutableStateOf("100.00") }
    var foreignCurrency by remember { mutableStateOf("EUR") }
    var homeCurrency by remember { mutableStateOf("USD") }
    var cardFeePercentInput by remember { mutableStateOf("2.5") }
    var markupPercentInput by remember { mutableStateOf("1.0") }

    val foreignPrice = foreignPriceInput.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val cardFeePct = cardFeePercentInput.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val markupPct = markupPercentInput.toBigDecimalOrNull() ?: BigDecimal.ZERO

    val mc = MathContext.DECIMAL128
    // Rates base USD
    val fromRate = BigDecimal(CurrencyData.defaultRatesUSD[foreignCurrency] ?: "1.0")
    val toRate = BigDecimal(CurrencyData.defaultRatesUSD[homeCurrency] ?: "1.0")

    val baseUsd = if (fromRate == BigDecimal.ZERO) foreignPrice else foreignPrice.divide(fromRate, mc)
    val baseHome = baseUsd * toRate
    val feeMultiplier = BigDecimal.ONE + (cardFeePct / BigDecimal("100")) + (markupPct / BigDecimal("100"))
    val totalHomePrice = baseHome * feeMultiplier

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("What will I actually pay abroad?") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = foreignPriceInput,
                        onValueChange = { foreignPriceInput = it },
                        label = { Text("Price Abroad") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = foreignCurrency,
                        onValueChange = { foreignCurrency = it.uppercase() },
                        label = { Text("Currency") },
                        modifier = Modifier.width(100.dp)
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = cardFeePercentInput,
                        onValueChange = { cardFeePercentInput = it },
                        label = { Text("Card Fee (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = markupPercentInput,
                        onValueChange = { markupPercentInput = it },
                        label = { Text("Bank Markup (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Base Conversion: $homeCurrency ${baseHome.setScale(2, RoundingMode.HALF_UP)}", fontSize = 16.sp)
                        Spacer(Modifier.height(4.dp))
                        Text("Actual Total Paid: $homeCurrency ${totalHomePrice.setScale(2, RoundingMode.HALF_UP)}", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            item {
                Text(
                    text = "Tip: Card-terminal currency conversion (DCC) offers at stores abroad are usually much costlier than paying in local currency.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
