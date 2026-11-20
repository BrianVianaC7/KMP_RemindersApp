@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package org.bavc.kpm.feature.notifications.data.platform

import kotlin.coroutines.resume
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.BackgroundTasks.BGAppRefreshTaskRequest
import platform.BackgroundTasks.BGTaskScheduler
import org.bavc.kpm.feature.notifications.domain.repository.NotificationsRepository
import platform.Foundation.NSUserDefaults
import platform.Foundation.NSDate
import platform.darwin.NSObject
import platform.UserNotifications.*
import org.bavc.kpm.feature.notifications.domain.model.NotificationPermission
import org.bavc.kpm.feature.notifications.domain.model.NotificationCycleResult
import org.bavc.kpm.feature.notifications.domain.model.SummaryNotification
import org.bavc.kpm.feature.notifications.domain.usecase.RunSummaryNotificationCycleUseCase
import org.koin.mp.KoinPlatform

class IosNotificationsPlatformDataSource(
    private val opens: NotificationOpenDataSource,
) : NotificationsPlatformDataSource {
    private val center = UNUserNotificationCenter.currentNotificationCenter()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val delegate = NotificationDelegate(opens)

    fun initialize() {
        center.delegate = delegate
        BGTaskScheduler.sharedScheduler.registerForTaskWithIdentifier(TASK_ID, usingQueue = null) { task ->
            if (task == null) return@registerForTaskWithIdentifier
            KoinPlatform.getKoin().get<NotificationsRepository>().schedule()
            val job = scope.launch {
                var success = false
                try {
                    success = KoinPlatform.getKoin().get<RunSummaryNotificationCycleUseCase>()() != NotificationCycleResult.RETRY
                } catch (exception: CancellationException) {
                    throw exception
                } catch (_: Exception) {
                    success = false
                } finally {
                    task.setTaskCompletedWithSuccess(success)
                }
            }
            task.expirationHandler = { job.cancel() }
        }
    }

    override suspend fun getPermission(): NotificationPermission = suspendCancellableCoroutine { continuation ->
        val bridge = IosAlarmBridgeRegistry.bridge
        if (bridge == null) {
            continuation.resume(NotificationPermission.DENIED)
        } else bridge.getPermission { status ->
            val permission = when (status) {
                "granted" -> NotificationPermission.GRANTED
                "notRequested" -> NotificationPermission.NOT_REQUESTED
                else -> NotificationPermission.DENIED
            }
            if (continuation.isActive) continuation.resume(permission)
        }
    }

    override fun dismiss(summaryId: String) {
        IosAlarmBridgeRegistry.bridge?.dismiss(summaryId)
    }

    override fun markPermissionPrompted() = Unit

    override fun schedule(intervalSeconds: Long) {
        BGTaskScheduler.sharedScheduler.getPendingTaskRequestsWithCompletionHandler { requests ->
            val settings = KoinPlatform.getKoin().get<NotificationsRepository>().getSettings()
            if (!settings.enabled || settings.frequency.intervalSeconds != intervalSeconds) return@getPendingTaskRequestsWithCompletionHandler
            if (requests.orEmpty().any { (it as? platform.BackgroundTasks.BGTaskRequest)?.identifier == TASK_ID } &&
                NSUserDefaults.standardUserDefaults.integerForKey("tobix_scheduled_interval") == intervalSeconds) {
                return@getPendingTaskRequestsWithCompletionHandler
            }
            BGTaskScheduler.sharedScheduler.cancelTaskRequestWithIdentifier(TASK_ID)
            val request = BGAppRefreshTaskRequest(identifier = TASK_ID)
            request.earliestBeginDate = NSDate(timeIntervalSinceReferenceDate = NSDate().timeIntervalSinceReferenceDate + intervalSeconds)
            if (BGTaskScheduler.sharedScheduler.submitTaskRequest(request, error = null)) {
                NSUserDefaults.standardUserDefaults.setInteger(intervalSeconds, forKey = "tobix_scheduled_interval")
            }
        }
    }

    override fun cancelSchedule() {
        BGTaskScheduler.sharedScheduler.cancelTaskRequestWithIdentifier(TASK_ID)
        IosAlarmBridgeRegistry.bridge?.cancelAll()
    }

    override suspend fun show(notification: SummaryNotification): Boolean {
        if (getPermission() != NotificationPermission.GRANTED) return false
        return suspendCancellableCoroutine { continuation ->
            IosAlarmBridgeRegistry.bridge?.show(notification.summaryId, notification.title) { result ->
                if (continuation.isActive) continuation.resume(result == "ok")
            } ?: continuation.resume(false)
        }
    }

    private class NotificationDelegate(private val opens: NotificationOpenDataSource) : NSObject(), UNUserNotificationCenterDelegateProtocol {
        override fun userNotificationCenter(
            center: UNUserNotificationCenter,
            willPresentNotification: UNNotification,
            withCompletionHandler: (UNNotificationPresentationOptions) -> Unit,
        ) {
            withCompletionHandler(UNNotificationPresentationOptionBanner or UNNotificationPresentationOptionSound or UNNotificationPresentationOptionList)
        }

        override fun userNotificationCenter(
            center: UNUserNotificationCenter,
            didReceiveNotificationResponse: UNNotificationResponse,
            withCompletionHandler: () -> Unit,
        ) {
            (didReceiveNotificationResponse.notification.request.content.userInfo["summaryId"] as? String)?.let(opens::open)
            withCompletionHandler()
        }
    }

    companion object {
        const val TASK_ID = "org.bavc.kpm.summary-refresh"
    }
}
