package com.example.financeapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.financeapp.domain.TransactionType

@Entity(tableName = "transactions")
internal data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Int,
    val type: TransactionType,
    val description: String,
)
