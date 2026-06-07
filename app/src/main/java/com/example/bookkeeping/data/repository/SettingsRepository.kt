package com.example.bookkeeping.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 设置仓库
 */
@Singleton
class SettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        private val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")
        private val DEFAULT_CURRENCY_KEY = stringPreferencesKey("default_currency")
        private val EXCHANGE_RATE_API_KEY = stringPreferencesKey("exchange_rate_api_key")
    }

    /**
     * 获取深色模式设置
     */
    val isDarkMode: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[DARK_MODE_KEY] ?: false
    }

    /**
     * 获取默认货币
     */
    val defaultCurrency: Flow<String> = dataStore.data.map { preferences ->
        preferences[DEFAULT_CURRENCY_KEY] ?: "CNY"
    }

    /**
     * 获取汇率 API Key
     */
    val exchangeRateApiKey: Flow<String> = dataStore.data.map { preferences ->
        preferences[EXCHANGE_RATE_API_KEY] ?: ""
    }

    /**
     * 保存深色模式设置
     */
    suspend fun saveDarkMode(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[DARK_MODE_KEY] = enabled
        }
    }

    /**
     * 保存默认货币
     */
    suspend fun saveDefaultCurrency(currencyCode: String) {
        dataStore.edit { preferences ->
            preferences[DEFAULT_CURRENCY_KEY] = currencyCode
        }
    }

    /**
     * 保存汇率 API Key
     */
    suspend fun saveExchangeRateApiKey(apiKey: String) {
        dataStore.edit { preferences ->
            preferences[EXCHANGE_RATE_API_KEY] = apiKey
        }
    }
}
