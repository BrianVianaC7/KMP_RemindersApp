package org.bavc.kpm.feature.notifications.di

import org.bavc.kpm.core.data.database.PortfolioDatabase
import org.bavc.kpm.feature.notifications.data.impl.NotificationsRepositoryImpl
import org.bavc.kpm.feature.notifications.data.impl.SummaryDeliveryRepositoryImpl
import org.bavc.kpm.feature.notifications.data.impl.SummaryPreparationRepositoryImpl
import org.bavc.kpm.feature.notifications.data.platform.NotificationOpenDataSource
import org.bavc.kpm.feature.notifications.data.source.SummaryPreparationDataSource
import org.bavc.kpm.feature.notifications.data.source.AnalysisSummaryPreparationDataSourceImpl
import org.bavc.kpm.feature.notifications.domain.repository.NotificationsRepository
import org.bavc.kpm.feature.notifications.domain.repository.SummaryDeliveryRepository
import org.bavc.kpm.feature.notifications.domain.repository.SummaryPreparationRepository
import org.bavc.kpm.feature.notifications.data.local.source.SummaryDeliveryLocalDataSource
import org.bavc.kpm.feature.notifications.data.local.source.RoomSummaryDeliveryLocalDataSourceImpl
import org.bavc.kpm.feature.notifications.domain.usecase.PrepareSummaryUseCase
import org.bavc.kpm.feature.notifications.domain.usecase.NotifyReadySummaryUseCase
import org.bavc.kpm.feature.notifications.domain.usecase.RunSummaryNotificationCycleUseCase
import org.bavc.kpm.feature.notifications.domain.usecase.GetNotificationPermissionUseCase
import org.bavc.kpm.feature.notifications.domain.usecase.MarkNotificationPermissionPromptedUseCase
import org.bavc.kpm.feature.notifications.domain.usecase.ScheduleNotificationsUseCase
import org.bavc.kpm.feature.notifications.domain.usecase.ObserveNotificationOpensUseCase
import org.bavc.kpm.feature.notifications.domain.usecase.AcknowledgeNotificationOpenUseCase
import org.bavc.kpm.feature.notifications.domain.usecase.NotificationsUseCases
import org.bavc.kpm.feature.notifications.presentation.NotificationsViewModel
import org.bavc.kpm.feature.notifications.domain.usecase.DismissReminderUseCase
import org.bavc.kpm.feature.notifications.presentation.reminder.ReminderViewModel
import org.bavc.kpm.feature.notifications.presentation.settings.ReminderSettingsViewModel
import org.bavc.kpm.feature.notifications.domain.usecase.ObserveReminderSettingsUseCase
import org.bavc.kpm.feature.notifications.domain.usecase.GetReminderSettingsOptionsUseCase
import org.bavc.kpm.feature.notifications.domain.usecase.UpdateReminderSettingsUseCase
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.bind
import org.koin.dsl.module

val notificationsModule = module {
    single { get<PortfolioDatabase>().summaryDeliveryDao() }
    singleOf(::NotificationOpenDataSource)
    singleOf(::NotificationsRepositoryImpl).bind<NotificationsRepository>()
    singleOf(::RoomSummaryDeliveryLocalDataSourceImpl).bind<SummaryDeliveryLocalDataSource>()
    singleOf(::SummaryDeliveryRepositoryImpl).bind<SummaryDeliveryRepository>()
    singleOf(::AnalysisSummaryPreparationDataSourceImpl).bind<SummaryPreparationDataSource>()
    singleOf(::SummaryPreparationRepositoryImpl).bind<SummaryPreparationRepository>()
    singleOf(::ObserveReminderSettingsUseCase)
    singleOf(::GetReminderSettingsOptionsUseCase)
    singleOf(::UpdateReminderSettingsUseCase)
    viewModel { ReminderSettingsViewModel(get(), get(), get(), get()) }
    singleOf(::DismissReminderUseCase)
    viewModel { ReminderViewModel(get()) }
    singleOf(::PrepareSummaryUseCase)
    singleOf(::NotifyReadySummaryUseCase)
    singleOf(::RunSummaryNotificationCycleUseCase)
    singleOf(::GetNotificationPermissionUseCase)
    singleOf(::MarkNotificationPermissionPromptedUseCase)
    singleOf(::ScheduleNotificationsUseCase)
    singleOf(::ObserveNotificationOpensUseCase)
    singleOf(::AcknowledgeNotificationOpenUseCase)
    singleOf(::NotificationsUseCases)
    viewModel { NotificationsViewModel(get()) }
}
