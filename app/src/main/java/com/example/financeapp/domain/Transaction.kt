package com.example.financeapp.domain

data class Transaction(
    val id: Long = 0L,
    val amount: Int,
    val type: TransactionType,
    val description: String,
) {
    init {
        require(amount > 0)
    }

    val signedAmount: Long
        get() = when (type) {
            TransactionType.INCOME -> amount.toLong()
            TransactionType.EXPENSE -> -amount.toLong()
        }
}
