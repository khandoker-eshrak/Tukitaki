package com.personaldiary.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY name ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(category: CategoryEntity): Long

    @Delete
    suspend fun delete(category: CategoryEntity)
}

@Dao
interface TransactionDao {
    @Query(
        "SELECT * FROM transactions WHERE dateEpochDay BETWEEN :startEpochDay AND :endEpochDay ORDER BY dateEpochDay DESC, createdAt DESC"
    )
    fun observeForRange(startEpochDay: Long, endEpochDay: Long): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY dateEpochDay DESC, createdAt DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(transaction: TransactionEntity): Long

    @Delete
    suspend fun delete(transaction: TransactionEntity)
}

@Dao
interface MealDao {
    @Query(
        "SELECT * FROM meal_entries WHERE dateEpochDay BETWEEN :startEpochDay AND :endEpochDay ORDER BY dateEpochDay DESC"
    )
    fun observeForRange(startEpochDay: Long, endEpochDay: Long): Flow<List<MealEntryEntity>>

    @Query("SELECT * FROM meal_entries ORDER BY dateEpochDay DESC")
    fun observeAll(): Flow<List<MealEntryEntity>>

    @Query("SELECT * FROM meal_entries WHERE dateEpochDay = :dateEpochDay LIMIT 1")
    fun observeByDate(dateEpochDay: Long): Flow<MealEntryEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: MealEntryEntity)

    @Query("DELETE FROM meal_entries WHERE dateEpochDay = :dateEpochDay")
    suspend fun deleteByDate(dateEpochDay: Long)
}

@Dao
interface MessCashDao {
    @Query(
        "SELECT * FROM mess_cash_entries WHERE dateEpochDay BETWEEN :startEpochDay AND :endEpochDay ORDER BY dateEpochDay DESC, createdAt DESC"
    )
    fun observeForRange(startEpochDay: Long, endEpochDay: Long): Flow<List<MessCashEntryEntity>>

    @Query("SELECT * FROM mess_cash_entries ORDER BY dateEpochDay DESC, createdAt DESC")
    fun observeAll(): Flow<List<MessCashEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: MessCashEntryEntity): Long

    @Delete
    suspend fun delete(entry: MessCashEntryEntity)
}

@Dao
interface SavingsDao {
    @Query("SELECT * FROM savings_goals ORDER BY createdAt ASC")
    fun observeGoals(): Flow<List<SavingsGoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGoal(goal: SavingsGoalEntity): Long

    @Delete
    suspend fun deleteGoal(goal: SavingsGoalEntity)

    @Query("SELECT * FROM savings_entries ORDER BY dateEpochDay DESC, createdAt DESC")
    fun observeAllEntries(): Flow<List<SavingsEntryEntity>>

    @Query(
        "SELECT * FROM savings_entries WHERE dateEpochDay BETWEEN :startEpochDay AND :endEpochDay ORDER BY dateEpochDay DESC, createdAt DESC"
    )
    fun observeEntriesForRange(startEpochDay: Long, endEpochDay: Long): Flow<List<SavingsEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEntry(entry: SavingsEntryEntity): Long

    @Delete
    suspend fun deleteEntry(entry: SavingsEntryEntity)
}

@Dao
interface LoanDao {
    @Query("SELECT * FROM loans ORDER BY isSettled ASC, dateEpochDay DESC, createdAt DESC")
    fun observeAll(): Flow<List<LoanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(loan: LoanEntity): Long

    @Delete
    suspend fun delete(loan: LoanEntity)
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(note: NoteEntity): Long

    @Delete
    suspend fun delete(note: NoteEntity)
}

@Dao
interface TodoDao {
    @Query("SELECT * FROM todos ORDER BY isDone ASC, createdAt DESC")
    fun observeAll(): Flow<List<TodoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(todo: TodoEntity): Long

    @Delete
    suspend fun delete(todo: TodoEntity)
}
