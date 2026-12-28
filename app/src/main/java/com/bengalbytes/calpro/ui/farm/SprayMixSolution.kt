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
import com.bengalbytes.calpro.agro.SprayMix

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SprayMixSolution(
    onNavigateBack: () -> Unit
) {
    var ratePerHaInput by remember { mutableStateOf("2.0") } // L or kg per ha
    var sprayVolumePerHaInput by remember { mutableStateOf("200") } // L/ha spray volume
    var tankLitresInput by remember { mutableStateOf("400") } // Tank size in L
    var fieldHectaresInput by remember { mutableStateOf("15") }

    val ratePerHa = ratePerHaInput.toDoubleOrNull() ?: 0.0
    val sprayVolPerHa = sprayVolumePerHaInput.toDoubleOrNull() ?: 200.0
    val tankLitres = tankLitresInput.toDoubleOrNull() ?: 400.0
    val fieldHa = fieldHectaresInput.toDoubleOrNull() ?: 1.0

    val productPerTank = remember(ratePerHa, sprayVolPerHa, tankLitres) {
        if (sprayVolPerHa > 0) {
            try {
                SprayMix.productPerTank(ratePerHa, sprayVolPerHa, tankLitres)
            } catch (e: Exception) { 0.0 }
        } else 0.0
    }

    val totalTanks = remember(fieldHa, sprayVolPerHa, tankLitres) {
        if (tankLitres > 0) {
            try {
                SprayMix.tanksRequired(fieldHa, sprayVolPerHa, tankLitres)
            } catch (e: Exception) { 0.0 }
        } else 0.0
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("How much product per spray tank?") },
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
                        value = ratePerHaInput,
                        onValueChange = { ratePerHaInput = it },
                        label = { Text("Product Rate (L or kg / ha)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = sprayVolumePerHaInput,
                        onValueChange = { sprayVolumePerHaInput = it },
                        label = { Text("Spray Vol (L / ha)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tankLitresInput,
                        onValueChange = { tankLitresInput = it },
                        label = { Text("Tank Size (L)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fieldHectaresInput,
                        onValueChange = { fieldHectaresInput = it },
                        label = { Text("Field Area (ha)") },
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
                        Text("Add to 1 Full Tank: ${String.format("%.2f", productPerTank)} L or kg", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("Tanks for Field: ${String.format("%.1f", totalTanks)} full tanks needed", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Divider(Modifier.padding(vertical = 4.dp))
                        Text("Formula: Product per Tank = Rate/ha × Tank Litres ÷ Spray Volume (L/ha)", fontSize = 12.sp)
                        Text(
                            "Estimate. Always read and follow product label safety and application instructions.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
