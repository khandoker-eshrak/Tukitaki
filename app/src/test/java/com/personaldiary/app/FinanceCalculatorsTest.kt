package com.personaldiary.app

import com.personaldiary.app.data.AccountType
import com.personaldiary.app.data.FinanceCalculators
import com.personaldiary.app.data.LoanEntity
import com.personaldiary.app.data.LoanType
import com.personaldiary.app.data.MealEntryEntity
import com.personaldiary.app.data.MessCashEntryEntity
import com.personaldiary.app.data.MessCashType
import com.personaldiary.app.data.SavingsEntryEntity
import com.personaldiary.app.data.SavingsEntryType
import com.personaldiary.app.data.TransactionEntity
import com.personaldiary.app.data.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test

class FinanceCalculatorsTest {

    @Test
    fun summarizeMonth_calculatesAccountsEarningsExpensesAndSavings() {
        val transactions = listOf(
            TransactionEntity(
                type = TransactionType.EARNING,
                amount = 15000.0,
                category = "Salary",
                account = AccountType.BKASH,
                dateEpochDay = 20000L
            ),
            TransactionEntity(
                type = TransactionType.EARNING,
                amount = 10000.0,
                category = "Tuition",
                account = AccountType.CASH,
                dateEpochDay = 20000L
            ),
            TransactionEntity(
                type = TransactionType.EXPENSE,
                amount = 3000.0,
                category = "Mess",
                account = AccountType.BKASH,
                dateEpochDay = 20001L
            ),
            TransactionEntity(
                type = TransactionType.EXPENSE,
                amount = 2000.0,
                category = "Travel",
                account = AccountType.NAGAD,
                dateEpochDay = 20002L
            )
        )
        val savings = listOf(
            SavingsEntryEntity(goalId = 1L, type = SavingsEntryType.DEPOSIT, amount = 6000.0, dateEpochDay = 20003L),
            SavingsEntryEntity(goalId = 1L, type = SavingsEntryType.WITHDRAWAL, amount = 1000.0, dateEpochDay = 20004L)
        )

        val loans = listOf(
            LoanEntity(type = LoanType.GIVEN, personName = "Rahim", amount = 2000.0, paidAmount = 500.0, dateEpochDay = 20000L),
            LoanEntity(type = LoanType.TAKEN, personName = "Karim", amount = 1200.0, paidAmount = 200.0, dateEpochDay = 20001L)
        )

        val summary = FinanceCalculators.summarizeMonth(transactions, savings, loans)

        assertEquals(25000.0, summary.totalEarnings, 0.01)
        assertEquals(5000.0, summary.totalExpenses, 0.01)
        // Base (20000) - netSavings (5000) + toRepay (1000) - toReceive (1500) = 14500
        assertEquals(14500.0, summary.netBalance, 0.01)
        assertEquals(5000.0, summary.monthlyNetSavings, 0.01)
        assertEquals(20.0, summary.savingsRatePercent, 0.01)

        val bkash = summary.accountSummaries.first { it.account == AccountType.BKASH }
        assertEquals(12000.0, bkash.net, 0.01)
        val nagad = summary.accountSummaries.first { it.account == AccountType.NAGAD }
        assertEquals(-2000.0, nagad.net, 0.01)
    }

    @Test
    fun summarizeMessMonth_calculatesDecimalMealsAndDepositCashout() {
        val meals = listOf(
            MealEntryEntity(dateEpochDay = 20000L, lunch = true, dinner = true, extraMeals = 0.5),
            MealEntryEntity(dateEpochDay = 20001L, lunch = false, dinner = true, extraMeals = 1.5)
        )
        val cashEntries = listOf(
            MessCashEntryEntity(type = MessCashType.DEPOSIT, amount = 2500.0, dateEpochDay = 20000L),
            MessCashEntryEntity(type = MessCashType.CASHOUT, amount = 400.0, dateEpochDay = 20001L)
        )

        val messSummary = FinanceCalculators.summarizeMessMonth(meals, cashEntries)
        assertEquals(5.0, messSummary.myTotalMeals, 0.01)
        assertEquals(1, messSummary.lunchCount)
        assertEquals(2, messSummary.dinnerCount)
        assertEquals(2.0, messSummary.extraMealsTotal, 0.01)
        assertEquals(2500.0, messSummary.totalDeposit, 0.01)
        assertEquals(400.0, messSummary.totalCashout, 0.01)
        assertEquals(2100.0, messSummary.messBalance, 0.01)
    }

    @Test
    fun summarizeLoans_calculatesGivenAndTakenRemaining() {
        val loans = listOf(
            LoanEntity(type = LoanType.GIVEN, personName = "Rahim", amount = 2000.0, paidAmount = 500.0, dateEpochDay = 20000L),
            LoanEntity(type = LoanType.TAKEN, personName = "Karim", amount = 1200.0, paidAmount = 200.0, dateEpochDay = 20001L),
            LoanEntity(type = LoanType.GIVEN, personName = "Hasan", amount = 500.0, paidAmount = 500.0, dateEpochDay = 20002L, isSettled = true)
        )

        val summary = FinanceCalculators.summarizeLoans(loans)
        assertEquals(1500.0, summary.totalToReceive, 0.01)
        assertEquals(1000.0, summary.totalToRepay, 0.01)
        assertEquals(500.0, summary.netLoanPosition, 0.01)
    }
}
