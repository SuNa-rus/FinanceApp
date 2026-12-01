package com.example.financeapp.data

import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class RoomTransactionRepository(
    private val dao: TransactionDao,
) : TransactionRepository {

    override fun observeTransactions(): Flow<List<Transaction>> = dao.observeAll().map { entities ->
        entities.map { entity ->
            Transaction(
                id = entity.id,
                amount = entity.amount,
                type = entity.type,
                description = entity.description,
            )
        }
    }

    override suspend fun add(transaction: Transaction) {
        dao.insert(
            TransactionEntity(
                id = transaction.id,
                amount = transaction.amount,
                type = transaction.type,
                description = transaction.description,
            ),
        )
    }
}
