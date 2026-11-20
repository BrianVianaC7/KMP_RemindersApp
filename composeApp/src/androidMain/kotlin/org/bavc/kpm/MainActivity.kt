package org.bavc.kpm

import android.content.Intent
import org.bavc.kpm.feature.notifications.domain.usecase.DismissReminderUseCase
import org.bavc.kpm.feature.notifications.data.platform.AndroidNotificationsPlatformDataSource
import org.bavc.kpm.feature.notifications.data.platform.NotificationOpenDataSource
import org.koin.mp.KoinPlatform
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        handleNotification(intent)

        setContent {
            App()
        }
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotification(intent)
    }

    private fun handleNotification(intent: Intent?) {
        intent?.getStringExtra(AndroidNotificationsPlatformDataSource.SUMMARY_ID_EXTRA)?.let { summaryId ->
            KoinPlatform.getKoin().get<DismissReminderUseCase>()(summaryId)
            KoinPlatform.getKoin().get<NotificationOpenDataSource>().open(summaryId)
            intent.removeExtra(AndroidNotificationsPlatformDataSource.SUMMARY_ID_EXTRA)
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}