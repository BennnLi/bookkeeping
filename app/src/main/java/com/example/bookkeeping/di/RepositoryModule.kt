package com.example.bookkeeping.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.example.bookkeeping.data.local.dao.BudgetDao
import com.example.bookkeeping.data.local.dao.CategoryDao
import com.example.bookkeeping.data.local.dao.CurrencyDao
import com.example.bookkeeping.data.local.dao.TransactionDao
import com.example.bookkeeping.data.repository.BudgetRepository
import com.example.bookkeeping.data.repository.CategoryRepository
import com.example.bookkeeping.data.repository.CurrencyRepository
import com.example.bookkeeping.data.repository.SettingsRepository
import com.example.bookkeeping.data.repository.StatisticsRepository
import com.example.bookkeeping.data.repository.TransactionRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideTransactionRepository(
        transactionDao: TransactionDao,
        categoryDao: CategoryDao
    ): TransactionRepository {
        return TransactionRepository(transactionDao, categoryDao)
    }

    @Provides
    @Singleton
    fun provideCategoryRepository(
        categoryDao: CategoryDao
    ): CategoryRepository {
        return CategoryRepository(categoryDao)
    }

    @Provides
    @Singleton
    fun provideBudgetRepository(
        budgetDao: BudgetDao,
        categoryDao: CategoryDao,
        transactionRepository: TransactionRepository
    ): BudgetRepository {
        return BudgetRepository(budgetDao, categoryDao, transactionRepository)
    }

    @Provides
    @Singleton
    fun provideCurrencyRepository(
        currencyDao: CurrencyDao
    ): CurrencyRepository {
        return CurrencyRepository(currencyDao)
    }

    @Provides
    @Singleton
    fun provideStatisticsRepository(
        transactionDao: TransactionDao
    ): StatisticsRepository {
        return StatisticsRepository(transactionDao)
    }

    @Provides
    @Singleton
    fun provideSettingsRepository(
        dataStore: DataStore<Preferences>
    ): SettingsRepository {
        return SettingsRepository(dataStore)
    }
}
