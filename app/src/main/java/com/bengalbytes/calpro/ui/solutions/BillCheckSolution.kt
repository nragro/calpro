package com.bengalbytes.calpro.ui.solutions

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bengalbytes.calpro.design.BalanceStrip
import java.math.BigDecimal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillCheckSolution(
    onNavigateBack: () -> Unit
) {
    var itemsList by remember { mutableStateOf(listOf("12.50", "8.00", "24.00")) }
    var taxInput by remember { mutableStateOf("4.45") }
    var serviceInput by remember { mutableStateOf("5.00") }
    var discountInput by remember { mutableStateOf("0.00") }
    var printedTotalInput by remember { mutableStateOf("53.95") }

    val itemsSum = itemsList.fold(BigDecimal.ZERO) { acc, s -> acc + (s.toBigDecimalOrNull() ?: BigDecimal.ZERO) }
    val tax = taxInput.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val service = serviceInput.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val discount = discountInput.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val printedTotal = printedTotalInput.toBigDecimalOrNull() ?: BigDecimal.ZERO

    val calculatedTotal = itemsSum + tax + service - discount
    val diff = (calculatedTotal - printedTotal).abs()
    val isMatch = diff < BigDecimal("0.01")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Check a Bill") },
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
                BalanceStrip(
                    isBalanced = isMatch,
                    message = if (isMatch) "Bill totals match perfectly!" else "Discrepancy detected: Differs by $${diff.setScale(2)}"
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Bill Items", style = MaterialTheme.typography.titleMedium)
                    Button(onClick = { itemsList = itemsList + "0.00" }) {
                        Text("+ Add Item")
                    }
                }
            }

            itemsIndexed(itemsList) { idx, itemVal ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = itemVal,
                        onValueChange = { newVal ->
                            val updated = itemsList.toMutableList()
                            updated[idx] = newVal
                            itemsList = updated
                        },
                        label = { Text("Item ${idx + 1}") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        if (itemsList.size > 1) {
                            itemsList = itemsList.filterIndexed { i, _ -> i != idx }
                        }
                    }) {
                        Text("✕")
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = taxInput,
                        onValueChange = { taxInput = it },
                        label = { Text("Tax / VAT") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = serviceInput,
                        onValueChange = { serviceInput = it },
                        label = { Text("Service Charge") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = discountInput,
                    onValueChange = { discountInput = it },
                    label = { Text("Discount Amount") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = printedTotalInput,
                    onValueChange = { printedTotalInput = it },
                    label = { Text("Printed Receipt Total") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Items Subtotal: $$itemsSum", fontSize = 16.sp)
                        Text("Calculated Total: $$calculatedTotal", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Printed Total: $$printedTotal", fontSize = 18.sp)
                    }
                }
            }
        }
    }
}
