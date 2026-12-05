package com.personaldiary.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.personaldiary.app.data.AccountType
import com.personaldiary.app.data.CategoryEntity
import com.personaldiary.app.data.LoanEntity
import com.personaldiary.app.data.LoanType
import com.personaldiary.app.data.MessCashType
import com.personaldiary.app.data.SavingsEntryType
import com.personaldiary.app.data.SavingsGoalEntity
import com.personaldiary.app.data.TransactionEntity
import com.personaldiary.app.data.TransactionType
import com.personaldiary.app.ui.Formatters
import com.personaldiary.app.ui.theme.LocalIsDarkTheme
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    tintColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val container = tintColor ?: if (isDark) {
        Color(0xA61E293B)
    } else {
        Color(0xC2FFFFFF)
    }
    val border = if (isDark) {
        Color(0x2EFFFFFF)
    } else {
        Color(0x99FFFFFF)
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = container,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(1.dp, border),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        content = content
    )
}

@Composable
fun MonthSelectorBar(
    month: YearMonth,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onOpenNotesTodo: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onExportCsv: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onPrevious) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                }
                Text(
                    text = Formatters.formatMonth(month),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(onClick = onNext) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onOpenNotesTodo) {
                    Icon(
                        imageVector = Icons.Default.EditNote,
                        contentDescription = "Notes & To-Do"
                    )
                }
                IconButton(onClick = onToggleTheme) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = if (isDarkTheme) "Switch to Light Theme" else "Switch to Dark Theme"
                    )
                }
                IconButton(onClick = onExportCsv) {
                    Icon(Icons.Default.Share, contentDescription = "Export CSV")
                }
            }
        }
    }
}

