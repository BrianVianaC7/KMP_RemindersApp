package org.bavc.kpm.feature.notifications.presentation

import androidx.compose.runtime.Composable
import org.bavc.kpm.feature.notifications.data.platform.IosAlarmBridgeRegistry

@Composable
actual fun rememberNotificationPermissionRequest(onResult: () -> Unit): () -> Unit = {
    IosAlarmBridgeRegistry.bridge?.requestPermission(onResult) ?: onResult()
}
