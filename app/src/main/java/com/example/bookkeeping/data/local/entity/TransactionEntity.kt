package com.example.bookkeeping.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.bookkeeping.domain.model.TransactionType

/**
 * 交易记录实体
 */
@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("categoryId"),
        Index("date"),
        Index("type"),
        Index("currencyCode")
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Long,                // 金额 (最小货币单位，如分)
    val type: TransactionType,       // 交易类型
    val categoryId: Long?,           // 分类ID
    val note: String = "",           // 备注
    val date: Long,                  // 日期 (epoch day)
    val currencyCode: String = "CNY", // 货币代码
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
