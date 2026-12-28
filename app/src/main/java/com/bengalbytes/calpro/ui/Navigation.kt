package com.bengalbytes.calpro.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Task
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bengalbytes.calpro.database.FarmLogEntity
import com.bengalbytes.calpro.database.FieldProfileEntity
import com.bengalbytes.calpro.database.TapeEntryEntity
import com.bengalbytes.calpro.database.TaskEntity
import com.bengalbytes.calpro.datastore.ThemeMode
import com.bengalbytes.calpro.datastore.UserSettings
import com.bengalbytes.calpro.design.BrandMint
import com.bengalbytes.calpro.design.CalProLogoMark
import com.bengalbytes.calpro.ui.farm.*
import com.bengalbytes.calpro.ui.solutions.*

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Calculate : Screen("calculate", "Calculate", Icons.Default.Calculate)
    object Solve : Screen("solve", "Solve", Icons.Default.CheckCircle)
    object Tasks : Screen("tasks", "Tasks", Icons.Default.Task)
    object History : Screen("history", "History", Icons.Default.History)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalProRootScreen(
    userSettings: UserSettings,
    tapeEntries: List<TapeEntryEntity>,
    tasks: List<TaskEntity>,
    farmLogs: List<FarmLogEntity>,
    onSaveTapeEntry: (String, String) -> Unit,
    onTogglePin: (TapeEntryEntity) -> Unit,
    onDeleteTapeEntry: (TapeEntryEntity) -> Unit,
    onClearTape: () -> Unit,
    onAddTask: (TaskEntity) -> Unit,
    onToggleTaskStatus: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    onSaveFieldProfile: (String, Double, String) -> Unit,
    onAddFarmLog: (FarmLogEntity) -> Unit,
    onDeleteFarmLog: (FarmLogEntity) -> Unit,
    onUpdateTheme: (ThemeMode) -> Unit,
    onUpdateCurrency: (String) -> Unit,
    onToggleAppLock: (Boolean) -> Unit,
    onSetPasscode: (String) -> Unit,
    onToggleSecureScreen: (Boolean) -> Unit,
    onToggleCalculatorOnlyMode: (Boolean) -> Unit,
    onExportBackup: (String) -> String,
    onRestoreBackup: (String, String) -> Boolean,
    onDeleteAllData: () -> Unit
) {
    val navController = rememberNavController()

    // Kept above the NavHost so a typed expression survives tab switches.
    var calculatorValue by remember { mutableStateOf(TextFieldValue("")) }
    var calculatorMode by remember { mutableStateOf("Basic") }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isCalculatorOnly = userSettings.calculatorOnlyModeEnabled

    val bottomBarScreens = listOf(
        Screen.Calculate,
        Screen.Solve,
        Screen.Tasks,
        Screen.History
    )

    val showBottomBar = !isCalculatorOnly && (currentRoute in bottomBarScreens.map { it.route })
    val showTopBar = showBottomBar || (isCalculatorOnly && currentRoute == Screen.Calculate.route)

    Scaffold(
        topBar = {
            if (showTopBar) {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CalProLogoMark(
                                modifier = Modifier.size(28.dp),
                                topBarColor = MaterialTheme.colorScheme.onSurface,
                                checkColor = BrandMint,
                                strokeWidthDp = 3.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = if (isCalculatorOnly) "Calculator" else "Cal Pro",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { navController.navigate("settings") }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomBarScreens.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.startDestinationId) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Calculate.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Calculate.route) {
                CalculateScreen(
                    tapeEntries = tapeEntries,
                    onSaveTapeEntry = onSaveTapeEntry,
                    textFieldValue = calculatorValue,
                    onTextFieldValueChange = { calculatorValue = it },
                    selectedMode = calculatorMode,
                    onSelectedModeChange = { calculatorMode = it }
                )
            }

            composable(Screen.Solve.route) {
                SolveScreen(
                    onNavigateToSolution = { route -> navController.navigate(route) }
                )
            }

            composable(Screen.Tasks.route) {
                TasksScreen(
                    tasks = tasks,
                    onAddTask = onAddTask,
                    onToggleTaskStatus = onToggleTaskStatus,
                    onDeleteTask = onDeleteTask
                )
            }

            composable(Screen.History.route) {
                HistoryScreen(
                    tapeEntries = tapeEntries,
                    onTogglePin = onTogglePin,
                    onDeleteEntry = onDeleteTapeEntry,
                    onClearAll = onClearTape
                )
            }

            composable("settings") {
                SettingsScreen(
                    settings = userSettings,
                    onUpdateTheme = onUpdateTheme,
                    onUpdateCurrency = onUpdateCurrency,
                    onToggleAppLock = onToggleAppLock,
                    onSetPasscode = onSetPasscode,
                    onToggleSecureScreen = onToggleSecureScreen,
                    onToggleCalculatorOnlyMode = onToggleCalculatorOnlyMode,
                    onExportBackup = onExportBackup,
                    onRestoreBackup = onRestoreBackup,
                    onDeleteAllData = onDeleteAllData,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // General Solution Routes
            composable("solve_split") { SplitAndSettleSolution(onNavigateBack = { navController.popBackStack() }) }
            composable("solve_check_bill") { BillCheckSolution(onNavigateBack = { navController.popBackStack() }) }
            composable("solve_unit_price") { UnitPriceSolution(onNavigateBack = { navController.popBackStack() }) }
            composable("solve_real_cost") { RealCostSolution(onNavigateBack = { navController.popBackStack() }) }
            composable("solve_travel_price") { TravelPriceSolution(onNavigateBack = { navController.popBackStack() }) }
            composable("solve_discount_stack") { DiscountStackSolution(onNavigateBack = { navController.popBackStack() }) }
            composable("solve_utility_meter") { UtilityMeterSolution(onNavigateBack = { navController.popBackStack() }) }
            composable("solve_offer_compare") { OfferCompareSolution(onNavigateBack = { navController.popBackStack() }) }
            composable("solve_working_days") { WorkingDaysSolution(onNavigateBack = { navController.popBackStack() }) }
            composable("solve_trip_fuel") { TripFuelSolution(onNavigateBack = { navController.popBackStack() }) }
            composable("solve_units") { UnitConverterSolution(onNavigateBack = { navController.popBackStack() }) }
            composable("solve_savings_goal") { SavingsGoalSolution(onNavigateBack = { navController.popBackStack() }) }
            composable("solve_percent_truth") { PercentTruthSolution(onNavigateBack = { navController.popBackStack() }) }

            // 🌾 Cal Pro Farm Solution Routes
            composable("solve_farm_field_area") {
                FieldAreaSolution(
                    onSaveField = onSaveFieldProfile,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("solve_farm_seed_rate") { SeedRateSolution(onNavigateBack = { navController.popBackStack() }) }
            composable("solve_farm_fertilizer") { FertilizerSolution(onNavigateBack = { navController.popBackStack() }) }
            composable("solve_farm_spray") { SprayMixSolution(onNavigateBack = { navController.popBackStack() }) }
            composable("solve_farm_irrigation") { IrrigationSolution(onNavigateBack = { navController.popBackStack() }) }
            composable("solve_farm_gdd") { GddSolution(onNavigateBack = { navController.popBackStack() }) }
            composable("solve_farm_safe_harvest") { SafeHarvestSolution(onNavigateBack = { navController.popBackStack() }) }
            composable("solve_farm_yield_margin") { YieldAndMarginSolution(onNavigateBack = { navController.popBackStack() }) }
            composable("solve_farm_logbook") {
                FarmLogbookSolution(
                    logs = farmLogs,
                    onAddLog = onAddFarmLog,
                    onDeleteLog = onDeleteFarmLog,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
