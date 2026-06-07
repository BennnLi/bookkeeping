package com.example.bookkeeping.domain.model

/**
 * 交易分类
 */
data class Category(
    val id: Long = 0,
    val name: String,
    val icon: String,        // Material icon name
    val color: Long,         // ARGB color
    val type: TransactionType,
    val isPredefined: Boolean = false,
    val sortOrder: Int = 0
)

/**
 * 预置分类
 */
object PredefinedCategories {
    // 支出分类
    val dining = Category(1, "餐饮", "restaurant", 0xFFE53935, TransactionType.EXPENSE, true, 0)
    val transport = Category(2, "交通", "directions_car", 0xFF1E88E5, TransactionType.EXPENSE, true, 1)
    val shopping = Category(3, "购物", "shopping_bag", 0xFFFF8F00, TransactionType.EXPENSE, true, 2)
    val housing = Category(4, "住房", "home", 0xFF43A047, TransactionType.EXPENSE, true, 3)
    val entertainment = Category(5, "娱乐", "sports_esports", 0xFF8E24AA, TransactionType.EXPENSE, true, 4)
    val medical = Category(6, "医疗", "local_hospital", 0xFFE53935, TransactionType.EXPENSE, true, 5)
    val education = Category(7, "教育", "school", 0xFF3949AB, TransactionType.EXPENSE, true, 6)
    val communication = Category(8, "通讯", "phone", 0xFF00ACC1, TransactionType.EXPENSE, true, 7)
    val clothing = Category(9, "服饰", "checkroom", 0xFFD81B60, TransactionType.EXPENSE, true, 8)
    val daily = Category(10, "日用", "shopping_cart", 0xFF757575, TransactionType.EXPENSE, true, 9)

    // 收入分类
    val salary = Category(11, "工资", "payments", 0xFF43A047, TransactionType.INCOME, true, 0)
    val parttime = Category(12, "兼职", "work", 0xFF1E88E5, TransactionType.INCOME, true, 1)
    val investment = Category(13, "投资", "trending_up", 0xFFFF8F00, TransactionType.INCOME, true, 2)
    val gift = Category(14, "红包", "card_giftcard", 0xFFE53935, TransactionType.INCOME, true, 3)
    val other = Category(15, "其他", "more_horiz", 0xFF757575, TransactionType.INCOME, true, 4)

    val expenseCategories = listOf(dining, transport, shopping, housing, entertainment, medical, education, communication, clothing, daily)
    val incomeCategories = listOf(salary, parttime, investment, gift, other)
    val all = expenseCategories + incomeCategories
}
