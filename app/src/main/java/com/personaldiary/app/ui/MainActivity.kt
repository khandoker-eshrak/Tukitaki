package com.personaldiary.app.ui

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.personaldiary.app.PersonalDiaryApp
import com.personaldiary.app.data.LoanEntity
import com.personaldiary.app.data.TransactionEntity
import com.personaldiary.app.data.TransactionType
import com.personaldiary.app.ui.screens.DashboardScreen
import com.personaldiary.app.ui.screens.GlassCard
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
import com.personaldiary.app.ui.theme.BrandCoral
import com.personaldiary.app.ui.theme.BrandIndigo
import com.personaldiary.app.ui.theme.BrandMint
import com.personaldiary.app.ui.theme.BrandNavy
import com.personaldiary.app.ui.theme.GlassBackground
import com.personaldiary.app.ui.theme.PersonalDiaryTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class AppTab(val label: String, val icon: ImageVector) {
    DASHBOARD("Home", Icons.Default.Dashboard),
    MONEY("Money", Icons.Default.AccountBalanceWallet),
    MESS("Mess", Icons.Default.Restaurant),
    SAVINGS("Savings", Icons.Default.Savings),
    LOANS("Loans", Icons.Default.Handshake)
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
                Box(modifier = Modifier.fillMaxSize()) {
                    PersonalDiaryRoot(
                        viewModel = viewModel,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = {
                            val next = !isDarkTheme
                            isDarkTheme = next
                            prefs.edit().putBoolean("dark_theme", next).apply()
                        }
                    )
                    EntranceSplashOverlay()
                }
            }
        }
    }
}

@Composable
private fun EntranceSplashOverlay() {
    var visible by remember { mutableStateOf(true) }
    val scale = remember { Animatable(0.72f) }
    val alpha = remember { Animatable(0f) }
    val arcSweep = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { alpha.animateTo(1f, tween(380)) }
        launch { scale.animateTo(1f, tween(520, easing = FastOutSlowInEasing)) }
        launch { arcSweep.animateTo(95f, tween(650, easing = FastOutSlowInEasing)) }
        delay(950)
        visible = false
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(tween(380))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BrandNavy),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .scale(scale.value)
                    .alpha(alpha.value)
            ) {
                Canvas(modifier = Modifier.size(110.dp)) {
                    val stroke = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round)
                    val sweep = arcSweep.value
                    drawArc(
                        color = BrandCoral,
                        startAngle = -80f,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = stroke
                    )
                    drawArc(
                        color = BrandMint,
                        startAngle = 40f,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = stroke
                    )
                    drawArc(
                        color = BrandIndigo,
                        startAngle = 160f,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = stroke
                    )
                    // Center spoon silhouette
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    drawOval(
                        color = Color.White,
                        topLeft = Offset(cx - 10.dp.toPx(), cy - 22.dp.toPx()),
                        size = Size(20.dp.toPx(), 26.dp.toPx())
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(cx, cy + 2.dp.toPx()),
                        end = Offset(cx, cy + 24.dp.toPx()),
                        strokeWidth = 7.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Tuktaki",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Your day, in one circle.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFB8C2E0)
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
    val tabs = remember { AppTab.entries }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })
    val scope = rememberCoroutineScope()

    var showNotesTodo by remember { mutableStateOf(false) }
    var showFabMenu by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var newTransactionDefaultType by remember { mutableStateOf<TransactionType?>(null) }
    var showSavingsDialog by remember { mutableStateOf(false) }
    var editingLoan by remember { mutableStateOf<LoanEntity?>(null) }
    var showNewLoanDialog by remember { mutableStateOf(false) }
    var showNewNoteDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = showNotesTodo) {
        showNotesTodo = false
    }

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
                if (!showNotesTodo) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        tabs.forEachIndexed { index, tab ->
                            NavigationBarItem(
                                selected = pagerState.currentPage == index,
                                onClick = {
                                    scope.launch { pagerState.animateScrollToPage(index) }
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, maxLines = 1) }
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (!showNotesTodo) {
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
            }
        ) { innerPadding ->
            Column(modifier = Modifier.padding(innerPadding)) {
                if (showNotesTodo) {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { showNotesTodo = false }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                            Text(
                                text = "Notes & To-Do List",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    NotesAndTodoScreen(
                        state = state,
                        onAddTodo = viewModel::addTodo,
                        onToggleTodo = viewModel::toggleTodo,
                        onDeleteTodo = viewModel::deleteTodo,
                        onSaveNote = viewModel::saveNote,
                        onDeleteNote = viewModel::deleteNote
                    )
                } else {
                    MonthSelectorBar(
                        month = state.selectedMonth,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = onToggleTheme,
                        onOpenNotesTodo = { showNotesTodo = true },
                        onPrevious = viewModel::previousMonth,
                        onNext = viewModel::nextMonth
                    )

                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        when (tabs[page]) {
                            AppTab.DASHBOARD -> DashboardScreen(
                                state = state,
                                onToggleTodayMeal = viewModel::saveMeal,
                                onOpenNotesTodo = { showNotesTodo = true }
                            )
                            AppTab.MONEY -> MoneyScreen(
                                state = state,
                                onEditTransaction = { editingTransaction = it },
                                onDeleteTransaction = viewModel::deleteTransaction
                            )
                            AppTab.MESS -> MessScreen(
                                state = state,
                                onSaveMeal = viewModel::saveMeal,
                                onAddMessCash = viewModel::saveMessCashEntry,
                                onDeleteMessCash = viewModel::deleteMessCashEntry
                            )
                            AppTab.SAVINGS -> SavingsScreen(
                                state = state,
                                onAddGoal = viewModel::saveSavingsGoal,
                                onDeleteGoal = viewModel::deleteSavingsGoal,
                                onDeleteEntry = viewModel::deleteSavingsEntry
                            )
                            AppTab.LOANS -> LoansScreen(
                                state = state,
                                onEditLoan = { editingLoan = it },
                                onRecordPayment = viewModel::recordLoanPayment,
                                onDeleteLoan = viewModel::deleteLoan
                            )
                        }
                    }
                }
            }
        }
    }
}
