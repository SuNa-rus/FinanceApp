package com.example.financeapp.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class TransactionTest {

    @Test
    fun incomeHasPositiveSignedAmount() {
        val transaction = Transaction(
            amount = 1000,
            type = TransactionType.INCOME,
            description = "Income",
        )

        assertEquals(1000L, transaction.signedAmount)
    }

    @Test
    fun expenseHasNegativeSignedAmount() {
        val transaction = Transaction(
            amount = 250,
            type = TransactionType.EXPENSE,
            description = "Expense",
        )

        assertEquals(-250L, transaction.signedAmount)
    }

    @Test
    fun balanceDoesNotOverflowInt() {
        val transactions = listOf(
            Transaction(
                amount = Int.MAX_VALUE,
                type = TransactionType.INCOME,
                description = "Income 1",
            ),
            Transaction(
                amount = Int.MAX_VALUE,
                type = TransactionType.INCOME,
                description = "Income 2",
            ),
            Transaction(
                amount = 1,
                type = TransactionType.EXPENSE,
                description = "Expense",
            ),
        )

        val balance = transactions.sumOf(Transaction::signedAmount)

        assertEquals(4_294_967_293L, balance)
    }
}
