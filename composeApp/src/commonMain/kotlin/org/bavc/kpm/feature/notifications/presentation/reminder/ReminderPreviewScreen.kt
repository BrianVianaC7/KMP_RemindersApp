package org.bavc.kpm.feature.notifications.presentation.reminder

import androidx.compose.runtime.Composable
import org.bavc.kpm.feature.notifications.domain.model.ReminderPreview

@Composable
fun ReminderPreviewScreen(onClose: () -> Unit) {
    ReminderScreen(
        summaryId = ReminderPreview.SUMMARY_ID,
        title = "",
        isPreview = true,
        onClose = onClose,
        onOpenSummary = {},
    )
}
