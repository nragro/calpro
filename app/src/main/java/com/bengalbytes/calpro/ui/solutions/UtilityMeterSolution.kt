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
import java.math.RoundingMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UtilityMeterSolution(
    onNavigateBack: () -> Unit
) {
    var previousReadingInput by remember { mutableStateOf("12400") }
    var currentReadingInput by remember { mutableStateOf("12850") }
    var tier1LimitInput by remember { mutableStateOf("200") }
    var tier1RateInput by remember { mutableStateOf("0.12") }
    var tier2RateInput by remember { mutableStateOf("0.18") }

    val prev = previousReadingInput.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val curr = currentReadingInput.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val unitsUsed = (curr - prev).max(BigDecimal.ZERO)

    val tier1Limit = tier1LimitInput.toBigDecimalOrNull() ?: BigDecimal("200")
    val tier1Rate = tier1RateInput.toBigDecimalOrNull() ?: BigDecimal("0.12")
    val tier2Rate = tier2RateInput.toBigDecimalOrNull() ?: BigDecimal("0.18")

    val tier1Units = unitsUsed.min(tier1Limit)
    val tier2Units = (unitsUsed - tier1Limit).max(BigDecimal.ZERO)

    val tier1Cost = tier1Units * tier1Rate
    val tier2Cost = tier2Units * tier2Rate
    val totalCost = tier1Cost + tier2Cost

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Is my utility bill too high?") },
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
                        value = previousReadingInput,
                        onValueChange = { previousReadingInput = it },
                        label = { Text("Previous Reading") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = currentReadingInput,
                        onValueChange = { currentReadingInput = it },
                        label = { Text("Current Reading") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Text("Tiered Rates", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tier1LimitInput,
                        onValueChange = { tier1LimitInput = it },
                        label = { Text("Tier 1 Limit (Units)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = tier1RateInput,
                        onValueChange = { tier1RateInput = it },
                        label = { Text("Tier 1 Rate ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = tier2RateInput,
                    onValueChange = { tier2RateInput = it },
                    label = { Text("Tier 2 Rate ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Total Units Used: $unitsUsed units", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Tier 1 ($tier1Units units @ $$tier1Rate): $${tier1Cost.setScale(2, RoundingMode.HALF_UP)}", fontSize = 14.sp)
                        if (tier2Units > BigDecimal.ZERO) {
                            Text("Tier 2 ($tier2Units units @ $$tier2Rate): $${tier2Cost.setScale(2, RoundingMode.HALF_UP)}", fontSize = 14.sp)
                        }
                        Divider(Modifier.padding(vertical = 4.dp))
                        Text("Estimated Total Cost: $${totalCost.setScale(2, RoundingMode.HALF_UP)}", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}
