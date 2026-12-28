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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingsGoalSolution(
    onNavigateBack: () -> Unit
) {
    var targetInput by remember { mutableStateOf("20000") }
    var currentInput by remember { mutableStateOf("2000") }
    var yearsInput by remember { mutableStateOf("3") }
    var interestRateInput by remember { mutableStateOf("5.0") }

    val target = targetInput.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val current = currentInput.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val years = yearsInput.toIntOrNull() ?: 1
    val ratePct = interestRateInput.toDoubleOrNull() ?: 0.0

    val totalMonths = years * 12
    val r = ratePct / 100.0 / 12.0

    val monthlyNeeded = remember(target, current, totalMonths, r) {
        if (totalMonths <= 0 || target <= current) BigDecimal.ZERO
        else {
            val fvCurrent = current.toDouble() * (1 + r).pow(totalMonths)
            val remainingFv = target.toDouble() - fvCurrent
            val pmt = if (r > 0) {
                remainingFv * r / ((1 + r).pow(totalMonths) - 1)
            } else {
                remainingFv / totalMonths
            }
            BigDecimal(pmt.coerceAtLeast(0.0).toString()).setScale(2, RoundingMode.HALF_UP)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("How much do I need to save?") },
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
                        value = targetInput,
                        onValueChange = { targetInput = it },
                        label = { Text("Goal Target ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = currentInput,
                        onValueChange = { currentInput = it },
                        label = { Text("Saved Already ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = yearsInput,
                        onValueChange = { yearsInput = it },
                        label = { Text("Timeframe (Years)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = interestRateInput,
                        onValueChange = { interestRateInput = it },
                        label = { Text("Annual Return (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Monthly Contribution Needed:", fontSize = 16.sp)
                        Text("$$monthlyNeeded / month", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("For $totalMonths months to reach $$target", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
