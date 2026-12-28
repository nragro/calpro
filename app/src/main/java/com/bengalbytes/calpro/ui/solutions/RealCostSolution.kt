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
fun RealCostSolution(
    onNavigateBack: () -> Unit
) {
    var priceInput by remember { mutableStateOf("15.00") }
    var selectedPeriod by remember { mutableStateOf("Monthly") }

    val periods = listOf("Daily", "Weekly", "Monthly", "Yearly")
    val price = priceInput.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val mc = MathContext.DECIMAL128

    val yearlyCost = when (selectedPeriod) {
        "Daily" -> price * BigDecimal("365")
        "Weekly" -> price * BigDecimal("52")
        "Monthly" -> price * BigDecimal("12")
        "Yearly" -> price
        else -> price
    }
    val monthlyCost = yearlyCost.divide(BigDecimal("12"), mc)
    val dailyCost = yearlyCost.divide(BigDecimal("365"), mc)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("What does it really cost?") },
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
                    value = priceInput,
                    onValueChange = { priceInput = it },
                    label = { Text("Price ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Text("Billing Period", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    periods.forEach { period ->
                        FilterChip(
                            selected = selectedPeriod == period,
                            onClick = { selectedPeriod = period },
                            label = { Text(period) }
                        )
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Per Day: $${dailyCost.setScale(2, RoundingMode.HALF_UP)}", fontSize = 18.sp)
                        Text("Per Month: $${monthlyCost.setScale(2, RoundingMode.HALF_UP)}", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        Text("Per Year: $${yearlyCost.setScale(2, RoundingMode.HALF_UP)}", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            item {
                Text(
                    text = "Estimate for financial planning purposes. Not formal tax or legal advice.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
