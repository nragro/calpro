package com.bengalbytes.calpro.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bengalbytes.calpro.database.TapeEntryEntity
import com.bengalbytes.calpro.security.SecurityManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    tapeEntries: List<TapeEntryEntity>,
    onTogglePin: (TapeEntryEntity) -> Unit,
    onDeleteEntry: (TapeEntryEntity) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedEntry by remember { mutableStateOf<TapeEntryEntity?>(null) }
    val context = LocalContext.current

    val filteredEntries = remember(tapeEntries, searchQuery) {
        if (searchQuery.isBlank()) tapeEntries
        else tapeEntries.filter {
            it.expression.contains(searchQuery, ignoreCase = true) ||
                    it.result.contains(searchQuery, ignoreCase = true)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calculation Tape History", fontWeight = FontWeight.Bold) },
                actions = {
                    if (tapeEntries.isNotEmpty()) {
                        TextButton(onClick = onClearAll) {
                            Text("Clear All", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search history...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            if (filteredEntries.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Your calculations appear here.\nNothing leaves this device.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredEntries, key = { it.id }) { entry ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedEntry = entry },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (entry.isPinned) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    if (entry.isPinned) {
                                        Text("★ Pinned", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Text(entry.expression, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(entry.result, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                }
                                Row {
                                    IconButton(onClick = { onTogglePin(entry) }) {
                                        Icon(
                                            imageVector = if (entry.isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                                            contentDescription = "Pin"
                                        )
                                    }
                                    IconButton(onClick = { onDeleteEntry(entry) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Detail Bottom Sheet
    if (selectedEntry != null) {
        val entry = selectedEntry!!
        ModalBottomSheet(
            onDismissRequest = { selectedEntry = null }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Tape Line Details", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(entry.expression, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(entry.result, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = {
                            SecurityManager.copyToClipboard(context, "Result", entry.result)
                            selectedEntry = null
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Copy Result")
                    }
                    OutlinedButton(
                        onClick = {
                            onTogglePin(entry)
                            selectedEntry = null
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (entry.isPinned) "Unpin" else "Pin Line")
                    }
                }
                TextButton(
                    onClick = {
                        onDeleteEntry(entry)
                        selectedEntry = null
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Delete Line", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
