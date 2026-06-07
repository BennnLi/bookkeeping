package com.example.bookkeeping.worker

import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bookkeeping.BookkeepingApp
import com.example.bookkeeping.R
import com.example.bookkeeping.data.repository.BudgetRepository
import com.example.bookkeeping.data.repository.TransactionRepository
import com.example.bookkeeping.domain.model.TransactionType
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * 预算提醒 Worker
 */
@HiltWorker
class BudgetAlertWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val budgetRepository: BudgetRepository,
    private val transactionRepository: TransactionRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val yearMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"))
        val startDate = LocalDate.now().withDayOfMonth(1)
        val endDate = LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth())

        // 检查总预算
        val overallBudget = budgetRepository.getOverallBudget(yearMonth)
        if (overallBudget != null) {
            val totalExpense = transactionRepository.getTotalExpense(startDate, endDate)
            if (totalExpense > overallBudget.amountLimit) {
                sendNotification(
                    "预算超支提醒",
                    "您的总支出已超过预算限制"
                )
            }
        }

        return Result.success()
    }

    private fun sendNotification(title: String, message: String) {
        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notification = NotificationCompat.Builder(applicationContext, BookkeepingApp.CHANNEL_BUDGET)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
