package com.example.bookkeeping.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookkeeping.data.repository.BudgetRepository
import com.example.bookkeeping.data.repository.SettingsRepository
import com.example.bookkeeping.data.repository.TransactionRepository
import com.example.bookkeeping.domain.model.Currencies
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 设置页面 ViewModel
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val budgetRepository: BudgetRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            settingsRepository.defaultCurrency.collect { currencyCode ->
                val currency = Currencies.getByCode(currencyCode)
                _uiState.update { state ->
                    state.copy(
                        defaultCurrency = "${currency?.code} - ${currency?.name}"
                    )
                }
            }
        }

        viewModelScope.launch {
            settingsRepository.isDarkMode.collect { isDark ->
                _uiState.update { it.copy(isDarkMode = isDark) }
            }
        }
    }

    fun onDarkModeChange(enabled: Boolean) {
        _uiState.update { it.copy(isDarkMode = enabled) }
        viewModelScope.launch {
            settingsRepository.saveDarkMode(enabled)
        }
    }

    fun onDefaultCurrencyChange(currencyCode: String) {
        val currency = Currencies.getByCode(currencyCode)
        _uiState.update { state ->
            state.copy(defaultCurrency = "${currency?.code} - ${currency?.name}")
        }
        viewModelScope.launch {
            settingsRepository.saveDefaultCurrency(currencyCode)
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            transactionRepository.deleteAll()
            budgetRepository.deleteAll()
        }
    }
}
