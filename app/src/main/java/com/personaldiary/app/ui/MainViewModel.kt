package com.personaldiary.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.personaldiary.app.data.AccountType
import com.personaldiary.app.data.CategoryEntity
import com.personaldiary.app.data.DiaryRepository
import com.personaldiary.app.data.FinanceCalculators
import com.personaldiary.app.data.LoanEntity
import com.personaldiary.app.data.LoanSummary
import com.personaldiary.app.data.LoanType
import com.personaldiary.app.data.MealEntryEntity
import com.personaldiary.app.data.MessCashEntryEntity
import com.personaldiary.app.data.MessCashType
import com.personaldiary.app.data.MessMonthlySummary
import com.personaldiary.app.data.MonthlyFinancialSummary
import com.personaldiary.app.data.NoteEntity
import com.personaldiary.app.data.SavingsEntryEntity
import com.personaldiary.app.data.SavingsEntryType
import com.personaldiary.app.data.SavingsGoalEntity
import com.personaldiary.app.data.TodoEntity
import com.personaldiary.app.data.TransactionEntity
import com.personaldiary.app.data.TransactionType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

data class DiaryUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    val categories: List<CategoryEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val meals: List<MealEntryEntity> = emptyList(),
    val todayMeal: MealEntryEntity = MealEntryEntity(dateEpochDay = LocalDate.now().toEpochDay()),
    val messCashEntries: List<MessCashEntryEntity> = emptyList(),
    val financialSummary: MonthlyFinancialSummary = FinanceCalculators.summarizeMonth(emptyList(), emptyList()),
    val messSummary: MessMonthlySummary = FinanceCalculators.summarizeMessMonth(emptyList(), emptyList()),
    val savingsGoals: List<SavingsGoalEntity> = emptyList(),
    val allSavingsEntries: List<SavingsEntryEntity> = emptyList(),
    val totalSavingsBalance: Double = 0.0,
    val loans: List<LoanEntity> = emptyList(),
    val loanSummary: LoanSummary = LoanSummary(0.0, 0.0),
    val notes: List<NoteEntity> = emptyList(),
    val todos: List<TodoEntity> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(private val repository: DiaryRepository) : ViewModel() {

    private val selectedMonth = MutableStateFlow(YearMonth.now())
    private val todayEpochDay = LocalDate.now().toEpochDay()

    private val monthDataFlow = selectedMonth.flatMapLatest { month ->
        combine(
            repository.observeTransactionsForMonth(month),
            repository.observeMealsForMonth(month),
            repository.observeMessCashForMonth(month),
            repository.observeSavingsEntriesForMonth(month)
        ) { transactions, meals, messCash, monthSavings ->
            MonthBundle(transactions, meals, messCash, monthSavings)
        }
    }

    private val globalDataFlow = combine(
        repository.observeCategories(),
        repository.observeMealByDate(todayEpochDay),
        repository.observeSavingsGoals(),
        repository.observeAllSavingsEntries(),
        repository.observeLoans(),
        repository.observeNotes(),
        repository.observeTodos()
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        GlobalBundle(
            categories = values[0] as List<CategoryEntity>,
            todayMeal = values[1] as MealEntryEntity?,
            goals = values[2] as List<SavingsGoalEntity>,
            allSavings = values[3] as List<SavingsEntryEntity>,
            loans = values[4] as List<LoanEntity>,
            notes = values[5] as List<NoteEntity>,
            todos = values[6] as List<TodoEntity>
        )
    }

    val uiState: StateFlow<DiaryUiState> = combine(
        selectedMonth,
        monthDataFlow,
        globalDataFlow
    ) { month, monthData, globalData ->
        DiaryUiState(
            selectedMonth = month,
            categories = globalData.categories,
            transactions = monthData.transactions,
            meals = monthData.meals,
            todayMeal = globalData.todayMeal ?: MealEntryEntity(dateEpochDay = todayEpochDay),
            messCashEntries = monthData.messCash,
            financialSummary = FinanceCalculators.summarizeMonth(
                monthData.transactions,
                monthData.monthSavings,
                globalData.loans
            ),
            messSummary = FinanceCalculators.summarizeMessMonth(monthData.meals, monthData.messCash),
            savingsGoals = globalData.goals,
            allSavingsEntries = globalData.allSavings,
            totalSavingsBalance = FinanceCalculators.totalSavingsBalance(globalData.allSavings),
            loans = globalData.loans,
            loanSummary = FinanceCalculators.summarizeLoans(globalData.loans),
            notes = globalData.notes,
            todos = globalData.todos
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DiaryUiState()
    )

    fun previousMonth() {
        selectedMonth.value = selectedMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        selectedMonth.value = selectedMonth.value.plusMonths(1)
    }

    fun saveCategory(name: String, type: TransactionType) {
        viewModelScope.launch { repository.saveCategory(name, type) }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch { repository.deleteCategory(category) }
    }

    fun saveTransaction(
        id: Long = 0,
        type: TransactionType,
        amount: Double,
        category: String,
        account: AccountType,
        dateEpochDay: Long,
        note: String
    ) {
        viewModelScope.launch {
            repository.saveTransaction(
                TransactionEntity(
                    id = id,
                    type = type,
                    amount = amount,
                    category = category,
                    account = account,
                    dateEpochDay = dateEpochDay,
                    note = note.trim()
                )
            )
        }
    }

    fun deleteTransaction(tx: TransactionEntity) {
        viewModelScope.launch { repository.deleteTransaction(tx) }
    }

    fun saveMeal(entry: MealEntryEntity) {
        viewModelScope.launch { repository.saveMeal(entry) }
    }

    fun saveMessCashEntry(type: MessCashType, amount: Double, dateEpochDay: Long, note: String) {
        viewModelScope.launch {
            repository.saveMessCashEntry(
                MessCashEntryEntity(
                    type = type,
                    amount = amount,
                    dateEpochDay = dateEpochDay,
                    note = note.trim()
                )
            )
        }
    }

    fun deleteMessCashEntry(entry: MessCashEntryEntity) {
        viewModelScope.launch { repository.deleteMessCashEntry(entry) }
    }

    fun saveSavingsGoal(name: String, targetAmount: Double) {
        viewModelScope.launch {
            repository.saveSavingsGoal(
                SavingsGoalEntity(name = name.trim(), targetAmount = targetAmount)
            )
        }
    }

    fun deleteSavingsGoal(goal: SavingsGoalEntity) {
        viewModelScope.launch { repository.deleteSavingsGoal(goal) }
    }

    fun saveSavingsEntry(
        goalId: Long?,
        type: SavingsEntryType,
        amount: Double,
        dateEpochDay: Long,
        note: String
    ) {
        viewModelScope.launch {
            repository.saveSavingsEntry(
                SavingsEntryEntity(
                    goalId = goalId,
                    type = type,
                    amount = amount,
                    dateEpochDay = dateEpochDay,
                    note = note.trim()
                )
            )
        }
    }

    fun deleteSavingsEntry(entry: SavingsEntryEntity) {
        viewModelScope.launch { repository.deleteSavingsEntry(entry) }
    }

    fun saveLoan(
        id: Long = 0,
        type: LoanType,
        personName: String,
        amount: Double,
        paidAmount: Double,
        dateEpochDay: Long,
        note: String,
        isSettled: Boolean
    ) {
        viewModelScope.launch {
            repository.saveLoan(
                LoanEntity(
                    id = id,
                    type = type,
                    personName = personName.trim(),
                    amount = amount,
                    paidAmount = paidAmount,
                    dateEpochDay = dateEpochDay,
                    note = note.trim(),
                    isSettled = isSettled
                )
            )
        }
    }

    fun recordLoanPayment(loan: LoanEntity, paymentAmount: Double) {
        viewModelScope.launch {
            val newPaid = (loan.paidAmount + paymentAmount).coerceAtMost(loan.amount)
            val settled = newPaid >= loan.amount
            repository.saveLoan(loan.copy(paidAmount = newPaid, isSettled = settled))
        }
    }

    fun deleteLoan(loan: LoanEntity) {
        viewModelScope.launch { repository.deleteLoan(loan) }
    }

    fun saveNote(id: Long = 0, title: String, content: String) {
        viewModelScope.launch {
            repository.saveNote(
                NoteEntity(
                    id = id,
                    title = title.trim(),
                    content = content.trim(),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch { repository.deleteNote(note) }
    }

    fun addTodo(title: String) {
        val clean = title.trim()
        if (clean.isNotEmpty()) {
            viewModelScope.launch { repository.saveTodo(TodoEntity(title = clean)) }
        }
    }

    fun toggleTodo(todo: TodoEntity) {
        viewModelScope.launch { repository.saveTodo(todo.copy(isDone = !todo.isDone)) }
    }

    fun deleteTodo(todo: TodoEntity) {
        viewModelScope.launch { repository.deleteTodo(todo) }
    }

    suspend fun exportCsv(): String = repository.buildCsvExport()

    class Factory(private val repository: DiaryRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository) as T
        }
    }
}

private data class MonthBundle(
    val transactions: List<TransactionEntity>,
    val meals: List<MealEntryEntity>,
    val messCash: List<MessCashEntryEntity>,
    val monthSavings: List<SavingsEntryEntity>
)

private data class GlobalBundle(
    val categories: List<CategoryEntity>,
    val todayMeal: MealEntryEntity?,
    val goals: List<SavingsGoalEntity>,
    val allSavings: List<SavingsEntryEntity>,
    val loans: List<LoanEntity>,
    val notes: List<NoteEntity>,
    val todos: List<TodoEntity>
)
