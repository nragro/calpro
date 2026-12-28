package com.bengalbytes.calpro.ui.farm

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.bengalbytes.calpro.agro.FieldArea

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FieldAreaSolution(
    onSaveField: (String, Double, String) -> Unit,
    onNavigateBack: () -> Unit
) {
    var fieldNameInput by remember { mutableStateOf("North Field") }
    var areaInput by remember { mutableStateOf("2.5") }
    var unitChoice by remember { mutableStateOf("Hectares") }
    var cropInput by remember { mutableStateOf("Maize / Corn") }

    val rawArea = areaInput.toDoubleOrNull() ?: 0.0
    val areaHectares = when (unitChoice) {
        "Hectares" -> rawArea
        "Acres" -> rawArea * 0.404686
        "Square Metres" -> rawArea / 10000.0
        else -> rawArea
    }
    val areaAcres = areaHectares * 2.47105
    val areaM2 = areaHectares * 10000.0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Field Area & Profile") },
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
                    value = fieldNameInput,
                    onValueChange = { fieldNameInput = it },
                    label = { Text("Field Name") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                OutlinedTextField(
                    value = cropInput,
                    onValueChange = { cropInput = it },
                    label = { Text("Crop Type") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = areaInput,
                        onValueChange = { areaInput = it },
                        label = { Text("Field Area") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Text("Unit", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Hectares", "Acres", "Square Metres").forEach { unit ->
                        FilterChip(
                            selected = unitChoice == unit,
                            onClick = { unitChoice = unit },
                            label = { Text(unit) }
                        )
                    }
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
                        Text("Area Equivalent:", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "${String.format("%.2f", areaHectares)} ha  |  ${String.format("%.2f", areaAcres)} acres  |  ${String.format("%.0f", areaM2)} m²",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Divider(Modifier.padding(vertical = 4.dp))
                        Text("Formula: Local flat projection or direct unit scale", fontSize = 12.sp)
                        Text(
                            "Note: GPS boundary or manual entry area estimate. Confirm boundary lines with farm records.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        if (fieldNameInput.isNotBlank() && areaHectares > 0) {
                            onSaveField(fieldNameInput, areaHectares, cropInput)
                            onNavigateBack()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Field Profile")
                }
            }
        }
    }
}
