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
import com.bengalbytes.calpro.agro.SafeHarvest
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SafeHarvestSolution(
    onNavigateBack: () -> Unit
) {
    var appliedDate by remember { mutableStateOf(LocalDate.now()) }
    var labelIntervalInput by remember { mutableStateOf("14") }

    val intervalDays = labelIntervalInput.toIntOrNull() ?: 0
    val safeHarvestDate = remember(appliedDate, intervalDays) {
        if (intervalDays >= 0) {
            SafeHarvest.safeDate(appliedDate, intervalDays)
        } else appliedDate
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pre-Harvest Interval (Safe Date)") },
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
                    value = labelIntervalInput,
                    onValueChange = { labelIntervalInput = it },
                    label = { Text("Label Pre-Harvest Interval (Days)") },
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
                        Text("Application Date: ${appliedDate.format(DateTimeFormatter.ofPattern("d MMMM yyyy"))}", fontSize = 15.sp)
                        Text("Label Safe Interval: $intervalDays Days", fontSize = 15.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Earliest Safe Harvest Date:",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = safeHarvestDate.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Divider(Modifier.padding(vertical = 4.dp))
                        Text("Formula: Safe Harvest Date = Application Date + Label Interval Days", fontSize = 12.sp)
                        Text(
                            "Important: Pre-harvest intervals must come directly from the chemical product label. The label instructions are legally binding.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
