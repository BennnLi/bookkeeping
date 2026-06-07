package com.example.bookkeeping.data.local.converter

import androidx.room.TypeConverter
import com.example.bookkeeping.domain.model.TransactionType

/**
 * Room 类型转换器
 */
class Converters {
    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)
}
