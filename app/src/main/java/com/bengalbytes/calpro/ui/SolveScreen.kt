package com.bengalbytes.calpro.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class SolutionTile(
    val id: String,
    val question: String,
    val subtitle: String,
    val category: String,
    val icon: String,
    val route: String
)

object SolutionRegistry {
    val tiles = listOf(
        SolutionTile("split", "Split a bill?", "Tax, tip & guest shares", "Money & Bills", "💰", "solve_split"),
        SolutionTile("check_bill", "Check a bill?", "Verify sum, tax & total", "Money & Bills", "🧾", "solve_check_bill"),
        SolutionTile("real_cost", "What does it really cost?", "Daily, monthly & yearly cost", "Money & Bills", "📊", "solve_real_cost"),
        SolutionTile("offer_compare", "Which offer costs less?", "Side-by-side loan compare", "Money & Bills", "🏦", "solve_offer_compare"),

        SolutionTile("unit_price", "Which pack is cheaper?", "Price per 100g / 100ml / piece", "Shopping & Deals", "🛍️", "solve_unit_price"),
        SolutionTile("travel_price", "What will I pay abroad?", "Foreign currency + card fees", "Shopping & Deals", "✈️", "solve_travel_price"),
        SolutionTile("discount_stack", "Did discount really help?", "Sequential vs flat discounts", "Shopping & Deals", "🏷️", "solve_discount_stack"),

        SolutionTile("utility_meter", "Utility bill too high?", "Tiered rate consumption math", "Utilities & Fuel", "⚡", "solve_utility_meter"),
        SolutionTile("trip_fuel", "What will fuel cost?", "Distance, efficiency & price", "Utilities & Fuel", "⛽", "solve_trip_fuel"),
        SolutionTile("units", "Convert any unit?", "Length, weight, land (katha/bigha) & more", "Utilities & Fuel", "📐", "solve_units"),

        SolutionTile("working_days", "How many working days?", "Skips weekends & holidays", "Dates & Math", "📅", "solve_working_days"),
        SolutionTile("savings_goal", "How much to save?", "Target savings & compound returns", "Dates & Math", "📈", "solve_savings_goal"),
        SolutionTile("percent_truth", "Percentage right?", "Base-aware % increase / decrease", "Dates & Math", "🧮", "solve_percent_truth"),

        // 🌾 Cal Pro Farm & Agriculture Tools
        SolutionTile("farm_field_area", "How big is this field?", "Field profile & area calculation", "🌾 Farm & Agriculture", "🌱", "solve_farm_field_area"),
        SolutionTile("farm_seed_rate", "How much seed do I buy?", "Plants/m², TKW, germination & purity", "🌾 Farm & Agriculture", "🌾", "solve_farm_seed_rate"),
        SolutionTile("farm_fertilizer", "How much fertilizer to order?", "Nutrient needs, products & bags to buy", "🌾 Farm & Agriculture", "🧪", "solve_farm_fertilizer"),
        SolutionTile("farm_spray", "How much product per tank?", "Rate/ha scaled to spray tank size", "🌾 Farm & Agriculture", "🚜", "solve_farm_spray"),
        SolutionTile("farm_irrigation", "How much water this period?", "Reference ET₀ & gross water volume", "🌾 Farm & Agriculture", "💧", "solve_farm_irrigation"),
        SolutionTile("farm_gdd", "How far along is the crop?", "Daily thermal growing degree days", "🌾 Farm & Agriculture", "☀️", "solve_farm_gdd"),
        SolutionTile("farm_safe_harvest", "When can I harvest after spraying?", "Pre-harvest interval safe date", "🌾 Farm & Agriculture", "🛡️", "solve_farm_safe_harvest"),
        SolutionTile("farm_yield_margin", "What could this field produce?", "Yield estimate, bin capacity & margin", "🌾 Farm & Agriculture", "📈", "solve_farm_yield_margin"),
        SolutionTile("farm_logbook", "What did we apply, and when?", "Field operation history logbook", "🌾 Farm & Agriculture", "📓", "solve_farm_logbook")
    )

    val categories: List<String> = tiles.map { it.category }.distinct()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolveScreen(
    onNavigateToSolution: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    val filteredTiles = remember(searchQuery, selectedCategory) {
        SolutionRegistry.tiles.filter { tile ->
            val inCategory = selectedCategory == null || tile.category == selectedCategory
            val matches = searchQuery.isBlank() ||
                    tile.question.contains(searchQuery, ignoreCase = true) ||
                    tile.subtitle.contains(searchQuery, ignoreCase = true) ||
                    tile.category.contains(searchQuery, ignoreCase = true) ||
                    tile.id.replace("_", " ").contains(searchQuery, ignoreCase = true)
            inCategory && matches
        }
    }

    val categories = remember(filteredTiles) {
        filteredTiles.groupBy { it.category }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Solve the number", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            "Answers you can check for daily financial, date & farm questions.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search solutions…") },
            placeholder = { Text("split, katha, fuel, working days") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { selectedCategory = null },
                label = { Text("All ${SolutionRegistry.tiles.size}") }
            )
            SolutionRegistry.categories.forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = {
                        selectedCategory = if (selectedCategory == category) null else category
                    },
                    label = { Text(category) }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            if (filteredTiles.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No solution matches “$searchQuery”", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Try a shorter word, or clear the filters.",
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        TextButton(onClick = {
                            searchQuery = ""
                            selectedCategory = null
                        }) {
                            Text("Clear search & filters")
                        }
                    }
                }
            }

            categories.forEach { (categoryName, tilesList) ->
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = categoryName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${tilesList.size}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                items(tilesList) { tile ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToSolution(tile.route) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(tile.icon, fontSize = 22.sp)
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tile.question,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = tile.subtitle,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
