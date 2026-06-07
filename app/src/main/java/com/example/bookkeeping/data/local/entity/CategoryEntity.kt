package com.example.bookkeeping.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.bookkeeping.domain.model.TransactionType

/**
 * 分类实体
 */
@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,                // 分类名称
    val icon: String,                // Material icon name
    val color: Long,                 // ARGB color
    val type: TransactionType,       // 收入/支出
    val isPredefined: Boolean = false, // 是否预置分类
    val sortOrder: Int = 0,          // 排序顺序
    val createdAt: Long = System.currentTimeMillis()
)
