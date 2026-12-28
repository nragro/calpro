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
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscountStackSolution(
    onNavigateBack: () -> Unit
) {
    var originalPriceInput by remember { mutableStateOf("100.00") }
    var discount1Input by remember { mutableStateOf("20") }
    var discount2Input by remember { mutableStateOf("10") }

    val origPrice = originalPriceInput.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val d1 = discount1Input.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val d2 = discount2Input.toBigDecimalOrNull() ?: BigDecimal.ZERO

    val mc = MathContext.DECIMAL128
    // Stacked sequential: Original * (1 - d1/100) * (1 - d2/100)
    val afterD1 = origPrice * (BigDecimal.ONE - d1 / BigDecimal("100"))
    val finalStackedPrice = afterD1 * (BigDecimal.ONE - d2 / BigDecimal("100"))
    val stackedSavings = origPrice - finalStackedPrice
    val effectiveStackedPct = if (origPrice > BigDecimal.ZERO) (stackedSavings / origPrice * BigDecimal("100")).setScale(1, RoundingMode.HALF_UP) else BigDecimal.ZERO

    // Combined flat (d1 + d2)%
    val combinedPct = d1 + d2
    val finalCombinedPrice = origPrice * (BigDecimal.ONE - combinedPct / BigDecimal("100"))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Did that discount really help?") },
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
                OutlinedTextField(
                    value = originalPriceInput,
                    onValueChange = { originalPriceInput = it },
                    label = { Text("Original Price ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = discount1Input,
                        onValueChange = { discount1Input = it },
                        label = { Text("1st Discount (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = discount2Input,
                        onValueChange = { discount2Input = it },
                        label = { Text("2nd Discount (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Sequential Stacked Price: $${finalStackedPrice.setScale(2, RoundingMode.HALF_UP)}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("Effective Total Savings: $effectiveStackedPct% ($${stackedSavings.setScale(2, RoundingMode.HALF_UP)})", fontSize = 14.sp)
                        Divider(Modifier.padding(vertical = 8.dp))
                        Text("If combined flat ($combinedPct%): $${finalCombinedPrice.setScale(2, RoundingMode.HALF_UP)}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
