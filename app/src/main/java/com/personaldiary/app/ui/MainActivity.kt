package com.personaldiary.app.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.personaldiary.app.PersonalDiaryApp
import com.personaldiary.app.data.LoanEntity
import com.personaldiary.app.data.TransactionEntity
import com.personaldiary.app.data.TransactionType
import com.personaldiary.app.ui.screens.DashboardScreen
import com.personaldiary.app.ui.screens.LoanDialog
import com.personaldiary.app.ui.screens.LoansScreen
import com.personaldiary.app.ui.screens.MessScreen
import com.personaldiary.app.ui.screens.MoneyScreen
import com.personaldiary.app.ui.screens.MonthSelectorBar
import com.personaldiary.app.ui.screens.NoteEditorDialog
import com.personaldiary.app.ui.screens.NotesAndTodoScreen
import com.personaldiary.app.ui.screens.SavingsEntryDialog
import com.personaldiary.app.ui.screens.SavingsScreen
import com.personaldiary.app.ui.screens.TransactionDialog
import com.personaldiary.app.ui.theme.GlassBackground
import com.personaldiary.app.ui.theme.PersonalDiaryTheme
import kotlinx.coroutines.launch

private enum class AppTab(val route: String, val label: String, val icon: ImageVector) {
    DASHBOARD("dashboard", "Home", Icons.Default.Dashboard),
    MONEY("money", "Money", Icons.Default.AccountBalanceWallet),
    MESS("mess", "Mess", Icons.Default.Restaurant),
    SAVINGS("savings", "Savings", Icons.Default.Savings),
    LOANS("loans", "Loans", Icons.Default.Handshake)
}

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels {
        MainViewModel.Factory((application as PersonalDiaryApp).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = getSharedPreferences("diary_prefs", Context.MODE_PRIVATE)
        setContent {
            val systemDark = isSystemInDarkTheme()
            var isDarkTheme by remember {
                mutableStateOf(
                    if (prefs.contains("dark_theme")) prefs.getBoolean("dark_theme", systemDark) else systemDark
                )
            }
            PersonalDiaryTheme(darkTheme = isDarkTheme) {
                PersonalDiaryRoot(
                    viewModel = viewModel,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = {
                        val next = !isDarkTheme
                        isDarkTheme = next
                        prefs.edit().putBoolean("dark_theme", next).apply()
                    }
                )
            }
        }
    }
}

