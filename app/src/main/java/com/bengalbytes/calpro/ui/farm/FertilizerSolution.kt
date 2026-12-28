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
import com.bengalbytes.calpro.agro.FertilizerBlend
import com.bengalbytes.calpro.agro.Nutrient
import com.bengalbytes.calpro.agro.Product

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FertilizerSolution(
    onNavigateBack: () -> Unit
) {
    var nutrientInput by remember { mutableStateOf("100") } // kg of nutrient per ha
    var selectedNutrient by remember { mutableStateOf(Nutrient.N) }
    var selectedProduct by remember { mutableStateOf("Urea (46% N)") }
    var bagSizeInput by remember { mutableStateOf("50") }
    var fieldHectaresInput by remember { mutableStateOf("5") }

    val nutrientNeedKg = nutrientInput.toDoubleOrNull() ?: 0.0
    val bagSizeKg = bagSizeInput.toDoubleOrNull() ?: 50.0
    val fieldHa = fieldHectaresInput.toDoubleOrNull() ?: 1.0

    val product = when (selectedProduct) {
        "Urea (46% N)" -> Product("Urea", mapOf(Nutrient.N to 0.46))
        "DAP (18% N, 46% P2O5)" -> Product("DAP", mapOf(Nutrient.N to 0.18, Nutrient.P to 0.46 * FertilizerBlend.P2O5_TO_P))
        "MOP / Potash (60% K2O)" -> Product("MOP", mapOf(Nutrient.K to 0.60 * FertilizerBlend.K2O_TO_K))
        "NPK (15-15-15)" -> Product("NPK 15-15-15", mapOf(Nutrient.N to 0.15, Nutrient.P to 0.15 * FertilizerBlend.P2O5_TO_P, Nutrient.K to 0.15 * FertilizerBlend.K2O_TO_K))
        else -> Product("Urea", mapOf(Nutrient.N to 0.46))
    }

    val productKgPerHa = remember(nutrientNeedKg, product, selectedNutrient) {
        try {
            FertilizerBlend.productKgPerHa(nutrientNeedKg, product, selectedNutrient)
        } catch (e: Exception) { 0.0 }
    }

    val totalProductKg = productKgPerHa * fieldHa
    val bagsNeeded = FertilizerBlend.bagsNeeded(totalProductKg, bagSizeKg)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("How much fertilizer to order?") },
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
                Text("Target Nutrient", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(Nutrient.N to "Nitrogen (N)", Nutrient.P to "Phosphorus (P)", Nutrient.K to "Potassium (K)").forEach { (nut, label) ->
                        FilterChip(
                            selected = selectedNutrient == nut,
                            onClick = { selectedNutrient = nut },
                            label = { Text(label) }
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = nutrientInput,
                    onValueChange = { nutrientInput = it },
                    label = { Text("Nutrient Needed (kg / ha)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Text("Fertilizer Product", style = MaterialTheme.typography.titleMedium)
                listOf("Urea (46% N)", "DAP (18% N, 46% P2O5)", "MOP / Potash (60% K2O)", "NPK (15-15-15)").forEach { prodName ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedProduct == prodName,
                            onClick = { selectedProduct = prodName }
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(prodName, fontSize = 16.sp)
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fieldHectaresInput,
                        onValueChange = { fieldHectaresInput = it },
                        label = { Text("Field Area (ha)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bagSizeInput,
                        onValueChange = { bagSizeInput = it },
                        label = { Text("Bag Size (kg)") },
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
                        Text("Application Rate: ${String.format("%.1f", productKgPerHa)} kg ${product.name} / ha", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        Text("Total Product: ${String.format("%.1f", totalProductKg)} kg", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("Bags to Order: $bagsNeeded bags ($bagSizeKg kg each)", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Divider(Modifier.padding(vertical = 4.dp))
                        Text("Formula: Product (kg/ha) = Nutrient Needed ÷ Element Fraction. Bags rounded up to whole units.", fontSize = 12.sp)
                        Text(
                            "Estimate. The product label and soil test are the authority.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
