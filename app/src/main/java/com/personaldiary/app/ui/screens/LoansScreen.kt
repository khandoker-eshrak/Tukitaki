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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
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
import com.personaldiary.app.data.LoanEntity
import com.personaldiary.app.data.LoanType
import com.personaldiary.app.ui.DiaryUiState
import com.personaldiary.app.ui.Formatters
import com.personaldiary.app.ui.theme.ExpenseRed
import com.personaldiary.app.ui.theme.IncomeGreen

private enum class LoanFilter { ALL, GIVEN, TAKEN, SETTLED }

@Composable
fun LoansScreen(
    state: DiaryUiState,
    onEditLoan: (LoanEntity) -> Unit,
    onRecordPayment: (LoanEntity, Double) -> Unit,
    onDeleteLoan: (LoanEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var filter by remember { mutableStateOf(LoanFilter.ALL) }
    var payingLoan by remember { mutableStateOf<LoanEntity?>(null) }

    if (payingLoan != null) {
        LoanPaymentDialog(
            loan = payingLoan!!,
            onDismiss = { payingLoan = null },
            onPay = { amount ->
                onRecordPayment(payingLoan!!, amount)
                payingLoan = null
            }
        )
    }

    val filtered = remember(state.loans, filter) {
        when (filter) {
            LoanFilter.ALL -> state.loans.filter { !it.isSettled }
            LoanFilter.GIVEN -> state.loans.filter { it.type == LoanType.GIVEN && !it.isSettled }
            LoanFilter.TAKEN -> state.loans.filter { it.type == LoanType.TAKEN && !it.isSettled }
            LoanFilter.SETTLED -> state.loans.filter { it.isSettled }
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
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryStatCard(
                    title = "To Receive (Given)",
                    value = Formatters.taka(state.loanSummary.totalToReceive),
                    accentColor = IncomeGreen,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    title = "To Repay (Taken)",
                    value = Formatters.taka(state.loanSummary.totalToRepay),
                    accentColor = ExpenseRed,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filter == LoanFilter.ALL,
                    onClick = { filter = LoanFilter.ALL },
                    label = { Text("Active") }
                )
                FilterChip(
                    selected = filter == LoanFilter.GIVEN,
                    onClick = { filter = LoanFilter.GIVEN },
                    label = { Text("I Gave") }
                )
                FilterChip(
                    selected = filter == LoanFilter.TAKEN,
                    onClick = { filter = LoanFilter.TAKEN },
                    label = { Text("I Took") }
                )
                FilterChip(
                    selected = filter == LoanFilter.SETTLED,
                    onClick = { filter = LoanFilter.SETTLED },
                    label = { Text("Settled") }
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No loans in this view. Tap + to record a loan you took or gave.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { loan ->
                val isGiven = loan.type == LoanType.GIVEN
                val progress = if (loan.amount > 0.0) (loan.paidAmount / loan.amount).toFloat().coerceIn(0f, 1f) else 0f

                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEditLoan(loan) }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = loan.personName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = buildString {
                                        append(if (isGiven) "They owe you" else "You owe them")
                                        append(" • ${Formatters.formatShortDate(loan.dateEpochDay)}")
                                        if (loan.note.isNotBlank()) append(" • ${loan.note}")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = Formatters.taka(loan.remainingAmount),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isGiven) IncomeGreen else ExpenseRed
                                )
                                Text(
                                    text = "of ${Formatters.taka(loan.amount)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(6.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!loan.isSettled) {
                                OutlinedButton(onClick = { payingLoan = loan }) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                                    Text(if (isGiven) "Collect" else "Repay")
                                }
                            } else {
                                Text(
                                    text = "Settled",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = IncomeGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(onClick = { onDeleteLoan(loan) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete loan")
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
private fun LoanPaymentDialog(
    loan: LoanEntity,
    onDismiss: () -> Unit,
    onPay: (Double) -> Unit
) {
    var amountText by remember {
        mutableStateOf(
            if (loan.remainingAmount % 1.0 == 0.0) loan.remainingAmount.toLong().toString()
            else loan.remainingAmount.toString()
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (loan.type == LoanType.GIVEN) "Collect from ${loan.personName}"
                else "Repay ${loan.personName}"
            )
        },
        text = {
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Amount (৳) • Remaining ${Formatters.taka(loan.remainingAmount)}") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            val parsed = amountText.toDoubleOrNull()
            TextButton(
                enabled = parsed != null && parsed > 0.0,
                onClick = {
                    if (parsed != null && parsed > 0.0) {
                        onPay(parsed)
                    }
                }
            ) { Text("Confirm") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
