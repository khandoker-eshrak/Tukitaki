package com.personaldiary.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.personaldiary.app.data.FinanceCalculators
import com.personaldiary.app.data.SavingsEntryEntity
import com.personaldiary.app.data.SavingsEntryType
import com.personaldiary.app.data.SavingsGoalEntity
import com.personaldiary.app.ui.DiaryUiState
import com.personaldiary.app.ui.Formatters
import com.personaldiary.app.ui.theme.ExpenseRed
import com.personaldiary.app.ui.theme.IncomeGreen
import com.personaldiary.app.ui.theme.SavingsBlue

@Composable
fun SavingsScreen(
    state: DiaryUiState,
    onAddGoal: (name: String, targetAmount: Double) -> Unit,
    onDeleteGoal: (SavingsGoalEntity) -> Unit,
    onDeleteEntry: (SavingsEntryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddGoalDialog by remember { mutableStateOf(false) }

    if (showAddGoalDialog) {
        AddGoalDialog(
            onDismiss = { showAddGoalDialog = false },
            onSave = { name, target ->
                onAddGoal(name, target)
                showAddGoalDialog = false
            }
        )
    }

    val goalNames = remember(state.savingsGoals) {
        state.savingsGoals.associate { it.id to it.name }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryStatCard(
                    title = "Total Savings",
                    value = Formatters.taka(state.totalSavingsBalance),
                    accentColor = SavingsBlue,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    title = "This Month",
                    value = Formatters.taka(state.financialSummary.monthlyNetSavings),
                    subtitle = "${"%.0f".format(state.financialSummary.savingsRatePercent)}% of earnings",
                    accentColor = IncomeGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Savings Goals",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                OutlinedButton(onClick = { showAddGoalDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text("New Goal")
                }
            }
        }

        if (state.savingsGoals.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Create a savings goal (e.g., Emergency Fund, New Phone) to track progress.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(state.savingsGoals, key = { "goal_${it.id}" }) { goal ->
                val saved = FinanceCalculators.goalProgressAmount(goal.id, state.allSavingsEntries)
                val progress = if (goal.targetAmount > 0) (saved / goal.targetAmount).toFloat().coerceIn(0f, 1f) else 0f
                GlassCard {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(goal.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "${Formatters.taka(saved)} / ${Formatters.taka(goal.targetAmount)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteGoal(goal) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete goal")
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(7.dp)
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Savings History",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (state.allSavingsEntries.isEmpty()) {
            item {
                Text(
                    text = "No savings entries yet. Tap + to deposit or withdraw.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(state.allSavingsEntries, key = { "entry_${it.id}" }) { entry ->
                val isDeposit = entry.type == SavingsEntryType.DEPOSIT
                val goalLabel = entry.goalId?.let { goalNames[it] } ?: "General Savings"
                GlassCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(goalLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = buildString {
                                    append(Formatters.formatShortDate(entry.dateEpochDay))
                                    if (entry.note.isNotBlank()) append(" • ${entry.note}")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${if (isDeposit) "+" else "-"}${Formatters.taka(entry.amount)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isDeposit) SavingsBlue else ExpenseRed
                            )
                            IconButton(onClick = { onDeleteEntry(entry) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete savings entry")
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
private fun AddGoalDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, targetAmount: Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var targetText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Savings Goal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Goal Name (e.g., Emergency Fund)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it },
                    label = { Text("Target Amount (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val target = targetText.toDoubleOrNull()
            TextButton(
                enabled = name.isNotBlank() && target != null && target > 0.0,
                onClick = {
                    if (name.isNotBlank() && target != null && target > 0.0) {
                        onSave(name, target)
                    }
                }
            ) { Text("Create") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
