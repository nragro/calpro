package com.bengalbytes.calpro.ui.farm

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.bengalbytes.calpro.agro.FarmMoney
import java.math.BigDecimal
import java.math.RoundingMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YieldAndMarginSolution(
    onNavigateBack: () -> Unit
) {
    var plantsPerHaInput by remember { mutableStateOf("70000") }
    var earsPerPlantInput by remember { mutableStateOf("1.0") }
    var kernelsPerEarInput by remember { mutableStateOf("500") }
    var gramsPerKernelInput by remember { mutableStateOf("0.3") }

    var cropPricePerKgInput by remember { mutableStateOf("0.25") }
    var costsPerHaInput by remember { mutableStateOf("1800") }

    val plantsPerHa = plantsPerHaInput.toDoubleOrNull() ?: 70000.0
    val earsPerPlant = earsPerPlantInput.toDoubleOrNull() ?: 1.0
    val kernelsPerEar = kernelsPerEarInput.toDoubleOrNull() ?: 500.0
    val gramsPerKernel = gramsPerKernelInput.toDoubleOrNull() ?: 0.3

    val yieldKg = remember(plantsPerHa, earsPerPlant, kernelsPerEar, gramsPerKernel) {
        FarmMoney.yieldKgPerHa(plantsPerHa, earsPerPlant, kernelsPerEar, gramsPerKernel)
    }

    val pricePerKg = cropPricePerKgInput.toBigDecimalOrNull() ?: BigDecimal("0.25")
    val costsPerHa = costsPerHaInput.toBigDecimalOrNull() ?: BigDecimal("1800")

    val grossMargin = remember(yieldKg, pricePerKg, costsPerHa) {
        FarmMoney.grossMarginPerHa(BigDecimal.valueOf(yieldKg), pricePerKg, costsPerHa)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Yield & Crop Gross Margin") },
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
                Text("Yield Parameters (Maize Example)", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = plantsPerHaInput,
                        onValueChange = { plantsPerHaInput = it },
                        label = { Text("Plants / ha") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = earsPerPlantInput,
                        onValueChange = { earsPerPlantInput = it },
                        label = { Text("Ears / Plant") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = kernelsPerEarInput,
                        onValueChange = { kernelsPerEarInput = it },
                        label = { Text("Kernels / Ear") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = gramsPerKernelInput,
                        onValueChange = { gramsPerKernelInput = it },
                        label = { Text("Weight (g/kernel)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Text("Financial Factors", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = cropPricePerKgInput,
                        onValueChange = { cropPricePerKgInput = it },
                        label = { Text("Crop Price / kg ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = costsPerHaInput,
                        onValueChange = { costsPerHaInput = it },
                        label = { Text("Input Costs / ha ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Estimated Yield: ${String.format("%.0f", yieldKg)} kg / ha (${String.format("%.2f", yieldKg / 1000.0)} tonnes/ha)", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text("Gross Margin: $${grossMargin.setScale(2, RoundingMode.HALF_UP)} / ha", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Divider(Modifier.padding(vertical = 4.dp))
                        Text("Formula: Yield = Plants × Ears × Kernels × Grams ÷ 1,000. Gross Margin = (Yield × Price) − Input Costs.", fontSize = 12.sp)
                        Text(
                            "Estimate. Yield varies with weather and field conditions.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
