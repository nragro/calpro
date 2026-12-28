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
import kotlin.math.pow

data class LoanCalculation(
    val monthlyPayment: BigDecimal,
    val totalPaid: BigDecimal,
    val totalInterest: BigDecimal
)

fun calculateLoan(amount: BigDecimal, annualRate: BigDecimal, months: Int): LoanCalculation {
    if (amount <= BigDecimal.ZERO || months <= 0) {
        return LoanCalculation(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)
    }
    val r = annualRate.toDouble() / 100.0 / 12.0
    val p = amount.toDouble()
    val n = months

    val monthly = if (r > 0) {
        p * (r * (1 + r).pow(n)) / ((1 + r).pow(n) - 1)
    } else {
        p / n
    }

    val monthlyDec = BigDecimal(monthly.toString()).setScale(2, RoundingMode.HALF_UP)
    val totalPaid = (monthlyDec * BigDecimal(months)).setScale(2, RoundingMode.HALF_UP)
    val totalInterest = (totalPaid - amount).max(BigDecimal.ZERO)

    return LoanCalculation(monthlyDec, totalPaid, totalInterest)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfferCompareSolution(
    onNavigateBack: () -> Unit
) {
    var amountInput by remember { mutableStateOf("25000") }
    var rateAInput by remember { mutableStateOf("6.5") }
    var monthsAInput by remember { mutableStateOf("60") }

    var rateBInput by remember { mutableStateOf("5.9") }
    var monthsBInput by remember { mutableStateOf("48") }

    val amount = amountInput.toBigDecimalOrNull() ?: BigDecimal.ZERO

    val calcA = calculateLoan(amount, rateAInput.toBigDecimalOrNull() ?: BigDecimal.ZERO, monthsAInput.toIntOrNull() ?: 0)
    val calcB = calculateLoan(amount, rateBInput.toBigDecimalOrNull() ?: BigDecimal.ZERO, monthsBInput.toIntOrNull() ?: 0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Which offer costs less overall?") },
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
                    value = amountInput,
                    onValueChange = { amountInput = it },
                    label = { Text("Loan Amount ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Card(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Offer A", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            OutlinedTextField(
                                value = rateAInput,
                                onValueChange = { rateAInput = it },
                                label = { Text("Rate (%)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                            OutlinedTextField(
                                value = monthsAInput,
                                onValueChange = { monthsAInput = it },
                                label = { Text("Term (Months)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                            Divider(Modifier.padding(vertical = 4.dp))
                            Text("Monthly: $${calcA.monthlyPayment}", fontWeight = FontWeight.Bold)
                            Text("Total Interest: $${calcA.totalInterest}")
                            Text("Total Paid: $${calcA.totalPaid}", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Card(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Offer B", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            OutlinedTextField(
                                value = rateBInput,
                                onValueChange = { rateBInput = it },
                                label = { Text("Rate (%)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                            OutlinedTextField(
                                value = monthsBInput,
                                onValueChange = { monthsBInput = it },
                                label = { Text("Term (Months)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                            Divider(Modifier.padding(vertical = 4.dp))
                            Text("Monthly: $${calcB.monthlyPayment}", fontWeight = FontWeight.Bold)
                            Text("Total Interest: $${calcB.totalInterest}")
                            Text("Total Paid: $${calcB.totalPaid}", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            item {
                val interestDiff = (calcA.totalInterest - calcB.totalInterest).abs()
                val winner = if (calcA.totalInterest < calcB.totalInterest) "Offer A" else "Offer B"
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("$winner saves $$interestDiff in total interest!", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}
