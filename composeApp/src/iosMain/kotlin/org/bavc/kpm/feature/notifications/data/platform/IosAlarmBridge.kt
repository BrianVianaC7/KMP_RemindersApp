package org.bavc.kpm.feature.notifications.data.platform

import org.koin.mp.KoinPlatform

// AlarmKit is a Swift framework. The app installs its adapter before initializing Koin.
interface IosAlarmBridge {
    fun getPermission(completion: (String) -> Unit)
    fun requestPermission(completion: () -> Unit)
    fun show(summaryId: String, title: String, completion: (String) -> Unit)
    fun cancelAll()
    fun dismiss(summaryId: String)
}

object IosAlarmBridgeRegistry {
    var bridge: IosAlarmBridge? = null
        private set

    fun install(bridge: IosAlarmBridge) { this.bridge = bridge }

    fun openSummary(summaryId: String) {
        KoinPlatform.getKoin().get<NotificationOpenDataSource>().open(summaryId)
    }
}
