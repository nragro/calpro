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
import com.bengalbytes.calpro.agro.Irrigation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IrrigationSolution(
    onNavigateBack: () -> Unit
) {
    var tMinInput by remember { mutableStateOf("20") }
    var tMaxInput by remember { mutableStateOf("32") }
    var raMjInput by remember { mutableStateOf("35") } // Extraterrestrial Radiation (MJ/m²/day)
    var cropKcInput by remember { mutableStateOf("1.1") } // Crop coefficient Kc
    var daysInput by remember { mutableStateOf("7") }
    var rainMmInput by remember { mutableStateOf("10") }
    var efficiencyInput by remember { mutableStateOf("80") } // Irrigation efficiency %

    val tMin = tMinInput.toDoubleOrNull() ?: 20.0
    val tMax = tMaxInput.toDoubleOrNull() ?: 32.0
    val raMj = raMjInput.toDoubleOrNull() ?: 35.0
    val kc = cropKcInput.toDoubleOrNull() ?: 1.1
    val days = daysInput.toIntOrNull() ?: 7
    val rainMm = rainMmInput.toDoubleOrNull() ?: 0.0
    val eff = (efficiencyInput.toDoubleOrNull() ?: 80.0) / 100.0

    val et0 = remember(tMin, tMax, raMj) {
        if (tMax >= tMin && raMj > 0) {
            try {
                Irrigation.et0Hargreaves(tMin, tMax, raMj)
            } catch (e: Exception) { 0.0 }
        } else 0.0
    }

    val grossM3PerHa = remember(et0, kc, days, rainMm, eff) {
        if (eff in 0.01..1.0) {
            try {
                Irrigation.grossM3PerHa(et0, kc, days, rainMm, eff)
            } catch (e: Exception) { 0.0 }
        } else 0.0
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crop Irrigation Need") },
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
                        value = tMinInput,
                        onValueChange = { tMinInput = it },
                        label = { Text("T Min (°C)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = tMaxInput,
                        onValueChange = { tMaxInput = it },
                        label = { Text("T Max (°C)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = raMjInput,
                        onValueChange = { raMjInput = it },
                        label = { Text("Solar Ra (MJ/m²/day)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = cropKcInput,
                        onValueChange = { cropKcInput = it },
                        label = { Text("Crop Kc") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = daysInput,
                        onValueChange = { daysInput = it },
                        label = { Text("Period (Days)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = rainMmInput,
                        onValueChange = { rainMmInput = it },
                        label = { Text("Rain (mm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = efficiencyInput,
                    onValueChange = { efficiencyInput = it },
                    label = { Text("Irrigation Efficiency (%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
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
                        Text("Reference Evapotranspiration (ET₀): ${String.format("%.2f", et0)} mm / day", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text("Gross Water Volume: ${String.format("%.1f", grossM3PerHa)} m³ / ha", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Divider(Modifier.padding(vertical = 4.dp))
                        Text("Formula: Hargreaves-Samani ET₀ = 0.0023 × (Ra / 2.45) × (Tmean + 17.8) × √(Tmax − Tmin). Gross Volume = Net mm × 10 ÷ Efficiency.", fontSize = 12.sp)
                        Text(
                            "Estimate. Confirm crop water requirements with local irrigation agronomy advice.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
