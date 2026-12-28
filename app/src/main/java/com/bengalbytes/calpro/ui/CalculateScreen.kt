package com.bengalbytes.calpro.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bengalbytes.calpro.database.TapeEntryEntity
import com.bengalbytes.calpro.design.KeyButton
import com.bengalbytes.calpro.design.KeyType
import com.bengalbytes.calpro.design.ModeStrip
import com.bengalbytes.calpro.engine.CalEngine
import com.bengalbytes.calpro.security.SecurityManager

@Composable
fun CalculateScreen(
    tapeEntries: List<TapeEntryEntity>,
    onSaveTapeEntry: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var textFieldValue by remember { mutableStateOf(TextFieldValue("")) }
    var selectedMode by remember { mutableStateOf("Basic") }
    var showCopySheet by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val expression = textFieldValue.text
    val liveResult = remember(expression) {
        if (expression.isBlank()) null else CalEngine.evaluateOrNull(expression)
    }

    val insertTextAtCursor: (String) -> Unit = { insertStr ->
        val text = textFieldValue.text
        val selection = textFieldValue.selection
        val start = selection.start.coerceIn(0, text.length)
        val end = selection.end.coerceIn(0, text.length)
        val newText = text.substring(0, start) + insertStr + text.substring(end)
        val newCursor = start + insertStr.length
        textFieldValue = TextFieldValue(text = newText, selection = TextRange(newCursor))
    }

    val deleteAtCursor: () -> Unit = {
        val text = textFieldValue.text
        val selection = textFieldValue.selection
        val start = selection.start.coerceIn(0, text.length)
        val end = selection.end.coerceIn(0, text.length)

        if (start != end) {
            val newText = text.substring(0, start) + text.substring(end)
            textFieldValue = TextFieldValue(text = newText, selection = TextRange(start))
        } else if (start > 0) {
            val newText = text.substring(0, start - 1) + text.substring(start)
            textFieldValue = TextFieldValue(text = newText, selection = TextRange(start - 1))
        }
    }

    val handleKey: (String) -> Unit = { key ->
        when (key) {
            "AC" -> textFieldValue = TextFieldValue("")
            "⌫" -> deleteAtCursor()
            "=" -> {
                val res = liveResult
                if (!res.isNullOrBlank() && expression.isNotBlank()) {
                    onSaveTapeEntry(expression, res)
                    textFieldValue = TextFieldValue(text = res, selection = TextRange(res.length))
                }
            }
            "÷" -> insertTextAtCursor(" / ")
            "×" -> insertTextAtCursor(" * ")
            "−" -> insertTextAtCursor(" - ")
            "+" -> insertTextAtCursor(" + ")
            else -> insertTextAtCursor(key)
        }
    }

    val basicKeypad = listOf(
        listOf("AC", "(", ")", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "−"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "⌫", "=")
    )

    val sciKeypad = listOf(
        listOf("sin", "cos", "tan", "^"),
        listOf("sqrt", "ln", "log", "!"),
        listOf("AC", "(", ")", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "−"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "⌫", "=")
    )

    val activeKeypad = if (selectedMode == "Basic") basicKeypad else sciKeypad

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // Tape Scratchpad area (Top 40%)
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            reverseLayout = true
        ) {
            items(tapeEntries) { entry ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { insertTextAtCursor(entry.result) }
                        .padding(vertical = 4.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = entry.expression,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        fontSize = 15.sp
                    )
                    Text(
                        text = entry.result,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 17.sp
                    )
                }
            }
        }

        // Live Interactive Display Area with Editable Cursor
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { _, dragAmount ->
                        if (dragAmount < -20 && textFieldValue.text.isNotEmpty()) {
                            deleteAtCursor()
                        }
                    }
                },
            horizontalAlignment = Alignment.End
        ) {
            BasicTextField(
                value = textFieldValue,
                onValueChange = { textFieldValue = it },
                readOnly = true,
                textStyle = TextStyle(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                singleLine = false,
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(2.dp))

            Text(
                text = liveResult ?: "",
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (liveResult != null) showCopySheet = true
                    }
            )
        }

        Spacer(Modifier.height(8.dp))

        // Mode Strip
        ModeStrip(
            selectedMode = selectedMode,
            modes = listOf("Basic", "Scientific"),
            onModeSelected = { selectedMode = it }
        )

        Spacer(Modifier.height(8.dp))

        // Keypad Grid with proper 5-row button proportions
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            activeKeypad.forEach { row ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    row.forEach { key ->
                        val kType = when (key) {
                            "=" -> KeyType.EQUALS
                            "AC", "⌫" -> KeyType.ACTION
                            "+", "−", "×", "÷", "^", "!" -> KeyType.OPERATOR
                            "sin", "cos", "tan", "sqrt", "ln", "log" -> KeyType.FUNCTION
                            else -> KeyType.DIGIT
                        }
                        KeyButton(
                            text = key,
                            onClick = { handleKey(key) },
                            onLongClick = if (key == "0") { { insertTextAtCursor("00") } } else null,
                            type = kType,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    if (showCopySheet && liveResult != null) {
        AlertDialog(
            onDismissRequest = { showCopySheet = false },
            title = { Text("Copy Result") },
            text = { Text("Value: $liveResult") },
            confirmButton = {
                TextButton(onClick = {
                    SecurityManager.copyToClipboard(context, "Calculation Result", liveResult)
                    showCopySheet = false
                }) {
                    Text("Copy Plain")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCopySheet = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
