package com.personaldiary.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.personaldiary.app.data.MealEntryEntity
import com.personaldiary.app.ui.DiaryUiState
import com.personaldiary.app.ui.Formatters
import com.personaldiary.app.ui.theme.ExpenseRed
import com.personaldiary.app.ui.theme.IncomeGreen
import com.personaldiary.app.ui.theme.LoanPurple
import com.personaldiary.app.ui.theme.MealAmber
import com.personaldiary.app.ui.theme.SavingsBlue

@Composable
fun DashboardScreen(
    state: DiaryUiState,
    onToggleTodayMeal: (MealEntryEntity) -> Unit,
    onOpenNotesTodo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fin = state.financialSummary
    val mess = state.messSummary
    val loan = state.loanSummary

    var showExtraMealDialog by remember { mutableStateOf(false) }

    if (showExtraMealDialog) {
        ExtraMealInputDialog(
            initial = state.todayMeal.extraMeals,
            onDismiss = { showExtraMealDialog = false },
            onSave = { newVal ->
                onToggleTodayMeal(state.todayMeal.copy(extraMeals = newVal))
                showExtraMealDialog = false
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(tintColor = MaterialTheme.colorScheme.primaryContainer) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Today's Mess Meals",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${Formatters.mealCount(state.todayMeal.totalMeals)} meal(s)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilterChip(
                            selected = state.todayMeal.lunch,
                            onClick = { onToggleTodayMeal(state.todayMeal.copy(lunch = !state.todayMeal.lunch)) },
                            label = { Text("Lunch") }
                        )
                        FilterChip(
                            selected = state.todayMeal.dinner,
                            onClick = { onToggleTodayMeal(state.todayMeal.copy(dinner = !state.todayMeal.dinner)) },
                            label = { Text("Dinner") }
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Extra meals (tap value to edit)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                enabled = state.todayMeal.extraMeals > 0.0,
                                onClick = {
                                    onToggleTodayMeal(
                                        state.todayMeal.copy(
                                            extraMeals = (state.todayMeal.extraMeals - 0.5).coerceAtLeast(0.0)
                                        )
                                    )
                                }
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease extra meal by 0.5")
                            }
                            Text(
                                text = Formatters.mealCount(state.todayMeal.extraMeals),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { showExtraMealDialog = true }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                            IconButton(
                                onClick = {
                                    onToggleTodayMeal(
                                        state.todayMeal.copy(extraMeals = state.todayMeal.extraMeals + 0.5)
                                    )
                                }
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increase extra meal by 0.5")
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryStatCard(
                    title = "Earnings",
                    value = Formatters.taka(fin.totalEarnings),
                    accentColor = IncomeGreen,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    title = "Expenses",
                    value = Formatters.taka(fin.totalExpenses),
                    accentColor = ExpenseRed,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryStatCard(
                    title = "Net Balance",
                    value = Formatters.taka(fin.netBalance),
                    subtitle = "This month",
                    accentColor = if (fin.netBalance >= 0) IncomeGreen else ExpenseRed,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    title = "Total Savings",
                    value = Formatters.taka(state.totalSavingsBalance),
                    subtitle = "Month: ${Formatters.taka(fin.monthlyNetSavings)}",
                    accentColor = SavingsBlue,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            GlassCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Accounts (${Formatters.formatMonth(state.selectedMonth)})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        fin.accountSummaries.forEach { acc ->
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = acc.account.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = Formatters.taka(acc.net),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (acc.net >= 0) IncomeGreen else ExpenseRed
                                )
                                Text(
                                    text = "+${Formatters.taka(acc.earnings)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            GlassCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Loans Overview",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("To Receive", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(Formatters.taka(loan.totalToReceive), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = IncomeGreen)
                        }
                        Column {
                            Text("To Repay", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(Formatters.taka(loan.totalToRepay), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ExpenseRed)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Net Loan", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = Formatters.taka(loan.netLoanPosition),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = LoanPurple
                            )
                        }
                    }
                }
            }
        }

        item {
            GlassCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Mess Summary (${Formatters.formatMonth(state.selectedMonth)})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Total Meals", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(Formatters.mealCount(mess.myTotalMeals), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MealAmber)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Net Balance", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = Formatters.taka(mess.messBalance),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (mess.messBalance >= 0) IncomeGreen else ExpenseRed
                            )
                        }
                    }
                }
            }
        }

        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenNotesTodo() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Notes & To-Do List",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        val pendingTodos = state.todos.count { !it.isDone }
                        Text(
                            text = "$pendingTodos pending task(s) • ${state.notes.size} note(s)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "Open",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (fin.expenseBreakdown.isNotEmpty()) {
            item {
                GlassCard {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Top Expense Categories",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        fin.expenseBreakdown.take(5).forEach { cat ->
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(cat.category, style = MaterialTheme.typography.bodyMedium)
                                    Text(Formatters.taka(cat.amount), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { cat.share },
                                    modifier = Modifier.fillMaxWidth().height(6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(76.dp)) }
    }
}

@Composable
fun ExtraMealInputDialog(
    initial: Double,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    var text by remember {
        mutableStateOf(if (initial == 0.0) "" else Formatters.mealCount(initial))
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Extra Meals") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Enter decimal (e.g. 0.5, 1.5, 2)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            val parsed = text.toDoubleOrNull()
            TextButton(
                enabled = text.isBlank() || (parsed != null && parsed >= 0.0),
                onClick = { onSave((parsed ?: 0.0).coerceAtLeast(0.0)) }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
