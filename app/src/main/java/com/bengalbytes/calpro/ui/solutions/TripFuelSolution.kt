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
fun TripFuelSolution(
    onNavigateBack: () -> Unit
) {
    var distanceInput by remember { mutableStateOf("450") }
    var efficiencyInput by remember { mutableStateOf("7.5") }
    var fuelPriceInput by remember { mutableStateOf("1.65") }

    val distance = distanceInput.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val efficiency = efficiencyInput.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val fuelPrice = fuelPriceInput.toBigDecimalOrNull() ?: BigDecimal.ZERO

    val mc = MathContext.DECIMAL128
    val totalFuelLitres = (distance * efficiency).divide(BigDecimal("100"), mc)
    val totalCost = totalFuelLitres * fuelPrice

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("What will this trip's fuel cost?") },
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
                    value = distanceInput,
                    onValueChange = { distanceInput = it },
                    label = { Text("Distance (km or miles)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = efficiencyInput,
                    onValueChange = { efficiencyInput = it },
                    label = { Text("Fuel Consumption (L/100km or MPG)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = fuelPriceInput,
                    onValueChange = { fuelPriceInput = it },
                    label = { Text("Fuel Price per L / Gal ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Total Fuel Needed: ${totalFuelLitres.setScale(2, RoundingMode.HALF_UP)} L/Gal", fontSize = 16.sp)
                        Text("Estimated Trip Cost: $${totalCost.setScale(2, RoundingMode.HALF_UP)}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}
