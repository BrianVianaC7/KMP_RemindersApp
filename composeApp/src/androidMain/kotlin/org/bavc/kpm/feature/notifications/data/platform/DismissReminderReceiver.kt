package org.bavc.kpm.feature.notifications.data.platform

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import org.bavc.kpm.feature.notifications.domain.usecase.DismissReminderUseCase
import org.koin.mp.KoinPlatform

class DismissReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        intent.getStringExtra(AndroidNotificationsPlatformDataSource.SUMMARY_ID_EXTRA)?.let {
            KoinPlatform.getKoin().get<DismissReminderUseCase>()(it)
        }
    }
}
