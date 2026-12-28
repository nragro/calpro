package com.bengalbytes.calpro.ui.solutions

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bengalbytes.calpro.engine.Dimension
import com.bengalbytes.calpro.engine.UnitsRegistry
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

private data class ConverterGroup(
    val label: String,
    val dimension: Dimension,
    val units: List<String>
)

private val converterGroups = listOf(
    ConverterGroup("Length", Dimension.LENGTH, listOf("m", "km", "cm", "mm", "ft", "in", "yd", "mi")),
    ConverterGroup("Land / Area", Dimension.AREA, listOf("sqft", "decimal", "katha", "bigha", "acre", "ha", "m2", "sqyd")),
    ConverterGroup("Weight", Dimension.MASS, listOf("kg", "g", "ton", "quintal", "maund", "seer", "lb", "oz")),
    ConverterGroup("Volume", Dimension.VOLUME, listOf("l", "ml", "m3", "gal", "cup", "tbsp", "tsp")),
    ConverterGroup("Speed", Dimension.SPEED, listOf("kmh", "mph", "mps", "knot")),
    ConverterGroup("Time", Dimension.TIME, listOf("s", "min", "h", "day", "week", "month", "year")),
    ConverterGroup("Data", Dimension.DATA_SIZE, listOf("B", "KB", "MB", "GB", "TB")),
    ConverterGroup("Temperature", Dimension.TEMPERATURE, listOf("C", "F", "K"))
)

private fun formatConverted(value: BigDecimal): String {
    if (value.compareTo(BigDecimal.ZERO) == 0) return "0"
    val abs = value.abs()
    if (abs >= BigDecimal("1E+12") || abs < BigDecimal("1E-8")) {
        return value.round(MathContext(6)).stripTrailingZeros().toEngineeringString()
    }
    return value.setScale(6, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
}

private fun convert(value: BigDecimal, from: String, to: String): BigDecimal? {
    val fromUnit = UnitsRegistry.find(from) ?: return null
    val toUnit = UnitsRegistry.find(to) ?: return null
    if (fromUnit.dimension != toUnit.dimension) return null
    return try {
        fromUnit.convertTo(toUnit, value, MathContext.DECIMAL128)
    } catch (e: Exception) {
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitConverterSolution(
    onNavigateBack: () -> Unit
) {
    var groupIndex by remember { mutableIntStateOf(1) } // Defaults to land units.
    var input by remember { mutableStateOf("1") }
    var fromUnit by remember { mutableStateOf(converterGroups[1].units[3]) } // bigha
    var toUnit by remember { mutableStateOf(converterGroups[1].units[1]) } // decimal

    val group = converterGroups[groupIndex]
    val amount = input.replace(",", "").toBigDecimalOrNull()
    val converted = amount?.let { convert(it, fromUnit, toUnit) }
    val oneUnit = convert(BigDecimal.ONE, fromUnit, toUnit)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Convert any unit") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    converterGroups.forEachIndexed { index, converterGroup ->
                        FilterChip(
                            selected = groupIndex == index,
                            onClick = {
                                groupIndex = index
                                val units = converterGroups[index].units
                                fromUnit = units.firstOrNull() ?: fromUnit
                                toUnit = units.getOrNull(1) ?: units.firstOrNull() ?: toUnit
                            },
                            label = { Text(converterGroup.label) }
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("Value") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Text("From", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    group.units.forEach { unit ->
                        FilterChip(
                            selected = fromUnit == unit,
                            onClick = {
                                fromUnit = unit
                                if (toUnit == unit) {
                                    toUnit = group.units.first { it != unit }
                                }
                            },
                            label = { Text(unit) }
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    OutlinedButton(onClick = {
                        val previous = fromUnit
                        fromUnit = toUnit
                        toUnit = previous
                    }) {
                        Icon(
                            Icons.Default.SwapHoriz,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Swap")
                    }
                }
            }

            item {
                Text("To", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    group.units.forEach { unit ->
                        FilterChip(
                            selected = toUnit == unit,
                            onClick = {
                                toUnit = unit
                                if (fromUnit == unit) {
                                    fromUnit = group.units.first { it != unit }
                                }
                            },
                            label = { Text(unit) }
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (converted != null) formatConverted(converted) else "—",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = if (converted != null) "$input $fromUnit = $toUnit" else "Enter a number to convert",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        if (oneUnit != null) {
                            Text(
                                text = "1 $fromUnit = ${formatConverted(oneUnit)} $toUnit",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            if (group.dimension == Dimension.AREA) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                "Bangladesh land cheat sheet",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall
                            )
                            listOf(
                                "1 decimal (shotangsho) = 435.6 sq ft = 1/100 acre",
                                "1 katha = 720 sq ft = 16 chatak",
                                "1 bigha = 20 katha = 14,400 sq ft = 33.06 decimal",
                                "1 acre = 100 decimal = 3.025 bigha = 43,560 sq ft",
                                "Kani / gonda sizes differ by district — always confirm locally."
                            ).forEach { line ->
                                Text(
                                    text = "• $line",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Use katha for house plots (dags) and decimal or bigha for farm land " +
                                        "in official khatian papers.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    "Tip: the calculator understands the same units — try “3 bigha in katha”, " +
                            "“5 km in mi” or “15% of 200”.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
