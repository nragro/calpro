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
import com.bengalbytes.calpro.agro.GrowingDegreeDays

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GddSolution(
    onNavigateBack: () -> Unit
) {
    var tMinInput by remember { mutableStateOf("5.0") }
    var tMaxInput by remember { mutableStateOf("32.0") }
    var baseTempInput by remember { mutableStateOf("10.0") }
    var upperTempInput by remember { mutableStateOf("30.0") }

    val tMin = tMinInput.toDoubleOrNull() ?: 5.0
    val tMax = tMaxInput.toDoubleOrNull() ?: 32.0
    val baseTemp = baseTempInput.toDoubleOrNull() ?: 10.0
    val upperTemp = upperTempInput.toDoubleOrNull() ?: 30.0

    val dailyGdd = remember(tMin, tMax, baseTemp, upperTemp) {
        if (upperTemp > baseTemp) {
            try {
                GrowingDegreeDays.daily(tMin, tMax, baseTemp, upperTemp)
            } catch (e: Exception) { 0.0 }
        } else 0.0
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Growing Degree Days (GDD)") },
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
                        label = { Text("Min Temp (°C)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = tMaxInput,
                        onValueChange = { tMaxInput = it },
                        label = { Text("Max Temp (°C)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = baseTempInput,
                        onValueChange = { baseTempInput = it },
                        label = { Text("Base Temp (°C)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = upperTempInput,
                        onValueChange = { upperTempInput = it },
                        label = { Text("Upper Limit (°C)") },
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
                        Text("Daily Thermal Units:", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${String.format("%.1f", dailyGdd)} GDD", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Divider(Modifier.padding(vertical = 4.dp))
                        Text("Formula: GDD = ((Clamped Tmin + Clamped Tmax) ÷ 2) − Base Temp", fontSize = 12.sp)
                        Text(
                            "Estimate. Base and upper limits depend on crop variety.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
