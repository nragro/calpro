package com.bengalbytes.calpro.ui.solutions

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bengalbytes.calpro.datetime.DateEngine
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkingDaysSolution(
    onNavigateBack: () -> Unit
) {
    var startDate by remember { mutableStateOf(LocalDate.now()) }
    var endDate by remember { mutableStateOf(LocalDate.now().plusDays(30)) }
    var selectedCountry by remember { mutableStateOf("US") }

    val workingDaysCount = remember(startDate, endDate, selectedCountry) {
        DateEngine.calculateWorkingDays(startDate, endDate, selectedCountry)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("How many working days?") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) { Text("←", fontSize = 20.sp) }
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
                Text("Country / Holiday Calendar", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("US", "UK", "GLOBAL").forEach { country ->
                        FilterChip(
                            selected = selectedCountry == country,
                            onClick = { selectedCountry = country },
                            label = { Text(country) }
                        )
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Start: ${startDate.format(DateTimeFormatter.ofPattern("d MMM yyyy"))}", fontSize = 16.sp)
                        Text("End: ${endDate.format(DateTimeFormatter.ofPattern("d MMM yyyy"))}", fontSize = 16.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("$workingDaysCount Working Days", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("(Excludes weekends and official public holidays)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
