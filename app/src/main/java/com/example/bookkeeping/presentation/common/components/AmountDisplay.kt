package com.example.bookkeeping.presentation.common.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.example.bookkeeping.domain.model.Currency
import com.example.bookkeeping.domain.model.Currencies
import com.example.bookkeeping.domain.model.TransactionType
import com.example.bookkeeping.presentation.common.theme.ExpenseRed
import com.example.bookkeeping.presentation.common.theme.IncomeGreen

/**
 * 金额显示组件
 */
@Composable
fun AmountDisplay(
    amount: Long,
    currency: Currency = Currencies.CNY,
    type: TransactionType? = null,
    showSign: Boolean = false,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    fontWeight: FontWeight = FontWeight.Normal,
    modifier: Modifier = Modifier
) {
    val divisor = Math.pow(10.0, currency.decimalPlaces.toDouble()).toLong()
    val whole = amount / divisor
    val decimal = amount % divisor

    val formattedAmount = if (currency.decimalPlaces == 0) {
        "${currency.symbol}$whole"
    } else {
        "${currency.symbol}$whole.${decimal.toString().padStart(currency.decimalPlaces, '0')}"
    }

    val displayAmount = when {
        showSign && type == TransactionType.INCOME -> "+$formattedAmount"
        showSign && type == TransactionType.EXPENSE -> "-$formattedAmount"
        else -> formattedAmount
    }

    val color = when (type) {
        TransactionType.INCOME -> IncomeGreen
        TransactionType.EXPENSE -> ExpenseRed
        else -> Color.Unspecified
    }

    Text(
        text = displayAmount,
        style = style,
        fontWeight = fontWeight,
        color = color,
        modifier = modifier
    )
}
