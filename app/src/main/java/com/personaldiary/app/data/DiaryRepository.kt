package com.personaldiary.app.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.YearMonth

class DiaryRepository(private val db: AppDatabase) {
    private val categoryDao = db.categoryDao()
    private val transactionDao = db.transactionDao()
    private val mealDao = db.mealDao()
    private val messCashDao = db.messCashDao()
    private val savingsDao = db.savingsDao()
    private val loanDao = db.loanDao()
    private val noteDao = db.noteDao()
    private val todoDao = db.todoDao()

    fun observeCategories(): Flow<List<CategoryEntity>> = categoryDao.observeAll()

    suspend fun saveCategory(name: String, type: TransactionType) {
        val clean = name.trim()
        if (clean.isNotEmpty()) {
            categoryDao.upsert(CategoryEntity(name = clean, type = type))
        }
    }

    suspend fun deleteCategory(category: CategoryEntity) {
        categoryDao.delete(category)
    }

    fun observeTransactionsForMonth(month: YearMonth): Flow<List<TransactionEntity>> {
        val start = month.atDay(1).toEpochDay()
        val end = month.atEndOfMonth().toEpochDay()
        return transactionDao.observeForRange(start, end)
    }

    suspend fun saveTransaction(tx: TransactionEntity) {
        transactionDao.upsert(tx)
    }

    suspend fun deleteTransaction(tx: TransactionEntity) {
        transactionDao.delete(tx)
    }

    fun observeMealsForMonth(month: YearMonth): Flow<List<MealEntryEntity>> {
        val start = month.atDay(1).toEpochDay()
        val end = month.atEndOfMonth().toEpochDay()
        return mealDao.observeForRange(start, end)
    }

    fun observeMealByDate(dateEpochDay: Long): Flow<MealEntryEntity?> =
        mealDao.observeByDate(dateEpochDay)

    suspend fun saveMeal(entry: MealEntryEntity) {
        if (!entry.lunch && !entry.dinner && entry.extraMeals <= 0.0 && entry.note.isBlank()) {
            mealDao.deleteByDate(entry.dateEpochDay)
        } else {
            mealDao.upsert(entry)
        }
    }

    fun observeMessCashForMonth(month: YearMonth): Flow<List<MessCashEntryEntity>> {
        val start = month.atDay(1).toEpochDay()
        val end = month.atEndOfMonth().toEpochDay()
        return messCashDao.observeForRange(start, end)
    }

    suspend fun saveMessCashEntry(entry: MessCashEntryEntity) {
        messCashDao.upsert(entry)
    }

    suspend fun deleteMessCashEntry(entry: MessCashEntryEntity) {
        messCashDao.delete(entry)
    }

    fun observeSavingsGoals(): Flow<List<SavingsGoalEntity>> = savingsDao.observeGoals()

    suspend fun saveSavingsGoal(goal: SavingsGoalEntity) {
        savingsDao.upsertGoal(goal)
    }

    suspend fun deleteSavingsGoal(goal: SavingsGoalEntity) {
        savingsDao.deleteGoal(goal)
    }

    fun observeAllSavingsEntries(): Flow<List<SavingsEntryEntity>> = savingsDao.observeAllEntries()

    fun observeSavingsEntriesForMonth(month: YearMonth): Flow<List<SavingsEntryEntity>> {
        val start = month.atDay(1).toEpochDay()
        val end = month.atEndOfMonth().toEpochDay()
        return savingsDao.observeEntriesForRange(start, end)
    }

    suspend fun saveSavingsEntry(entry: SavingsEntryEntity) {
        savingsDao.upsertEntry(entry)
    }

    suspend fun deleteSavingsEntry(entry: SavingsEntryEntity) {
        savingsDao.deleteEntry(entry)
    }

    fun observeLoans(): Flow<List<LoanEntity>> = loanDao.observeAll()

    suspend fun saveLoan(loan: LoanEntity) {
        loanDao.upsert(loan)
    }

    suspend fun deleteLoan(loan: LoanEntity) {
        loanDao.delete(loan)
    }

    fun observeNotes(): Flow<List<NoteEntity>> = noteDao.observeAll()

    suspend fun saveNote(note: NoteEntity) {
        noteDao.upsert(note)
    }

    suspend fun deleteNote(note: NoteEntity) {
        noteDao.delete(note)
    }

    fun observeTodos(): Flow<List<TodoEntity>> = todoDao.observeAll()

    suspend fun saveTodo(todo: TodoEntity) {
        todoDao.upsert(todo)
    }

    suspend fun deleteTodo(todo: TodoEntity) {
        todoDao.delete(todo)
    }

    suspend fun buildCsvExport(): String {
        val transactions = transactionDao.observeAll().first()
        val meals = mealDao.observeAll().first()
        val messCash = messCashDao.observeAll().first()
        val savings = savingsDao.observeAllEntries().first()
        val loans = loanDao.observeAll().first()

        val sb = StringBuilder()
        sb.appendLine("Section,Date,Type,Detail/Account,Amount/Count,Note")
        for (tx in transactions) {
            val date = LocalDate.ofEpochDay(tx.dateEpochDay)
            sb.appendLine("Transaction,$date,${tx.type.name},${escapeCsv("${tx.category} (${tx.account.label})")},${tx.amount},${escapeCsv(tx.note)}")
        }
        for (meal in meals) {
            val date = LocalDate.ofEpochDay(meal.dateEpochDay)
            val detail = buildString {
                if (meal.lunch) append("L ")
                if (meal.dinner) append("D ")
                if (meal.extraMeals > 0.0) append("+${meal.extraMeals}E")
            }.trim()
            sb.appendLine("Meal,$date,MEAL,${escapeCsv(detail)},${meal.totalMeals},${escapeCsv(meal.note)}")
        }
        for (cash in messCash) {
            val date = LocalDate.ofEpochDay(cash.dateEpochDay)
            sb.appendLine("MessCash,$date,${cash.type.name},Mess,${cash.amount},${escapeCsv(cash.note)}")
        }
        for (entry in savings) {
            val date = LocalDate.ofEpochDay(entry.dateEpochDay)
            sb.appendLine("Savings,$date,${entry.type.name},Goal#${entry.goalId ?: "General"},${entry.amount},${escapeCsv(entry.note)}")
        }
        for (loan in loans) {
            val date = LocalDate.ofEpochDay(loan.dateEpochDay)
            sb.appendLine("Loan,$date,${loan.type.name},${escapeCsv(loan.personName)},${loan.remainingAmount}/${loan.amount},${escapeCsv(loan.note)}")
        }
        return sb.toString()
    }

    private fun escapeCsv(value: String): String {
        val clean = value.replace("\"", "\"\"").replace("\n", " ")
        return if (clean.contains(",") || clean.contains("\"")) "\"$clean\"" else clean
    }
}
