package com.personaldiary.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class TransactionType {
    EXPENSE,
    EARNING
}

enum class AccountType(val label: String) {
    CASH("Cash"),
    BKASH("Bkash (MFS)"),
    NAGAD("Nagad (MFS)")
}

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: TransactionType
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: TransactionType,
    val amount: Double,
    val category: String,
    val account: AccountType = AccountType.CASH,
    val dateEpochDay: Long,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "meal_entries")
data class MealEntryEntity(
    @PrimaryKey val dateEpochDay: Long,
    val lunch: Boolean = false,
    val dinner: Boolean = false,
    val extraMeals: Double = 0.0,
    val note: String = ""
) {
    val totalMeals: Double
        get() = (if (lunch) 1.0 else 0.0) +
            (if (dinner) 1.0 else 0.0) +
            extraMeals.coerceAtLeast(0.0)
}

enum class MessCashType {
    DEPOSIT,
    CASHOUT
}

@Entity(tableName = "mess_cash_entries")
data class MessCashEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: MessCashType,
    val amount: Double,
    val dateEpochDay: Long,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val targetAmount: Double,
    val createdAt: Long = System.currentTimeMillis()
)

enum class SavingsEntryType {
    DEPOSIT,
    WITHDRAWAL
}

@Entity(
    tableName = "savings_entries",
    foreignKeys = [
        ForeignKey(
            entity = SavingsGoalEntity::class,
            parentColumns = ["id"],
            childColumns = ["goalId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("goalId")]
)
data class SavingsEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: Long? = null,
    val type: SavingsEntryType,
    val amount: Double,
    val dateEpochDay: Long,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

enum class LoanType {
    TAKEN, // I borrowed money (I owe)
    GIVEN  // Someone borrowed from me (They owe me)
}

@Entity(tableName = "loans")
data class LoanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: LoanType,
    val personName: String,
    val amount: Double,
    val paidAmount: Double = 0.0,
    val dateEpochDay: Long,
    val note: String = "",
    val isSettled: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val remainingAmount: Double
        get() = (amount - paidAmount).coerceAtLeast(0.0)
}

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
