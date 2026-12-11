package org.bavc.kpm.feature.notifications.presentation

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import org.bavc.kpm.MainActivity
import org.bavc.kpm.feature.notifications.data.platform.AndroidNotificationsPlatformDataSource
import org.bavc.kpm.feature.notifications.presentation.reminder.ReminderScreen
import org.bavc.kpm.core.presentation.theme.TobixTheme

class ReminderActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        }
        val summaryId = intent.getStringExtra(AndroidNotificationsPlatformDataSource.SUMMARY_ID_EXTRA)
        if (summaryId.isNullOrBlank()) {
            finish()
            return
        }
        setContent {
            TobixTheme {
                ReminderScreen(
                    summaryId = summaryId,
                    title = intent.getStringExtra(AndroidNotificationsPlatformDataSource.TITLE_EXTRA).orEmpty(),
                    onClose = { finish() },
                    onOpenSummary = { id ->
                        startActivity(Intent(this, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            putExtra(AndroidNotificationsPlatformDataSource.SUMMARY_ID_EXTRA, id)
                        })
                        finish()
                    },
                )
            }
        }
    }
}
