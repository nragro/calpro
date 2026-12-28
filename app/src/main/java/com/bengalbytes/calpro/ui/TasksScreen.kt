package com.bengalbytes.calpro.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bengalbytes.calpro.database.TaskEntity
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate

object SmartAddParser {
    data class ParsedTask(val title: String, val amount: String?, val dueDate: String?, val category: String)

    fun parse(input: String): ParsedTask {
        val tokens = input.split(" ")
        var amount: String? = null
        var dueDate: String? = null
        var category = "FIELD_OP"
        val titleWords = mutableListOf<String>()

        tokens.forEach { token ->
            val lower = token.lowercase()
            val num = token.replace(",", "").toBigDecimalOrNull()
            if (num != null && amount == null) {
                amount = num.toPlainString()
            } else if (lower == "today") {
                dueDate = LocalDate.now().toString()
            } else if (lower == "tomorrow") {
                dueDate = LocalDate.now().plusDays(1).toString()
            } else if (lower.contains("spray") || lower.contains("phi") || lower.contains("pesticide") || lower.contains("fungicide")) {
                category = "SPRAY_PHI"
                titleWords.add(token)
            } else if (lower.contains("urea") || lower.contains("fertilizer") || lower.contains("dap") || lower.contains("npk")) {
                category = "FERTILIZER"
                titleWords.add(token)
            } else if (lower.contains("harvest") || lower.contains("crop") || lower.contains("yield")) {
                category = "HARVEST"
                titleWords.add(token)
            } else if (lower.contains("bill") || lower.contains("payment") || lower.contains("cost")) {
                category = "FARM_BILL"
                titleWords.add(token)
            } else if (lower.contains("tractor") || lower.contains("pump") || lower.contains("service") || lower.contains("repair")) {
                category = "EQUIPMENT"
                titleWords.add(token)
            } else {
                titleWords.add(token)
            }
        }
        val title = titleWords.joinToString(" ").ifBlank { "Farm Operation" }
        return ParsedTask(title, amount, dueDate ?: LocalDate.now().toString(), category)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    tasks: List<TaskEntity>,
    onAddTask: (TaskEntity) -> Unit,
    onToggleTaskStatus: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }

    var taskTitleInput by remember { mutableStateOf("") }
    var taskAmountInput by remember { mutableStateOf("") }
    var taskCurrencyInput by remember { mutableStateOf("USD") }
    var taskCategoryInput by remember { mutableStateOf("FIELD_OP") }
    var taskDueDateInput by remember { mutableStateOf(LocalDate.now().toString()) }
    var smartAddInput by remember { mutableStateOf("") }

    val openTasks = remember(tasks) { tasks.filter { it.status == "OPEN" } }
    val totalMoneyDue = remember(openTasks) {
        openTasks.fold(BigDecimal.ZERO) { acc, task ->
            acc + (task.amount?.toBigDecimalOrNull() ?: BigDecimal.ZERO)
        }
    }

