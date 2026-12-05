package com.personaldiary.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.personaldiary.app.data.TransactionEntity
import com.personaldiary.app.data.TransactionType
import com.personaldiary.app.ui.DiaryUiState
import com.personaldiary.app.ui.Formatters
import com.personaldiary.app.ui.theme.ExpenseRed
import com.personaldiary.app.ui.theme.IncomeGreen

private enum class MoneyFilter { ALL, EXPENSE, EARNING }

private data class DayTransactionsGroup(
    val dateEpochDay: Long,
    val items: List<TransactionEntity>,
    val totalEarnings: Double,
    val totalExpenses: Double
)

@Composable
fun MoneyScreen(
    state: DiaryUiState,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var filter by remember { mutableStateOf(MoneyFilter.ALL) }
    var expandedDay by remember { mutableStateOf<Long?>(null) }

    val filtered = remember(state.transactions, filter) {
        when (filter) {
            MoneyFilter.ALL -> state.transactions
            MoneyFilter.EXPENSE -> state.transactions.filter { it.type == TransactionType.EXPENSE }
            MoneyFilter.EARNING -> state.transactions.filter { it.type == TransactionType.EARNING }
        }
    }

    val dayGroups = remember(filtered) {
        filtered
            .groupBy { it.dateEpochDay }
            .entries
            .sortedByDescending { it.key }
            .map { (day, list) ->
                DayTransactionsGroup(
                    dateEpochDay = day,
                    items = list,
                    totalEarnings = list.filter { it.type == TransactionType.EARNING }.sumOf { it.amount },
                    totalExpenses = list.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
                )
            }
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
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filter == MoneyFilter.ALL,
                    onClick = { filter = MoneyFilter.ALL },
                    label = { Text("All (${dayGroups.size} days)") }
                )
                FilterChip(
                    selected = filter == MoneyFilter.EXPENSE,
                    onClick = { filter = MoneyFilter.EXPENSE },
                    label = { Text("Expenses") }
                )
                FilterChip(
                    selected = filter == MoneyFilter.EARNING,
                    onClick = { filter = MoneyFilter.EARNING },
                    label = { Text("Earnings") }
                )
            }
        }

        if (dayGroups.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No entries for this month yet. Tap + to add an expense or earning.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(dayGroups, key = { it.dateEpochDay }) { group ->
                val isExpanded = expandedDay == group.dateEpochDay
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            expandedDay = if (isExpanded) null else group.dateEpochDay
                        }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = Formatters.formatShortDate(group.dateEpochDay),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${group.items.size} transaction(s) • Tap to ${if (isExpanded) "hide" else "view"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                if (group.totalEarnings > 0.0) {
                                    Text(
                                        text = "+${Formatters.taka(group.totalEarnings)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = IncomeGreen
                                    )
                                }
                                if (group.totalExpenses > 0.0) {
                                    Text(
                                        text = "-${Formatters.taka(group.totalExpenses)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ExpenseRed
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (isExpanded) "Collapse" else "Expand"
                            )
                        }

                        AnimatedVisibility(visible = isExpanded) {
                            Column(
                                modifier = Modifier.padding(top = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HorizontalDivider()
                                group.items.forEach { tx ->
                                    val isExpense = tx.type == TransactionType.EXPENSE
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onEditTransaction(tx) }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = tx.category,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = buildString {
                                                    append(tx.account.label)
                                                    if (tx.note.isNotBlank()) append(" • ${tx.note}")
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "${if (isExpense) "-" else "+"}${Formatters.taka(tx.amount)}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isExpense) ExpenseRed else IncomeGreen
                                            )
                                            IconButton(onClick = { onDeleteTransaction(tx) }) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = "Delete",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(76.dp)) }
    }
}
