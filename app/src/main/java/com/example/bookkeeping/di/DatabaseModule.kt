package com.example.bookkeeping.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.bookkeeping.data.local.BookkeepingDatabase
import com.example.bookkeeping.data.local.dao.BudgetDao
import com.example.bookkeeping.data.local.dao.CategoryDao
import com.example.bookkeeping.data.local.dao.CurrencyDao
import com.example.bookkeeping.data.local.dao.TransactionDao
import com.example.bookkeeping.data.local.database.PredefinedData
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        categoryDaoProvider: Provider<CategoryDao>,
        currencyDaoProvider: Provider<CurrencyDao>
    ): BookkeepingDatabase {
        return Room.databaseBuilder(
            context,
            BookkeepingDatabase::class.java,
            "bookkeeping_database"
        )
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    // 插入预置数据
                    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                        val categoryDao = categoryDaoProvider.get()
                        val currencyDao = currencyDaoProvider.get()

                        // 插入预置分类
                        val categories = PredefinedData.getPredefinedCategories()
                        categoryDao.insertAll(categories)

                        // 插入预置汇率
                        val exchangeRates = PredefinedData.getPredefinedExchangeRates()
                        currencyDao.insertRates(exchangeRates)
                    }
                }
            })
            .build()
    }

    @Provides
    fun provideTransactionDao(database: BookkeepingDatabase): TransactionDao {
        return database.transactionDao()
    }

    @Provides
    fun provideCategoryDao(database: BookkeepingDatabase): CategoryDao {
        return database.categoryDao()
    }

    @Provides
    fun provideBudgetDao(database: BookkeepingDatabase): BudgetDao {
        return database.budgetDao()
    }

    @Provides
    fun provideCurrencyDao(database: BookkeepingDatabase): CurrencyDao {
        return database.currencyDao()
    }
}
