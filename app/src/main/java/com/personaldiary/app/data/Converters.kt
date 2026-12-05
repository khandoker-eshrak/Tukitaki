package com.personaldiary.app.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)

    @TypeConverter
    fun fromAccountType(value: AccountType): String = value.name

    @TypeConverter
    fun toAccountType(value: String): AccountType = AccountType.valueOf(value)

    @TypeConverter
    fun fromMessCashType(value: MessCashType): String = value.name

    @TypeConverter
    fun toMessCashType(value: String): MessCashType = MessCashType.valueOf(value)

    @TypeConverter
    fun fromSavingsEntryType(value: SavingsEntryType): String = value.name

    @TypeConverter
    fun toSavingsEntryType(value: String): SavingsEntryType = SavingsEntryType.valueOf(value)

    @TypeConverter
    fun fromLoanType(value: LoanType): String = value.name

    @TypeConverter
    fun toLoanType(value: String): LoanType = LoanType.valueOf(value)
}
