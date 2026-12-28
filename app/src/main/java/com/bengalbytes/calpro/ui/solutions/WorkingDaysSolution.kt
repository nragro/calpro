package com.bengalbytes.calpro.ui.solutions

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bengalbytes.calpro.datetime.DateEngine
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

private val dayFormat = DateTimeFormatter.ofPattern("d MMM yyyy")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkingDaysSolution(
    onNavigateBack: () -> Unit
) {
    var startDate by remember { mutableStateOf(LocalDate.now()) }
    var endDate by remember { mutableStateOf(LocalDate.now().plusDays(30)) }
    var selectedCountry by remember { mutableStateOf("BD") }
    var picking by remember { mutableStateOf<String?>(null) }

    val workingDaysCount = remember(startDate, endDate, selectedCountry) {
        DateEngine.calculateWorkingDays(startDate, endDate, selectedCountry)
    }
    val totalDays = remember(startDate, endDate) {
        (ChronoUnit.DAYS.between(startDate, endDate) + 1).coerceAtLeast(0)
    }
    val excludedDays = (totalDays - workingDaysCount).coerceAtLeast(0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("How many working days?") },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Holiday calendar", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    DateEngine.getCountries().forEach { country ->
                        FilterChip(
                            selected = selectedCountry == country,
                            onClick = { selectedCountry = country },
                            label = { Text(country) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = DateEngine.countryName(selectedCountry) +
                            " — public holidays are worked out for any year.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedCard(
                        onClick = { picking = "start" },
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(
                                "From",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.DateRange,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(startDate.format(dayFormat), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    OutlinedCard(
                        onClick = { picking = "end" },
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(
                                "To",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.DateRange,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(endDate.format(dayFormat), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "$workingDaysCount working days",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Out of $totalDays calendar days — " +
                                    "$excludedDays weekend or holiday days are skipped.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    AssistChip(
                        onClick = {
                            startDate = LocalDate.now()
                            endDate = LocalDate.now().plusDays(30)
                        },
                        label = { Text("Next 30 days") }
                    )
                    AssistChip(
                        onClick = {
                            val today = LocalDate.now()
                            startDate = today.withDayOfMonth(1)
                            endDate = today.withDayOfMonth(today.lengthOfMonth())
                        },
                        label = { Text("This month") }
                    )
                    AssistChip(
                        onClick = {
                            val today = LocalDate.now()
                            startDate = today.withDayOfYear(1)
                            endDate = today.withDayOfYear(today.lengthOfYear())
                        },
                        label = { Text("This year") }
                    )
                }
            }

            item {
                Text(
                    "Working days skip Saturdays, Sundays and the selected country's " +
                            "public holidays. Useful for delivery promises, notice periods, " +
                            "loan processing and harvest scheduling.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    val pickingTarget = picking
    if (pickingTarget != null) {
        val initialDate = if (pickingTarget == "start") startDate else endDate
        val state = rememberDatePickerState(
            initialSelectedDateMillis = initialDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { picking = null },
            confirmButton = {
                TextButton(onClick = {
                    val millis = state.selectedDateMillis
                    if (millis != null) {
                        val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        if (pickingTarget == "start") {
                            startDate = picked
                            if (endDate.isBefore(picked)) endDate = picked
                        } else {
                            endDate = picked
                            if (startDate.isAfter(picked)) startDate = picked
                        }
                    }
                    picking = null
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { picking = null }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = state)
        }
    }
}
