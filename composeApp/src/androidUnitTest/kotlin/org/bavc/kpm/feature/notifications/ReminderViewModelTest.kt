@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package org.bavc.kpm.feature.notifications

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.bavc.kpm.feature.notifications.domain.model.NotificationPermission
import org.bavc.kpm.feature.notifications.domain.model.SummaryNotification
import org.bavc.kpm.feature.notifications.domain.repository.NotificationsRepository
import org.bavc.kpm.feature.notifications.domain.usecase.DismissReminderUseCase
import org.bavc.kpm.feature.notifications.presentation.reminder.ReminderEffect
import org.bavc.kpm.feature.notifications.presentation.reminder.ReminderEvent
import org.bavc.kpm.feature.notifications.presentation.reminder.ReminderViewModel

class ReminderViewModelTest {
    @BeforeTest fun setUp() = Dispatchers.setMain(StandardTestDispatcher())
    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun repeatedStopAndOpenClicksDismissOnlyOnceAndCloseWithoutNavigation() = runTest {
        val repository = FakeRepository()
        val viewModel = ReminderViewModel(DismissReminderUseCase(repository))
        viewModel.onEvent(ReminderEvent.OnLoad("sample-3", "Resumen de ejemplo"))
        advanceUntilIdle()
        viewModel.onEvent(ReminderEvent.OnStopClick)
        viewModel.onEvent(ReminderEvent.OnStopClick)
        viewModel.onEvent(ReminderEvent.OnOpenSummaryClick)
        advanceUntilIdle()
        assertEquals(listOf("sample-3"), repository.dismissed)
        assertEquals(ReminderEffect.Close, viewModel.effect.first())
        assertTrue(viewModel.state.value.isClosing)
    }

    @Test
    fun openingTheSummaryDismissesTheAlarmBeforeSendingNavigation() = runTest {
        val repository = FakeRepository()
        val viewModel = ReminderViewModel(DismissReminderUseCase(repository))
        viewModel.onEvent(ReminderEvent.OnLoad("sample-3", "Resumen de ejemplo"))
        advanceUntilIdle()
        viewModel.onEvent(ReminderEvent.OnOpenSummaryClick)
        advanceUntilIdle()
        assertEquals(listOf("sample-3"), repository.dismissed)
        assertEquals(ReminderEffect.OpenSummary("sample-3"), viewModel.effect.first())
    }

    @Test
    fun clicksBeforeLoadingAnIdentifierDoNotDismissAnything() = runTest {
        val repository = FakeRepository()
        val viewModel = ReminderViewModel(DismissReminderUseCase(repository))
        viewModel.onEvent(ReminderEvent.OnStopClick)
        viewModel.onEvent(ReminderEvent.OnOpenSummaryClick)
        advanceUntilIdle()
        assertTrue(repository.dismissed.isEmpty())
    }

    @Test
    fun closingPreviewNeverDismissesAnActualAlarm() = runTest {
        val repository = FakeRepository()
        val viewModel = ReminderViewModel(DismissReminderUseCase(repository))
        viewModel.onEvent(ReminderEvent.OnLoad("tobix-reminder-test", "", isPreview = true))
        advanceUntilIdle()
        viewModel.onEvent(ReminderEvent.OnStopClick)
        advanceUntilIdle()
        assertEquals(ReminderEffect.Close, viewModel.effect.first())
        assertTrue(repository.dismissed.isEmpty())
    }

    private class FakeRepository : NotificationsRepository {
        val dismissed = mutableListOf<String>()
        override suspend fun getPermission() = NotificationPermission.GRANTED
        var reminderSettings = org.bavc.kpm.feature.notifications.domain.model.ReminderSettings()
        override fun getSettings() = reminderSettings
        override fun observeSettings() = flowOf(reminderSettings)
        override fun getSettingsOptions() = org.bavc.kpm.feature.notifications.domain.model.ReminderSettingsOptions(org.bavc.kpm.feature.notifications.domain.model.ReminderFrequency.entries.toList())
        override suspend fun updateSettings(settings: org.bavc.kpm.feature.notifications.domain.model.ReminderSettings) { reminderSettings = settings }
        override fun markPermissionPrompted() = Unit
        override fun dismiss(summaryId: String) { dismissed.add(summaryId) }
        override fun schedule() = Unit
        override suspend fun show(notification: SummaryNotification) = true
        override fun observeOpens(): Flow<String?> = flowOf(null)
        override fun acknowledgeOpen(summaryId: String) = Unit
    }
}
