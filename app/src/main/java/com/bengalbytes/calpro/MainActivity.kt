package com.bengalbytes.calpro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.bengalbytes.calpro.database.FieldProfileEntity
import com.bengalbytes.calpro.database.TapeEntryEntity
import com.bengalbytes.calpro.database.TaskEntity
import com.bengalbytes.calpro.datastore.UserSettings
import com.bengalbytes.calpro.design.CalProTheme
import com.bengalbytes.calpro.security.CryptoUtils
import com.bengalbytes.calpro.security.SecurityManager
import com.bengalbytes.calpro.splash.BrandIntro
import com.bengalbytes.calpro.ui.CalProRootScreen
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : FragmentActivity() {

    private var showBrandIntro by mutableStateOf(true)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        val app = application as CalProApplication
        val container = app.container

        val settingsFlow = container.settingsRepository.userSettings.stateIn(
            lifecycleScope,
            SharingStarted.Eagerly,
            UserSettings()
        )

        val tapeEntriesFlow = container.database.tapeEntryDao().getAllTapeEntries().stateIn(
            lifecycleScope,
            SharingStarted.Eagerly,
            emptyList()
        )

        val tasksFlow = container.database.taskDao().getAllTasks().stateIn(
            lifecycleScope,
            SharingStarted.Eagerly,
            emptyList()
        )

        val farmLogsFlow = container.database.farmLogDao().getAllLogEntries().stateIn(
            lifecycleScope,
            SharingStarted.Eagerly,
            emptyList()
        )

        splashScreen.setKeepOnScreenCondition { false }

        splashScreen.setOnExitAnimationListener { splashView ->
            splashView.view.animate()
                .alpha(0f)
                .setDuration(200L)
                .withEndAction { splashView.remove() }
                .start()
        }

        enableEdgeToEdge()

        setContent {
            val userSettings by settingsFlow.collectAsState()
            val tapeEntries by tapeEntriesFlow.collectAsState()
            val tasks by tasksFlow.collectAsState()
            val farmLogs by farmLogsFlow.collectAsState()

            var isUnlocked by remember(userSettings.appLockEnabled) {
                mutableStateOf(!userSettings.appLockEnabled)
            }
            var passcodeAttempt by remember { mutableStateOf("") }
            var unlockError by remember { mutableStateOf(false) }

            val activity = this@MainActivity

            fun triggerBiometricPrompt() {
                val executor = ContextCompat.getMainExecutor(activity)
                val promptInfo = BiometricPrompt.PromptInfo.Builder()
                    .setTitle("Cal Pro Security Unlock")
                    .setSubtitle("Use biometric fingerprint or device PIN")
                    .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL)
                    .build()

                val biometricPrompt = BiometricPrompt(activity, executor, object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        super.onAuthenticationSucceeded(result)
                        isUnlocked = true
                    }
                })
                biometricPrompt.authenticate(promptInfo)
            }

            LaunchedEffect(userSettings.appLockEnabled, isUnlocked) {
                if (userSettings.appLockEnabled && !isUnlocked) {
                    val biometricManager = BiometricManager.from(activity)
                    if (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL) == BiometricManager.BIOMETRIC_SUCCESS) {
                        triggerBiometricPrompt()
                    }
                }
            }

            LaunchedEffect(userSettings.secureScreenEnabled) {
                SecurityManager.setSecureScreenEnabled(activity, userSettings.secureScreenEnabled)
            }

            CalProTheme(themeMode = userSettings.theme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    when {
                        showBrandIntro && !userSettings.brandIntroShown -> {
                            BrandIntro(
                                onFinished = {
                                    showBrandIntro = false
                                    lifecycleScope.launch {
                                        container.settingsRepository.setBrandIntroShown(true)
                                    }
                                }
                            )
                        }

                        userSettings.appLockEnabled && !isUnlocked -> {
                            // Lock Screen Overlay
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text("Cal Pro Locked", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(16.dp))
                                OutlinedTextField(
                                    value = passcodeAttempt,
                                    onValueChange = { passcodeAttempt = it },
                                    label = { Text("Enter Passcode PIN") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    isError = unlockError,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (unlockError) {
                                    Spacer(Modifier.height(4.dp))
                                    Text("Incorrect PIN. Please try again.", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                                }
                                Spacer(Modifier.height(16.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Button(
                                        onClick = {
                                            val inputHash = passcodeAttempt.hashCode().toString()
                                            if (userSettings.passcodeHash.isNotEmpty() && inputHash == userSettings.passcodeHash) {
                                                isUnlocked = true
                                            } else {
                                                unlockError = true
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Unlock")
                                    }

                                    OutlinedButton(
                                        onClick = { triggerBiometricPrompt() },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Biometric")
                                    }
                                }
                            }
                        }

                        else -> {
                            CalProRootScreen(
                                userSettings = userSettings,
                                tapeEntries = tapeEntries,
                                tasks = tasks,
                                farmLogs = farmLogs,
                                onSaveTapeEntry = { expr, res ->
                                    lifecycleScope.launch {
                                        container.database.tapeEntryDao().insert(
                                            TapeEntryEntity(expression = expr, result = res)
                                        )
                                    }
                                },
                                onTogglePin = { entry ->
                                    lifecycleScope.launch {
                                        container.database.tapeEntryDao().update(
                                            entry.copy(isPinned = !entry.isPinned)
                                        )
                                    }
                                },
                                onDeleteTapeEntry = { entry ->
                                    lifecycleScope.launch {
                                        container.database.tapeEntryDao().delete(entry)
                                    }
                                },
                                onClearTape = {
                                    lifecycleScope.launch {
                                        container.database.tapeEntryDao().deleteAll()
                                    }
                                },
                                onAddTask = { task ->
                                    lifecycleScope.launch {
                                        container.database.taskDao().insert(task)
                                    }
                                },
                                onToggleTaskStatus = { task ->
                                    lifecycleScope.launch {
                                        val newStatus = if (task.status == "DONE") "OPEN" else "DONE"
                                        container.database.taskDao().update(task.copy(status = newStatus))
                                    }
                                },
                                onDeleteTask = { task ->
                                    lifecycleScope.launch {
                                        container.database.taskDao().delete(task)
                                    }
                                },
                                onSaveFieldProfile = { name, ha, crop ->
                                    lifecycleScope.launch {
                                        container.database.fieldProfileDao().insert(
                                            FieldProfileEntity(name = name, areaHectares = ha, crop = crop)
                                        )
                                    }
                                },
                                onAddFarmLog = { log ->
                                    lifecycleScope.launch {
                                        container.database.farmLogDao().insert(log)
                                    }
                                },
                                onDeleteFarmLog = { log ->
                                    lifecycleScope.launch {
                                        container.database.farmLogDao().delete(log)
                                    }
                                },
                                onUpdateTheme = { theme ->
                                    lifecycleScope.launch {
                                        container.settingsRepository.setTheme(theme)
                                    }
                                },
                                onUpdateCurrency = { curr ->
                                    lifecycleScope.launch {
                                        container.settingsRepository.setHomeCurrency(curr)
                                    }
                                },
                                onToggleAppLock = { enabled ->
                                    lifecycleScope.launch {
                                        container.settingsRepository.setAppLockEnabled(enabled)
                                    }
                                },
                                onSetPasscode = { passcode ->
                                    lifecycleScope.launch {
                                        container.settingsRepository.setPasscode(passcode)
                                    }
                                },
                                onToggleSecureScreen = { enabled ->
                                    lifecycleScope.launch {
                                        container.settingsRepository.setSecureScreenEnabled(enabled)
                                    }
                                },
                                onToggleCalculatorOnlyMode = { enabled ->
                                    lifecycleScope.launch {
                                        container.settingsRepository.setCalculatorOnlyModeEnabled(enabled)
                                    }
                                },
                                onExportBackup = { passphrase ->
                                    val json = JSONObject()
                                    val tapeArray = JSONArray()
                                    tapeEntries.forEach {
                                        tapeArray.put(JSONObject().apply {
                                            put("expression", it.expression)
                                            put("result", it.result)
                                        })
                                    }
                                    json.put("tape", tapeArray)
                                    CryptoUtils.encrypt(json.toString(), passphrase.toCharArray())
                                },
                                onRestoreBackup = { payload, passphrase ->
                                    try {
                                        val decrypted = CryptoUtils.decrypt(payload, passphrase.toCharArray())
                                        val json = JSONObject(decrypted)
                                        val tapeArray = json.optJSONArray("tape")
                                        if (tapeArray != null) {
                                            lifecycleScope.launch {
                                                for (i in 0 until tapeArray.length()) {
                                                    val obj = tapeArray.getJSONObject(i)
                                                    container.database.tapeEntryDao().insert(
                                                        TapeEntryEntity(
                                                            expression = obj.getString("expression"),
                                                            result = obj.getString("result")
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                        true
                                    } catch (e: Exception) {
                                        false
                                    }
                                },
                                onDeleteAllData = {
                                    lifecycleScope.launch {
                                        container.database.tapeEntryDao().deleteAll()
                                        container.database.taskDao().deleteAll()
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
