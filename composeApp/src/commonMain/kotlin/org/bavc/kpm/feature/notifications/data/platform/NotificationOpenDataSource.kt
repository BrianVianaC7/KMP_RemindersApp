package org.bavc.kpm.feature.notifications.data.platform

import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class NotificationOpenDataSource {
    private val pending = MutableStateFlow<String?>(null)
    val opens: StateFlow<String?> = pending.asStateFlow()

    fun open(summaryId: String) {
        if (summaryId.isNotBlank()) pending.value = summaryId
    }

    fun acknowledge(summaryId: String) {
        pending.update { if (it == summaryId) null else it }
    }
}
