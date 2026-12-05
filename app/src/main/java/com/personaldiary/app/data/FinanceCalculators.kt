package com.personaldiary.app.data

data class CategoryTotal(
    val category: String,
    val amount: Double,
    val share: Float
)

data class AccountSummary(
    val account: AccountType,
    val earnings: Double,
    val expenses: Double
) {
    val net: Double get() = earnings - expenses
}

data class MonthlyFinancialSummary(
    val totalEarnings: Double,
    val totalExpenses: Double,
    val netBalance: Double,
    val monthlyNetSavings: Double,
    val savingsRatePercent: Double,
    val expenseBreakdown: List<CategoryTotal>,
    val accountSummaries: List<AccountSummary>
)

data class MessMonthlySummary(
    val myTotalMeals: Double,
    val lunchCount: Int,
    val dinnerCount: Int,
    val extraMealsTotal: Double,
    val totalDeposit: Double,
    val totalCashout: Double
) {
    val messBalance: Double get() = totalDeposit - totalCashout
}

data class LoanSummary(
    val totalToReceive: Double, // GIVEN remaining
    val totalToRepay: Double    // TAKEN remaining
) {
    val netLoanPosition: Double get() = totalToReceive - totalToRepay
}

object FinanceCalculators {
    fun summarizeMonth(
        transactions: List<TransactionEntity>,
        savingsEntries: List<SavingsEntryEntity>,
        loans: List<LoanEntity> = emptyList()
    ): MonthlyFinancialSummary {
        var earnings = 0.0
        var expenses = 0.0
        val categoryTotals = linkedMapOf<String, Double>()
        val accountEarnings = mutableMapOf<AccountType, Double>()
        val accountExpenses = mutableMapOf<AccountType, Double>()

        for (tx in transactions) {
            when (tx.type) {
                TransactionType.EARNING -> {
                    earnings += tx.amount
                    accountEarnings[tx.account] = (accountEarnings[tx.account] ?: 0.0) + tx.amount
                }
                TransactionType.EXPENSE -> {
                    expenses += tx.amount
                    categoryTotals[tx.category] = (categoryTotals[tx.category] ?: 0.0) + tx.amount
                    accountExpenses[tx.account] = (accountExpenses[tx.account] ?: 0.0) + tx.amount
                }
            }
        }

        var netSavings = 0.0
        for (entry in savingsEntries) {
            when (entry.type) {
                SavingsEntryType.DEPOSIT -> netSavings += entry.amount
                SavingsEntryType.WITHDRAWAL -> netSavings -= entry.amount
            }
        }

        val loanSummary = summarizeLoans(loans)
        // Taking a loan adds cash (+totalToRepay); giving a loan reduces cash (-totalToReceive);
        // depositing to savings moves cash out (-netSavings); withdrawing brings cash back (+).
        val mergedNetBalance = (earnings - expenses) - netSavings + loanSummary.totalToRepay - loanSummary.totalToReceive

        val breakdown = categoryTotals.entries
            .sortedByDescending { it.value }
            .map { (category, amount) ->
                val share = if (expenses > 0.0) (amount / expenses).toFloat().coerceIn(0f, 1f) else 0f
                CategoryTotal(category = category, amount = amount, share = share)
            }

        val accounts = AccountType.entries.map { acc ->
            AccountSummary(
                account = acc,
                earnings = accountEarnings[acc] ?: 0.0,
                expenses = accountExpenses[acc] ?: 0.0
            )
        }

        val savingsRate = if (earnings > 0.0) (netSavings / earnings) * 100.0 else 0.0

        return MonthlyFinancialSummary(
            totalEarnings = earnings,
            totalExpenses = expenses,
            netBalance = mergedNetBalance,
            monthlyNetSavings = netSavings,
            savingsRatePercent = savingsRate,
            expenseBreakdown = breakdown,
            accountSummaries = accounts
        )
    }

    fun summarizeMessMonth(
        meals: List<MealEntryEntity>,
        cashEntries: List<MessCashEntryEntity>
    ): MessMonthlySummary {
        var lunches = 0
        var dinners = 0
        var extra = 0.0

        for (meal in meals) {
            if (meal.lunch) lunches++
            if (meal.dinner) dinners++
            extra += meal.extraMeals.coerceAtLeast(0.0)
        }

        var deposit = 0.0
        var cashout = 0.0
        for (entry in cashEntries) {
            when (entry.type) {
                MessCashType.DEPOSIT -> deposit += entry.amount
                MessCashType.CASHOUT -> cashout += entry.amount
            }
        }

        return MessMonthlySummary(
            myTotalMeals = lunches + dinners + extra,
            lunchCount = lunches,
            dinnerCount = dinners,
            extraMealsTotal = extra,
            totalDeposit = deposit,
            totalCashout = cashout
        )
    }

    fun summarizeLoans(loans: List<LoanEntity>): LoanSummary {
        var toReceive = 0.0
        var toRepay = 0.0
        for (loan in loans) {
            if (!loan.isSettled) {
                when (loan.type) {
                    LoanType.GIVEN -> toReceive += loan.remainingAmount
                    LoanType.TAKEN -> toRepay += loan.remainingAmount
                }
            }
        }
        return LoanSummary(totalToReceive = toReceive, totalToRepay = toRepay)
    }

    fun totalSavingsBalance(entries: List<SavingsEntryEntity>): Double {
        return entries.sumOf { entry ->
            when (entry.type) {
                SavingsEntryType.DEPOSIT -> entry.amount
                SavingsEntryType.WITHDRAWAL -> -entry.amount
            }
        }
    }

    fun goalProgressAmount(goalId: Long, entries: List<SavingsEntryEntity>): Double {
        return entries
            .filter { it.goalId == goalId }
            .sumOf { entry ->
                when (entry.type) {
                    SavingsEntryType.DEPOSIT -> entry.amount
                    SavingsEntryType.WITHDRAWAL -> -entry.amount
                }
            }
            .coerceAtLeast(0.0)
    }
}
