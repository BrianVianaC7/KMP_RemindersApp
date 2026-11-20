package org.bavc.kpm.feature.notifications.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.CancellationException
import org.bavc.kpm.feature.notifications.domain.model.NotificationCycleResult
import org.bavc.kpm.feature.notifications.domain.usecase.RunSummaryNotificationCycleUseCase
import org.koin.mp.KoinPlatform

class SummaryCycleWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result = try {
        when (KoinPlatform.getKoin().get<RunSummaryNotificationCycleUseCase>()()) {
            NotificationCycleResult.RETRY -> Result.retry()
            else -> Result.success()
        }
    } catch (exception: CancellationException) {
        throw exception
    } catch (_: Exception) {
        Result.retry()
    }
}
