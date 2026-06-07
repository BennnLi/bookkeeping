package com.example.bookkeeping.data.repository

import com.example.bookkeeping.data.local.dao.CategoryDao
import com.example.bookkeeping.data.local.entity.CategoryEntity
import com.example.bookkeeping.domain.model.Category
import com.example.bookkeeping.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 分类仓库
 */
@Singleton
class CategoryRepository @Inject constructor(
    private val categoryDao: CategoryDao
) {
    fun getCategoriesByType(type: TransactionType): Flow<List<Category>> {
        return categoryDao.getCategoriesByType(type).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun getAllCategories(): Flow<List<Category>> {
        return categoryDao.getAllCategories().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun getCategoryById(id: Long): Category? {
        return categoryDao.getCategoryById(id)?.toDomain()
    }

    suspend fun getCategoriesByIds(ids: List<Long>): List<Category> {
        return categoryDao.getCategoriesByIds(ids).map { it.toDomain() }
    }

    suspend fun insert(category: Category): Long {
        return categoryDao.insert(category.toEntity())
    }

    suspend fun insertAll(categories: List<Category>) {
        categoryDao.insertAll(categories.map { it.toEntity() })
    }

    suspend fun update(category: Category) {
        categoryDao.update(category.toEntity())
    }

    suspend fun delete(category: Category) {
        categoryDao.delete(category.toEntity())
    }

    suspend fun deleteById(id: Long) {
        categoryDao.deleteById(id)
    }

    suspend fun deleteAllCustom() {
        categoryDao.deleteAllCustom()
    }

    suspend fun getCount(): Int {
        return categoryDao.getCount()
    }

    // 扩展函数：Entity 转 Domain
    private fun CategoryEntity.toDomain(): Category {
        return Category(
            id = id,
            name = name,
            icon = icon,
            color = color,
            type = type,
            isPredefined = isPredefined,
            sortOrder = sortOrder
        )
    }

    // 扩展函数：Domain 转 Entity
    private fun Category.toEntity(): CategoryEntity {
        return CategoryEntity(
            id = id,
            name = name,
            icon = icon,
            color = color,
            type = type,
            isPredefined = isPredefined,
            sortOrder = sortOrder
        )
    }
}