@Composable
private fun PersonalDiaryRoot(
    viewModel: MainViewModel,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppTab.DASHBOARD.route
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showFabMenu by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var newTransactionDefaultType by remember { mutableStateOf<TransactionType?>(null) }
    var showSavingsDialog by remember { mutableStateOf(false) }
    var editingLoan by remember { mutableStateOf<LoanEntity?>(null) }
    var showNewLoanDialog by remember { mutableStateOf(false) }
    var showNewNoteDialog by remember { mutableStateOf(false) }

    if (editingTransaction != null || newTransactionDefaultType != null) {
        TransactionDialog(
            initial = editingTransaction,
            defaultType = newTransactionDefaultType ?: TransactionType.EXPENSE,
            categories = state.categories,
            onCreateCategory = viewModel::saveCategory,
            onDismiss = {
                editingTransaction = null
                newTransactionDefaultType = null
            },
            onSave = { id, type, amount, category, account, dateEpochDay, note ->
                viewModel.saveTransaction(id, type, amount, category, account, dateEpochDay, note)
                editingTransaction = null
                newTransactionDefaultType = null
            }
        )
    }

    if (showSavingsDialog) {
        SavingsEntryDialog(
            goals = state.savingsGoals,
            onDismiss = { showSavingsDialog = false },
            onSave = { goalId, type, amount, dateEpochDay, note ->
                viewModel.saveSavingsEntry(goalId, type, amount, dateEpochDay, note)
                showSavingsDialog = false
            }
        )
    }

    if (editingLoan != null || showNewLoanDialog) {
        LoanDialog(
            initial = editingLoan,
            onDismiss = {
                editingLoan = null
                showNewLoanDialog = false
            },
            onSave = { id, type, personName, amount, paidAmount, dateEpochDay, note, isSettled ->
                viewModel.saveLoan(id, type, personName, amount, paidAmount, dateEpochDay, note, isSettled)
                editingLoan = null
                showNewLoanDialog = false
            }
        )
    }

    if (showNewNoteDialog) {
        NoteEditorDialog(
            onDismiss = { showNewNoteDialog = false },
            onSave = { id, title, content ->
                viewModel.saveNote(id, title, content)
                showNewNoteDialog = false
            }
        )
    }

    GlassBackground(darkTheme = isDarkTheme) {
        Scaffold(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    AppTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, maxLines = 1) }
                        )
                    }
                }
            },
            floatingActionButton = {
                Column {
                    FloatingActionButton(onClick = { showFabMenu = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Quick Add")
                    }
                    DropdownMenu(
                        expanded = showFabMenu,
                        onDismissRequest = { showFabMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Add Expense") },
                            onClick = {
                                showFabMenu = false
                                newTransactionDefaultType = TransactionType.EXPENSE
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Add Earning") },
                            onClick = {
                                showFabMenu = false
                                newTransactionDefaultType = TransactionType.EARNING
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Add Savings") },
                            onClick = {
                                showFabMenu = false
                                showSavingsDialog = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Add Loan") },
                            onClick = {
                                showFabMenu = false
                                showNewLoanDialog = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Add Note") },
                            onClick = {
                                showFabMenu = false
                                showNewNoteDialog = true
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(modifier = Modifier.padding(innerPadding)) {
                MonthSelectorBar(
                    month = state.selectedMonth,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme,
                    onOpenNotesTodo = {
                        navController.navigate("notes_todo") {
                            launchSingleTop = true
                        }
                    },
                    onPrevious = viewModel::previousMonth,
                    onNext = viewModel::nextMonth,
                    onExportCsv = {
                        scope.launch {
                            val csv = viewModel.exportCsv()
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/csv"
                                putExtra(Intent.EXTRA_SUBJECT, "Personal Diary Backup")
                                putExtra(Intent.EXTRA_TEXT, csv)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Export Personal Diary CSV"))
                        }
                    }
                )

                NavHost(
                    navController = navController,
                    startDestination = AppTab.DASHBOARD.route
                ) {
                    composable(AppTab.DASHBOARD.route) {
                        DashboardScreen(
                            state = state,
                            onToggleTodayMeal = viewModel::saveMeal,
                            onOpenNotesTodo = {
                                navController.navigate("notes_todo") {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                    composable(AppTab.MONEY.route) {
                        MoneyScreen(
                            state = state,
                            onEditTransaction = { editingTransaction = it },
                            onDeleteTransaction = viewModel::deleteTransaction
                        )
                    }
                    composable(AppTab.MESS.route) {
                        MessScreen(
                            state = state,
                            onSaveMeal = viewModel::saveMeal,
                            onAddMessCash = viewModel::saveMessCashEntry,
                            onDeleteMessCash = viewModel::deleteMessCashEntry
                        )
                    }
                    composable(AppTab.SAVINGS.route) {
                        SavingsScreen(
                            state = state,
                            onAddGoal = viewModel::saveSavingsGoal,
                            onDeleteGoal = viewModel::deleteSavingsGoal,
                            onDeleteEntry = viewModel::deleteSavingsEntry
                        )
                    }
                    composable(AppTab.LOANS.route) {
                        LoansScreen(
                            state = state,
                            onEditLoan = { editingLoan = it },
                            onRecordPayment = viewModel::recordLoanPayment,
                            onDeleteLoan = viewModel::deleteLoan
                        )
                    }
                    composable("notes_todo") {
                        NotesAndTodoScreen(
                            state = state,
                            onAddTodo = viewModel::addTodo,
                            onToggleTodo = viewModel::toggleTodo,
                            onDeleteTodo = viewModel::deleteTodo,
                            onSaveNote = viewModel::saveNote,
                            onDeleteNote = viewModel::deleteNote
                        )
                    }
                }
            }
        }
    }
}
