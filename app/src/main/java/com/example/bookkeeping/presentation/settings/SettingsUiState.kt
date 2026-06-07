package com.example.bookkeeping.presentation.settings

/**
 * 设置页面 UI 状态
 */
data class SettingsUiState(
    val defaultCurrency: String = "CNY - 人民币",
    val isDarkMode: Boolean = false,
    val appVersion: String = "1.0.0",
    val isLoading: Boolean = false
)
