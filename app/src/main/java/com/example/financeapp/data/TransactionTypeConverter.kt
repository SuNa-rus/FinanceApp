package com.example.financeapp.data

import androidx.room.TypeConverter
import com.example.financeapp.domain.TransactionType

internal class TransactionTypeConverter {
    @TypeConverter
    fun fromStoredValue(value: String): TransactionType = TransactionType.valueOf(value)

    @TypeConverter
    fun toStoredValue(type: TransactionType): String = type.name
}