@Composable
fun SummaryStatCard(
    title: String,
    value: String,
    subtitle: String? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionDialog(
    initial: TransactionEntity? = null,
    defaultType: TransactionType = TransactionType.EXPENSE,
    categories: List<CategoryEntity>,
    onCreateCategory: (name: String, type: TransactionType) -> Unit,
    onDismiss: () -> Unit,
    onSave: (id: Long, type: TransactionType, amount: Double, category: String, account: AccountType, dateEpochDay: Long, note: String) -> Unit
) {
    var type by remember { mutableStateOf(initial?.type ?: defaultType) }
    var amountText by remember {
        mutableStateOf(initial?.amount?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "")
    }
    val typeCategories = remember(categories, type) {
        categories.filter { it.type == type }.map { it.name }
    }
    var selectedCategory by remember(type, typeCategories) {
        mutableStateOf(
            if (initial != null && initial.type == type) initial.category
            else typeCategories.firstOrNull() ?: ""
        )
    }
    var selectedAccount by remember { mutableStateOf(initial?.account ?: AccountType.CASH) }
    var dateEpochDay by remember { mutableLongStateOf(initial?.dateEpochDay ?: LocalDate.now().toEpochDay()) }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }
    var showNewCategoryDialog by remember { mutableStateOf(false) }

    if (showNewCategoryDialog) {
        var newCatName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewCategoryDialog = false },
            title = { Text("New ${if (type == TransactionType.EXPENSE) "Expense" else "Earning"} Category") },
            text = {
                OutlinedTextField(
                    value = newCatName,
                    onValueChange = { newCatName = it },
                    label = { Text("Category Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = newCatName.isNotBlank(),
                    onClick = {
                        val clean = newCatName.trim()
                        onCreateCategory(clean, type)
                        selectedCategory = clean
                        showNewCategoryDialog = false
                    }
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showNewCategoryDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = LocalDate.ofEpochDay(dateEpochDay)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        dateEpochDay = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Entry" else "Edit Entry") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    TransactionType.entries.forEachIndexed { index, item ->
                        SegmentedButton(
                            selected = type == item,
                            onClick = { type = item },
                            shape = SegmentedButtonDefaults.itemShape(index, TransactionType.entries.size)
                        ) {
                            Text(if (item == TransactionType.EXPENSE) "Expense" else "Earning")
                        }
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Account", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AccountType.entries.forEach { acc ->
                        FilterChip(
                            selected = selectedAccount == acc,
                            onClick = { selectedAccount = acc },
                            label = { Text(acc.label) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Category", style = MaterialTheme.typography.labelMedium)
                    TextButton(onClick = { showNewCategoryDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Text("New Category")
                    }
                }

                if (typeCategories.isEmpty() && selectedCategory.isBlank()) {
                    Text(
                        text = "No categories yet. Tap + New Category above to create one.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val allVisible = if (selectedCategory.isNotBlank() && selectedCategory !in typeCategories) {
                            listOf(selectedCategory) + typeCategories
                        } else {
                            typeCategories
                        }
                        allVisible.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null)
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Text("Date: ${Formatters.formatDate(dateEpochDay)}")
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val parsed = amountText.toDoubleOrNull()
            TextButton(
                enabled = parsed != null && parsed > 0.0 && selectedCategory.isNotBlank(),
                onClick = {
                    if (parsed != null && parsed > 0.0 && selectedCategory.isNotBlank()) {
                        onSave(initial?.id ?: 0L, type, parsed, selectedCategory, selectedAccount, dateEpochDay, note)
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SavingsEntryDialog(
    goals: List<SavingsGoalEntity>,
    onDismiss: () -> Unit,
    onSave: (goalId: Long?, type: SavingsEntryType, amount: Double, dateEpochDay: Long, note: String) -> Unit
) {
    var type by remember { mutableStateOf(SavingsEntryType.DEPOSIT) }
    var amountText by remember { mutableStateOf("") }
    var selectedGoalId by remember { mutableStateOf<Long?>(goals.firstOrNull()?.id) }
    val dateEpochDay by remember { mutableLongStateOf(LocalDate.now().toEpochDay()) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Savings") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SavingsEntryType.entries.forEachIndexed { index, item ->
                        SegmentedButton(
                            selected = type == item,
                            onClick = { type = item },
                            shape = SegmentedButtonDefaults.itemShape(index, SavingsEntryType.entries.size)
                        ) {
                            Text(if (item == SavingsEntryType.DEPOSIT) "Deposit" else "Withdraw")
                        }
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (goals.isNotEmpty()) {
                    Text("Savings Goal", style = MaterialTheme.typography.labelMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = selectedGoalId == null,
                            onClick = { selectedGoalId = null },
                            label = { Text("General") }
                        )
                        goals.forEach { goal ->
                            FilterChip(
                                selected = selectedGoalId == goal.id,
                                onClick = { selectedGoalId = goal.id },
                                label = { Text(goal.name) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val parsed = amountText.toDoubleOrNull()
            TextButton(
                enabled = parsed != null && parsed > 0.0,
                onClick = {
                    if (parsed != null && parsed > 0.0) {
                        onSave(selectedGoalId, type, parsed, dateEpochDay, note)
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun MessCashDialog(
    initialType: MessCashType = MessCashType.DEPOSIT,
    onDismiss: () -> Unit,
    onSave: (type: MessCashType, amount: Double, dateEpochDay: Long, note: String) -> Unit
) {
    var type by remember { mutableStateOf(initialType) }
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val dateEpochDay = remember { LocalDate.now().toEpochDay() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Mess Deposit / Cashout") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    MessCashType.entries.forEachIndexed { index, item ->
                        SegmentedButton(
                            selected = type == item,
                            onClick = { type = item },
                            shape = SegmentedButtonDefaults.itemShape(index, MessCashType.entries.size)
                        ) {
                            Text(if (item == MessCashType.DEPOSIT) "Deposit" else "Cashout")
                        }
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val parsed = amountText.toDoubleOrNull()
            TextButton(
                enabled = parsed != null && parsed > 0.0,
                onClick = {
                    if (parsed != null && parsed > 0.0) {
                        onSave(type, parsed, dateEpochDay, note)
                    }
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun LoanDialog(
    initial: LoanEntity? = null,
    onDismiss: () -> Unit,
    onSave: (id: Long, type: LoanType, personName: String, amount: Double, paidAmount: Double, dateEpochDay: Long, note: String, isSettled: Boolean) -> Unit
) {
    var type by remember { mutableStateOf(initial?.type ?: LoanType.GIVEN) }
    var personName by remember { mutableStateOf(initial?.personName ?: "") }
    var amountText by remember {
        mutableStateOf(initial?.amount?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "")
    }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    val dateEpochDay = remember { initial?.dateEpochDay ?: LocalDate.now().toEpochDay() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Loan" else "Edit Loan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    LoanType.entries.forEachIndexed { index, item ->
                        SegmentedButton(
                            selected = type == item,
                            onClick = { type = item },
                            shape = SegmentedButtonDefaults.itemShape(index, LoanType.entries.size)
                        ) {
                            Text(if (item == LoanType.GIVEN) "I Gave Loan" else "I Took Loan")
                        }
                    }
                }

                OutlinedTextField(
                    value = personName,
                    onValueChange = { personName = it },
                    label = { Text("Person / Source Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val parsed = amountText.toDoubleOrNull()
            TextButton(
                enabled = personName.isNotBlank() && parsed != null && parsed > 0.0,
                onClick = {
                    if (personName.isNotBlank() && parsed != null && parsed > 0.0) {
                        onSave(
                            initial?.id ?: 0L,
                            type,
                            personName,
                            parsed,
                            initial?.paidAmount ?: 0.0,
                            dateEpochDay,
                            note,
                            initial?.isSettled ?: false
                        )
                    }
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
