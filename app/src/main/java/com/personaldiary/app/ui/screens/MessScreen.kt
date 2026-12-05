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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.personaldiary.app.data.MealEntryEntity
import com.personaldiary.app.data.MessCashEntryEntity
import com.personaldiary.app.data.MessCashType
import com.personaldiary.app.ui.DiaryUiState
import com.personaldiary.app.ui.Formatters
import com.personaldiary.app.ui.theme.ExpenseRed
import com.personaldiary.app.ui.theme.IncomeGreen
import com.personaldiary.app.ui.theme.MealAmber
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun MessScreen(
    state: DiaryUiState,
    onSaveMeal: (MealEntryEntity) -> Unit,
    onAddMessCash: (type: MessCashType, amount: Double, dateEpochDay: Long, note: String) -> Unit,
    onDeleteMessCash: (MessCashEntryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var cashDialogType by remember { mutableStateOf<MessCashType?>(null) }
    var editingExtraForDay by remember { mutableStateOf<MealEntryEntity?>(null) }

    if (cashDialogType != null) {
        MessCashDialog(
            initialType = cashDialogType!!,
            onDismiss = { cashDialogType = null },
            onSave = { type, amount, dateEpochDay, note ->
                onAddMessCash(type, amount, dateEpochDay, note)
                cashDialogType = null
            }
        )
    }

    if (editingExtraForDay != null) {
        ExtraMealInputDialog(
            initial = editingExtraForDay!!.extraMeals,
            onDismiss = { editingExtraForDay = null },
            onSave = { newVal ->
                onSaveMeal(editingExtraForDay!!.copy(extraMeals = newVal))
                editingExtraForDay = null
            }
        )
    }

    val mealByDay = remember(state.meals) {
        state.meals.associateBy { it.dateEpochDay }
    }

    val today = LocalDate.now()
    val daysToShow = remember(state.selectedMonth, today) {
        val lastDay = if (state.selectedMonth == YearMonth.from(today)) {
            today.dayOfMonth
        } else {
            state.selectedMonth.lengthOfMonth()
        }
        (lastDay downTo 1).map { day -> state.selectedMonth.atDay(day).toEpochDay() }
    }

    val mess = state.messSummary

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            GlassCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Mess Summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("My Meals", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(Formatters.mealCount(mess.myTotalMeals), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MealAmber)
                            Text(
                                text = "L:${mess.lunchCount} D:${mess.dinnerCount} +${Formatters.mealCount(mess.extraMealsTotal)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Net Balance", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = Formatters.taka(mess.messBalance),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (mess.messBalance >= 0) IncomeGreen else ExpenseRed
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { cashDialogType = MessCashType.DEPOSIT },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Text("Deposit")
                        }
                        OutlinedButton(
                            onClick = { cashDialogType = MessCashType.CASHOUT },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = null)
                            Text("Cashout")
                        }
                    }
                }
            }
        }

        if (state.messCashEntries.isNotEmpty()) {
            item {
                Text(
                    text = "Mess Cash History",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
            items(state.messCashEntries, key = { "cash_${it.id}" }) { entry ->
                val isDeposit = entry.type == MessCashType.DEPOSIT
                GlassCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isDeposit) "Deposit" else "Cashout",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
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
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isDeposit) IncomeGreen else ExpenseRed
                            )
                            IconButton(onClick = { onDeleteMessCash(entry) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete mess cash entry")
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Daily Meal Log (Lunch / Dinner + Extra)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
        }

        items(daysToShow, key = { "day_$it" }) { epochDay ->
            val entry = mealByDay[epochDay] ?: MealEntryEntity(dateEpochDay = epochDay)
            GlassCard {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = Formatters.formatShortDate(epochDay),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${Formatters.mealCount(entry.totalMeals)} meal(s)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MealAmber,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = entry.lunch,
                                onClick = { onSaveMeal(entry.copy(lunch = !entry.lunch)) },
                                label = { Text("Lunch") }
                            )
                            FilterChip(
                                selected = entry.dinner,
                                onClick = { onSaveMeal(entry.copy(dinner = !entry.dinner)) },
                                label = { Text("Dinner") }
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Extra:", style = MaterialTheme.typography.labelMedium)
                            IconButton(
                                enabled = entry.extraMeals > 0.0,
                                onClick = {
                                    onSaveMeal(entry.copy(extraMeals = (entry.extraMeals - 0.5).coerceAtLeast(0.0)))
                                }
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease extra meal")
                            }
                            Text(
                                text = Formatters.mealCount(entry.extraMeals),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { editingExtraForDay = entry }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                            IconButton(
                                onClick = { onSaveMeal(entry.copy(extraMeals = entry.extraMeals + 0.5)) }
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increase extra meal")
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(76.dp)) }
    }
}
