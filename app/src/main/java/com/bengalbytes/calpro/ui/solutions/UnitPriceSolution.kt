package com.bengalbytes.calpro.ui.solutions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.bengalbytes.calpro.design.BrandMint
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

data class ProductPack(val name: String, val priceStr: String, val quantityStr: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitPriceSolution(
    onNavigateBack: () -> Unit
) {
    var packs by remember {
        mutableStateOf(
            listOf(
                ProductPack("Option A", "4.50", "500"),
                ProductPack("Option B", "8.00", "1000"),
                ProductPack("Option C", "2.99", "300")
            )
        )
    }

    val unitPrices = remember(packs) {
        val mc = MathContext.DECIMAL128
        packs.map { pack ->
            val p = pack.priceStr.toBigDecimalOrNull() ?: BigDecimal.ZERO
            val q = pack.quantityStr.toBigDecimalOrNull() ?: BigDecimal.ZERO
            if (q > BigDecimal.ZERO) {
                // Price per 100 units
                (p / q * BigDecimal("100")).setScale(4, RoundingMode.HALF_UP)
            } else {
                BigDecimal.ZERO
            }
        }
    }

    val lowestIndex = remember(unitPrices) {
        val valid = unitPrices.mapIndexedNotNull { index, bd -> if (bd > BigDecimal.ZERO) index to bd else null }
        valid.minByOrNull { it.second }?.first ?: -1
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Which pack is cheaper?") },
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
                Text("Compare price per 100g / 100ml / piece", style = MaterialTheme.typography.titleMedium)
            }

            itemsIndexed(packs) { idx, pack ->
                val isBest = (idx == lowestIndex)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isBest) BrandMint.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(pack.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            if (isBest) {
                                Surface(
                                    color = BrandMint,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("BEST VALUE", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = pack.priceStr,
                                onValueChange = { newPrice ->
                                    val updated = packs.toMutableList()
                                    updated[idx] = pack.copy(priceStr = newPrice)
                                    packs = updated
                                },
                                label = { Text("Price ($)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = pack.quantityStr,
                                onValueChange = { newQty ->
                                    val updated = packs.toMutableList()
                                    updated[idx] = pack.copy(quantityStr = newQty)
                                    packs = updated
                                },
                                label = { Text("Qty (g/ml)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Unit Price: $${unitPrices[idx].setScale(2, RoundingMode.HALF_UP)} per 100 units", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
