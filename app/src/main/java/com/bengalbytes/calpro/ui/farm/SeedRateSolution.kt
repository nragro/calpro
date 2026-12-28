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
import com.bengalbytes.calpro.agro.SeedInput
import com.bengalbytes.calpro.agro.SeedRate
import java.math.RoundingMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeedRateSolution(
    onNavigateBack: () -> Unit
) {
    var plantsPerM2Input by remember { mutableStateOf("25") }
    var tkwGramsInput by remember { mutableStateOf("350") } // Thousand Seed Weight (g)
    var germinationPctInput by remember { mutableStateOf("90") }
    var purityPctInput by remember { mutableStateOf("98") }
    var fieldHectaresInput by remember { mutableStateOf("10") }

    val plantsPerM2 = plantsPerM2Input.toDoubleOrNull() ?: 0.0
    val tkw = tkwGramsInput.toDoubleOrNull() ?: 0.0
    val germ = (germinationPctInput.toDoubleOrNull() ?: 90.0) / 100.0
    val purity = (purityPctInput.toDoubleOrNull() ?: 98.0) / 100.0
    val fieldHa = fieldHectaresInput.toDoubleOrNull() ?: 1.0

    val kgPerHa = remember(plantsPerM2, tkw, germ, purity) {
        if (plantsPerM2 > 0 && tkw > 0 && germ > 0 && purity > 0) {
            try {
                SeedRate.kgPerHectare(SeedInput(plantsPerM2, tkw, germ, purity))
            } catch (e: Exception) { 0.0 }
        } else 0.0
    }

    val totalKg = SeedRate.totalKgToBuy(kgPerHa, fieldHa)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("How much seed do I buy?") },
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
                        value = plantsPerM2Input,
                        onValueChange = { plantsPerM2Input = it },
                        label = { Text("Target Plants / m²") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = tkwGramsInput,
                        onValueChange = { tkwGramsInput = it },
                        label = { Text("TKW (g / 1000 seeds)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = germinationPctInput,
                        onValueChange = { germinationPctInput = it },
                        label = { Text("Germination (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = purityPctInput,
                        onValueChange = { purityPctInput = it },
                        label = { Text("Purity (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = fieldHectaresInput,
                    onValueChange = { fieldHectaresInput = it },
                    label = { Text("Field Size (Hectares)") },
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
                        Text("Seed Sowing Rate: ${String.format("%.1f", kgPerHa)} kg / ha", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        Text("Total Seed to Buy: $totalKg kg", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Divider(Modifier.padding(vertical = 4.dp))
                        Text("Formula: Seed (kg/ha) = Plants/m² × 10,000 × (TKW ÷ 1,000,000) ÷ (Germination × Purity)", fontSize = 12.sp)
                        Text(
                            "Estimate. Check your seed packet and local agronomy advice.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
