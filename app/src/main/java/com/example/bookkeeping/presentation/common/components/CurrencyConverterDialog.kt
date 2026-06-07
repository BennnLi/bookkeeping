package com.example.bookkeeping.presentation.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.bookkeeping.domain.model.Currency
import com.example.bookkeeping.domain.model.Currencies

/**
 * 汇率转换对话框
 */
@Composable
fun CurrencyConverterDialog(
    onDismiss: () -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var fromCurrency by remember { mutableStateOf(Currencies.CNY) }
    var toCurrency by remember { mutableStateOf(Currencies.USD) }

    // 简单的汇率转换（实际应从 API 获取）
    val exchangeRate = remember(fromCurrency, toCurrency) {
        getExchangeRate(fromCurrency, toCurrency)
    }

    val convertedAmount = remember(amount, exchangeRate) {
        val amountValue = amount.toDoubleOrNull() ?: 0.0
        val result = amountValue * exchangeRate
        String.format("%.2f", result)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("汇率转换")
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // 金额输入
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("金额") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 源货币
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "从",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "${fromCurrency.symbol} ${fromCurrency.code}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 目标货币
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "到",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "${toCurrency.symbol} ${toCurrency.code}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 转换结果
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "结果",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "${toCurrency.symbol}$convertedAmount",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("关闭")
            }
        }
    )
}

/**
 * 获取汇率（简化版本，实际应从 API 获取）
 */
private fun getExchangeRate(from: Currency, to: Currency): Double {
    // 简化的汇率表
    val rates = mapOf(
        "CNY" to 1.0,
        "USD" to 0.14,
        "EUR" to 0.13,
        "GBP" to 0.11,
        "JPY" to 21.0,
        "KRW" to 185.0,
        "HKD" to 1.09,
        "TWD" to 4.45,
        "SGD" to 0.19,
        "AUD" to 0.21,
        "CAD" to 0.19
    )

    val fromRate = rates[from.code] ?: 1.0
    val toRate = rates[to.code] ?: 1.0

    return toRate / fromRate
}
