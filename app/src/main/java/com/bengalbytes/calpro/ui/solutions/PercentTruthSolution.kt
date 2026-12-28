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
fun PercentTruthSolution(
    onNavigateBack: () -> Unit
) {
    var fromInput by remember { mutableStateOf("80.00") }
    var toInput by remember { mutableStateOf("100.00") }

    val fromVal = fromInput.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val toVal = toInput.toBigDecimalOrNull() ?: BigDecimal.ZERO

    val mc = MathContext.DECIMAL128
    val diff = toVal - fromVal
    val pctChange = if (fromVal != BigDecimal.ZERO) {
        (diff / fromVal * BigDecimal("100")).setScale(2, RoundingMode.HALF_UP)
    } else {
        BigDecimal.ZERO
    }

    val reverseDiff = fromVal - toVal
    val reversePctChange = if (toVal != BigDecimal.ZERO) {
        (reverseDiff / toVal * BigDecimal("100")).setScale(2, RoundingMode.HALF_UP)
    } else {
        BigDecimal.ZERO
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Did I get the percentage right?") },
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
                        value = fromInput,
                        onValueChange = { fromInput = it },
                        label = { Text("Original / From Value") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = toInput,
                        onValueChange = { toInput = it },
                        label = { Text("New / To Value") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val signStr = if (pctChange >= BigDecimal.ZERO) "+" else ""
                        Text("Change from $fromVal to $toVal:", fontSize = 16.sp)
                        Text("$signStr$pctChange%", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("Difference: $diff", fontSize = 14.sp)
                        Divider(Modifier.padding(vertical = 8.dp))
                        Text(
                            "Notice: A rise from $fromVal to $toVal is +$pctChange% of the starting base ($fromVal).\n" +
                                    "Going backwards from $toVal to $fromVal is a $reversePctChange% change of the new base ($toVal).",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
