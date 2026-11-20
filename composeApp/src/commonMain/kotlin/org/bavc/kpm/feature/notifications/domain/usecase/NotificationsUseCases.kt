package org.bavc.kpm.feature.notifications.domain.usecase

data class NotificationsUseCases(
    val getPermission: GetNotificationPermissionUseCase,
    val markPermissionPrompted: MarkNotificationPermissionPromptedUseCase,
    val schedule: ScheduleNotificationsUseCase,
    val observeOpens: ObserveNotificationOpensUseCase,
    val acknowledgeOpen: AcknowledgeNotificationOpenUseCase,
    val runCycle: RunSummaryNotificationCycleUseCase,
)