    val filteredTasks = remember(tasks, selectedTab) {
        val todayStr = LocalDate.now().toString()
        val next7Str = LocalDate.now().plusDays(7).toString()
        when (selectedTab) {
            0 -> tasks.filter { it.status == "OPEN" && (it.dueDate == todayStr || it.dueDate == null) }
            1 -> tasks.filter { it.status == "OPEN" && it.dueDate != null && it.dueDate!! <= next7Str }
            2 -> tasks.filter { it.status == "OPEN" && !it.amount.isNullOrBlank() }
            3 -> tasks.filter { it.status == "DONE" }
            else -> tasks
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Farm Task")
            }
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("Farm & Agriculture Tasks", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Never miss a field operation, spray PHI interval, fertilizer order, or farm bill.", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Spacer(Modifier.height(12.dp))

            // Money Due Header Banner
            if (totalMoneyDue > BigDecimal.ZERO) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Pending Farm Expenses & Bills", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("$$totalMoneyDue", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        Text("${openTasks.size} Pending", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) { Text("Today", modifier = Modifier.padding(12.dp)) }
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) { Text("Upcoming", modifier = Modifier.padding(12.dp)) }
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }) { Text("Money Due", modifier = Modifier.padding(12.dp)) }
                Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }) { Text("Done", modifier = Modifier.padding(12.dp)) }
            }

            Spacer(Modifier.height(16.dp))

            if (filteredTasks.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No agricultural tasks found. Tap + to add one!", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredTasks, key = { it.id }) { task ->
                        val categoryIcon = when (task.category.uppercase()) {
                            "FIELD_OP" -> "🚜"
                            "SPRAY_PHI" -> "🛡️"
                            "FERTILIZER" -> "🧪"
                            "HARVEST" -> "🌾"
                            "FARM_BILL" -> "💳"
                            "EQUIPMENT" -> "🔧"
                            else -> "📋"
                        }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = task.status == "DONE",
                                        onCheckedChange = { onToggleTaskStatus(task) }
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(categoryIcon, fontSize = 16.sp)
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = task.title,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp,
                                                color = if (task.status == "DONE") MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        Text(
                                            text = "Due: ${task.dueDate ?: "No date"} • ${task.category.replace("_", " ")}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (!task.amount.isNullOrBlank()) {
                                        Text(
                                            text = "${task.currency} ${task.amount}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 17.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(onClick = { onDeleteTask(task) }) {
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

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Create Farm & Agri Task") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Quick Smart Add (Type phrase e.g. 'Order Urea 500 due tomorrow')", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = smartAddInput,
                            onValueChange = { smartAddInput = it },
                            label = { Text("Smart Add Phrase") },
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                if (smartAddInput.isNotBlank()) {
                                    val p = SmartAddParser.parse(smartAddInput)
                                    taskTitleInput = p.title
                                    if (p.amount != null) taskAmountInput = p.amount
                                    if (p.dueDate != null) taskDueDateInput = p.dueDate
                                    taskCategoryInput = p.category
                                }
                            }
                        ) {
                            Text("Parse")
                        }
                    }

                    HorizontalDivider(Modifier.padding(vertical = 4.dp))

                    OutlinedTextField(
                        value = taskTitleInput,
                        onValueChange = { taskTitleInput = it },
                        label = { Text("Operation Title (e.g. Irrigate North Field)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = taskAmountInput,
                            onValueChange = { taskAmountInput = it },
                            label = { Text("Amount ($)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = taskCurrencyInput,
                            onValueChange = { taskCurrencyInput = it.uppercase() },
                            label = { Text("Currency") },
                            modifier = Modifier.width(90.dp)
                        )
                    }

                    Text("Agri Category", style = MaterialTheme.typography.labelLarge)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("FIELD_OP" to "🚜 Field", "SPRAY_PHI" to "🛡️ Spray", "FERTILIZER" to "🧪 Fertilizer").forEach { (cat, label) ->
                                FilterChip(
                                    selected = taskCategoryInput == cat,
                                    onClick = { taskCategoryInput = cat },
                                    label = { Text(label, fontSize = 10.sp) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("HARVEST" to "🌾 Harvest", "FARM_BILL" to "💳 Bill", "EQUIPMENT" to "🔧 Service").forEach { (cat, label) ->
                                FilterChip(
                                    selected = taskCategoryInput == cat,
                                    onClick = { taskCategoryInput = cat },
                                    label = { Text(label, fontSize = 10.sp) }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = taskDueDateInput,
                        onValueChange = { taskDueDateInput = it },
                        label = { Text("Due Date (yyyy-MM-dd)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (taskTitleInput.isNotBlank()) {
                        onAddTask(
                            TaskEntity(
                                title = taskTitleInput,
                                amount = taskAmountInput.ifBlank { null },
                                currency = taskCurrencyInput,
                                category = taskCategoryInput,
                                dueDate = taskDueDateInput,
                                source = "Farm Tasks"
                            )
                        )
                        taskTitleInput = ""
                        taskAmountInput = ""
                        smartAddInput = ""
                        showAddDialog = false
                    }
                }) {
                    Text("Save Farm Task")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
