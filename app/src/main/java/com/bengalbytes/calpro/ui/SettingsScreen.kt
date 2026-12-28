package com.bengalbytes.calpro.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bengalbytes.calpro.currency.CurrencyData
import com.bengalbytes.calpro.currency.CurrencyInfo
import com.bengalbytes.calpro.datastore.ThemeMode
import com.bengalbytes.calpro.datastore.UserSettings
import com.bengalbytes.calpro.design.*
import com.bengalbytes.calpro.security.SecurityManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    onUpdateTheme: (ThemeMode) -> Unit,
    onUpdateCurrency: (String) -> Unit,
    onToggleAppLock: (Boolean) -> Unit,
    onSetPasscode: (String) -> Unit,
    onToggleSecureScreen: (Boolean) -> Unit,
    onToggleCalculatorOnlyMode: (Boolean) -> Unit,
    onExportBackup: (String) -> String,
    onRestoreBackup: (String, String) -> Boolean,
    onDeleteAllData: () -> Unit,
    onNavigateBack: () -> Unit
) {
    var showBackupDialog by remember { mutableStateOf(false) }
    var showRestoreDialog by remember { mutableStateOf(false) }
    var showPinSetupDialog by remember { mutableStateOf(false) }
    var showCurrencyPickerSheet by remember { mutableStateOf(false) }

    var backupPassphrase by remember { mutableStateOf("") }
    var backupResultText by remember { mutableStateOf<String?>(null) }
    var restoreJsonInput by remember { mutableStateOf("") }

    var newPinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    val dynamicBg = MaterialTheme.colorScheme.primaryContainer
    val dynamicFg = MaterialTheme.colorScheme.primary

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings & Privacy", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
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
            // Theme Mode Visual Selection Cards
            item {
                Text("Appearance & Theme", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val themes = ThemeMode.values().toList()
                    themes.chunked(3).forEach { rowThemes ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowThemes.forEach { mode ->
                                val isSelected = settings.theme == mode
                                val (previewBg, previewPrimary) = when (mode) {
                                    ThemeMode.GRAPHITE -> Pair(BrandInk, BrandMint)
                                    ThemeMode.PAPER -> Pair(BrandPaper, BrandInk)
                                    ThemeMode.MINT -> Pair(Color(0xFF062217), BrandMint)
                                    ThemeMode.TERMINAL -> Pair(TerminalBackground, TerminalGreen)
                                    ThemeMode.MIDNIGHT -> Pair(MidnightBackground, BrandMint)
                                    ThemeMode.DYNAMIC -> Pair(dynamicBg, dynamicFg)
                                }

                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(72.dp)
                                        .clickable { onUpdateTheme(mode) }
                                        .border(
                                            width = if (isSelected) 2.dp else 0.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                            shape = RoundedCornerShape(12.dp)
                                        ),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = previewBg)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(8.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(previewPrimary)
                                        )
                                        Text(
                                            text = mode.name,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (mode == ThemeMode.PAPER) BrandInk else Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Calculator Only Mode Settings Option
            item {
                Text("Calculator Behavior", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Calculator Only Mode", fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "Hides navigation bar and starts app directly in Calculator",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.calculatorOnlyModeEnabled,
                            onCheckedChange = { onToggleCalculatorOnlyMode(it) }
                        )
                    }
                }
            }

            // Home Currency Selector
            item {
                Text("Home Currency", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                val currInfo = CurrencyData.supportedCurrencies.find { it.code == settings.homeCurrency }
                    ?: CurrencyInfo("USD", "US Dollar", "$", "🇺🇸")

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCurrencyPickerSheet = true },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(currInfo.flag, fontSize = 24.sp)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("${currInfo.code} (${currInfo.symbol})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(currInfo.name, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = "Choose")
                    }
                }
            }

            // Security & App Lock Section
            item {
                Text("Security & Privacy", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("App Lock (Biometric / PIN)", fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = if (settings.passcodeHash.isEmpty()) "Not configured • Tap to set PIN" else "PIN configured",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.appLockEnabled,
                                onCheckedChange = { enable ->
                                    if (enable && settings.passcodeHash.isEmpty()) {
                                        showPinSetupDialog = true
                                    } else {
                                        onToggleAppLock(enable)
                                    }
                                }
                            )
                        }

                        if (settings.appLockEnabled) {
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { showPinSetupDialog = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Change Security PIN")
                            }
                        }

                        HorizontalDivider(Modifier.padding(vertical = 12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Secure Screen (FLAG_SECURE)", fontWeight = FontWeight.SemiBold)
                                Text("Prevents screenshots and recents preview", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(
                                checked = settings.secureScreenEnabled,
                                onCheckedChange = { onToggleSecureScreen(it) }
                            )
                        }
                    }
                }
            }

            // Encrypted Backup & Restore
            item {
                Text("Encrypted Backup & Restore", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { showBackupDialog = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Export Backup")
                    }
                    OutlinedButton(
                        onClick = { showRestoreDialog = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Restore Backup")
                    }
                }
            }

            // Danger Zone
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Danger Zone", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                        Spacer(Modifier.height(4.dp))
                        Text("Calculations, tasks, and history stay strictly on this device.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onErrorContainer)
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = onDeleteAllData,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Delete All Data")
                        }
                    }
                }
            }

            // Footer Copyright & Link
            item {
                Spacer(Modifier.height(16.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CalProLogoMark(
                        modifier = Modifier.size(36.dp),
                        topBarColor = MaterialTheme.colorScheme.onSurface,
                        checkColor = BrandMint,
                        strokeWidthDp = 4.dp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Bengal Bytes - Cal Pro",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Version 1.0.0 • Answers you can check",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Learn more: www.bengalbytes.com/calpro",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable {
                            try {
                                uriHandler.openUri("https://www.bengalbytes.com/calpro")
                            } catch (e: Exception) {
                                // Fallback
                            }
                        }
                    )
                }
            }
        }
    }

    // PIN Setup Dialog
    if (showPinSetupDialog) {
        AlertDialog(
            onDismissRequest = { showPinSetupDialog = false },
            title = { Text("Set 4-Digit Security PIN") },
            text = {
                Column {
                    Text("Create a PIN passcode to lock Cal Pro when opening.", fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = newPinInput,
                        onValueChange = { if (it.length <= 6) newPinInput = it },
                        label = { Text("Enter PIN (4-6 digits)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        isError = pinError,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pinError) {
                        Text("Please enter at least 4 digits", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newPinInput.length >= 4) {
                        onSetPasscode(newPinInput)
                        newPinInput = ""
                        pinError = false
                        showPinSetupDialog = false
                    } else {
                        pinError = true
                    }
                }) {
                    Text("Save PIN")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinSetupDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Currency Picker Bottom Sheet / Dialog
    if (showCurrencyPickerSheet) {
        var searchQuery by remember { mutableStateOf("") }
        val filteredCurrencies = remember(searchQuery) {
            if (searchQuery.isBlank()) CurrencyData.supportedCurrencies
            else CurrencyData.supportedCurrencies.filter {
                it.code.contains(searchQuery, ignoreCase = true) ||
                        it.name.contains(searchQuery, ignoreCase = true)
            }
        }

        ModalBottomSheet(
            onDismissRequest = { showCurrencyPickerSheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight(0.8f)
                    .padding(16.dp)
            ) {
                Text("Select Home Currency", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search currency...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(filteredCurrencies) { curr ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onUpdateCurrency(curr.code)
                                    showCurrencyPickerSheet = false
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(curr.flag, fontSize = 24.sp)
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(curr.code, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(curr.name, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Text(curr.symbol, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }

    // Backup & Restore Dialogs
    if (showBackupDialog) {
        AlertDialog(
            onDismissRequest = { showBackupDialog = false },
            title = { Text("Encrypted Backup Export") },
            text = {
                Column {
                    Text("Set a passphrase to encrypt your backup file (AES-GCM).", fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = backupPassphrase,
                        onValueChange = { backupPassphrase = it },
                        label = { Text("Passphrase") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (backupResultText != null) {
                        Spacer(Modifier.height(8.dp))
                        Text("Encrypted payload generated! Tap copy below.", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (backupPassphrase.isNotBlank()) {
                        val encrypted = onExportBackup(backupPassphrase)
                        backupResultText = encrypted
                        SecurityManager.copyToClipboard(context, "CalPro Backup", encrypted)
                    }
                }) {
                    Text(if (backupResultText == null) "Generate & Copy" else "Copied to Clipboard!")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showBackupDialog = false
                    backupResultText = null
                }) {
                    Text("Close")
                }
            }
        )
    }

    if (showRestoreDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            title = { Text("Restore Encrypted Backup") },
            text = {
                Column {
                    Text("Paste encrypted backup payload and passphrase.", fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = restoreJsonInput,
                        onValueChange = { restoreJsonInput = it },
                        label = { Text("Encrypted Payload") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = backupPassphrase,
                        onValueChange = { backupPassphrase = it },
                        label = { Text("Passphrase") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (restoreJsonInput.isNotBlank() && backupPassphrase.isNotBlank()) {
                        val success = onRestoreBackup(restoreJsonInput, backupPassphrase)
                        if (success) {
                            showRestoreDialog = false
                        }
                    }
                }) {
                    Text("Decrypt & Restore")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
