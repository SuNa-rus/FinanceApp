package com.example.financeapp

import android.app.Application
import com.example.financeapp.data.RoomTransactionRepository
import com.example.financeapp.data.TransactionDatabase
import com.example.financeapp.domain.TransactionRepository

class FinanceApplication : Application() {
    private val database by lazy {
        TransactionDatabase.open(this)
    }

    internal val repository: TransactionRepository by lazy {
        RoomTransactionRepository(database.transactionDao())
    }
}
