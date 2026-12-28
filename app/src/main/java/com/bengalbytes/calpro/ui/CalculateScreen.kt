package com.bengalbytes.calpro.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
    textFieldValue: TextFieldValue,
    onTextFieldValueChange: (TextFieldValue) -> Unit,
    selectedMode: String,
    onSelectedModeChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCopySheet by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val expression = textFieldValue.text
    // Preview only: typing "x = 5" must not store x until "=" is pressed.
    val liveResult = remember(expression) {
        if (expression.isBlank()) null else CalEngine.previewOrNull(expression)
    }
    val lastAnswer = remember(expression) { CalEngine.previewOrNull("_") }

    val insertTextAtCursor: (String) -> Unit = { insertStr ->
        val text = textFieldValue.text
        val selection = textFieldValue.selection
        val start = selection.start.coerceIn(0, text.length)
        val end = selection.end.coerceIn(0, text.length)
        val newText = text.substring(0, start) + insertStr + text.substring(end)
        val newCursor = start + insertStr.length
        onTextFieldValueChange(TextFieldValue(text = newText, selection = TextRange(newCursor)))
    }

    val deleteAtCursor: () -> Unit = {
        val text = textFieldValue.text
        val selection = textFieldValue.selection
        val start = selection.start.coerceIn(0, text.length)
        val end = selection.end.coerceIn(0, text.length)

        if (start != end) {
            val newText = text.substring(0, start) + text.substring(end)
            onTextFieldValueChange(TextFieldValue(text = newText, selection = TextRange(start)))
        } else if (start > 0) {
            val newText = text.substring(0, start - 1) + text.substring(start)
            onTextFieldValueChange(TextFieldValue(text = newText, selection = TextRange(start - 1)))
        }
    }

    val handleKey: (String) -> Unit = { key ->
        when (key) {
            "AC" -> onTextFieldValueChange(TextFieldValue(""))
            "⌫" -> deleteAtCursor()
            "=" -> {
                if (expression.isNotBlank()) {
                    // Commit on "=" so variables and the ANS value are remembered.
                    val committed = CalEngine.evaluate(expression)
                        .getOrNull()
                        ?.formatDisplay()
                    val res = committed ?: liveResult
                    if (!res.isNullOrBlank()) {
                        onSaveTapeEntry(expression, res)
                        onTextFieldValueChange(TextFieldValue(text = res, selection = TextRange(res.length)))
                    }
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
        // Tape scratchpad. Tap a row to reuse its result; newest is at the bottom.
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            reverseLayout = true
        ) {
            if (tapeEntries.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Nothing on the tape yet",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Press = to keep a calculation here. Tap any row to reuse its result.",
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }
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
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f),
                        maxLines = 1
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = entry.result,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 17.sp,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
            }
        }

        // Live, editable display.
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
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
                    onValueChange = onTextFieldValueChange,
                    readOnly = true,
                    textStyle = TextStyle(
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        fontFeatureSettings = "tnum"
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    singleLine = false,
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(2.dp))

                Text(
                    text = liveResult ?: " ",
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = liveResult != null) {
                            if (liveResult != null) showCopySheet = true
                        }
                )

                if (lastAnswer != null && expression.isNotBlank() && lastAnswer != liveResult) {
                    Text(
                        text = "ANS $lastAnswer",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        // Quick insert keys for the things people forget how to type.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AssistChip(
                onClick = { insertTextAtCursor("_") },
                label = { Text("ANS") }
            )
            AssistChip(
                onClick = { insertTextAtCursor("%") },
                label = { Text("%") }
            )
            AssistChip(
                onClick = { insertTextAtCursor("π") },
                label = { Text("π") }
            )
            AssistChip(
                onClick = { insertTextAtCursor("^2") },
                label = { Text("x²") }
            )
            AssistChip(
                onClick = { insertTextAtCursor(" in ") },
                label = { Text("convert (in)") }
            )
        }

        Spacer(Modifier.height(6.dp))

        ModeStrip(
            selectedMode = selectedMode,
            modes = listOf("Basic", "Scientific"),
            onModeSelected = onSelectedModeChange
        )

        Spacer(Modifier.height(8.dp))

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
            title = { Text("Copy result") },
            text = { Text("Value: $liveResult") },
            confirmButton = {
                TextButton(onClick = {
                    SecurityManager.copyToClipboard(context, "Calculation Result", liveResult)
                    showCopySheet = false
                }) {
                    Text("Copy plain")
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
