@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package org.bavc.kpm.feature.notifications

import kotlin.test.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.bavc.kpm.feature.notifications.domain.model.*
import org.bavc.kpm.feature.notifications.domain.repository.NotificationsRepository
import org.bavc.kpm.feature.notifications.domain.usecase.*
import org.bavc.kpm.feature.notifications.presentation.settings.*

class ReminderSettingsViewModelTest {
    @BeforeTest fun setUp() = Dispatchers.setMain(StandardTestDispatcher())
    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test fun previewDoesNotChangeTheSavedSettings() = runTest {
        val repository = FakeRepository()
        val viewModel = repository.viewModel()
        advanceUntilIdle()
        viewModel.onEvent(ReminderSettingsEvent.OnPreviewClick)
        advanceUntilIdle()
        assertEquals(ReminderSettingsEffect.OpenPreview, viewModel.effect.first())
        assertEquals(0, repository.updates)
    }

    @Test fun frequencyAndEnabledChangesFollowThePersistedState() = runTest {
        val repository = FakeRepository()
        val viewModel = repository.viewModel()
        advanceUntilIdle()
        viewModel.onEvent(ReminderSettingsEvent.OnFrequencyClick(ReminderFrequency.EVERY_8_HOURS))
        advanceUntilIdle()
        assertEquals(ReminderFrequency.EVERY_8_HOURS, repository.getSettings().frequency)
        assertEquals(repository.getSettings(), viewModel.state.value.settings)
        viewModel.onEvent(ReminderSettingsEvent.OnEnabledChange(false))
        advanceUntilIdle()
        assertFalse(viewModel.state.value.settings.enabled)
        assertEquals(ReminderFrequency.EVERY_8_HOURS, viewModel.state.value.settings.frequency)
    }

    @Test fun saveFailureKeepsThePreviousSettingsAndCanBeRetried() = runTest {
        val repository = FakeRepository().apply { fail = true }
        val viewModel = repository.viewModel()
        advanceUntilIdle()
        viewModel.onEvent(ReminderSettingsEvent.OnFrequencyClick(ReminderFrequency.EVERY_12_HOURS))
        advanceUntilIdle()
        assertTrue(viewModel.state.value.hasError)
        assertFalse(viewModel.state.value.isSaving)
        assertEquals(ReminderFrequency.EVERY_4_HOURS, viewModel.state.value.settings.frequency)
        repository.fail = false
        viewModel.onEvent(ReminderSettingsEvent.OnFrequencyClick(ReminderFrequency.EVERY_12_HOURS))
        advanceUntilIdle()
        assertEquals(ReminderFrequency.EVERY_12_HOURS, viewModel.state.value.settings.frequency)
        assertFalse(viewModel.state.value.hasError)
    }

    @Test fun returningFromSystemSettingsRefreshesThePermission() = runTest {
        val repository = FakeRepository()
        val viewModel = repository.viewModel()
        advanceUntilIdle()
        viewModel.onEvent(ReminderSettingsEvent.OnAppResumed)
        advanceUntilIdle()
        assertEquals(NotificationPermission.DENIED, viewModel.state.value.permission)
        repository.permission = NotificationPermission.GRANTED
        viewModel.onEvent(ReminderSettingsEvent.OnAppResumed)
        advanceUntilIdle()
        assertEquals(NotificationPermission.GRANTED, viewModel.state.value.permission)
    }

    private class FakeRepository : NotificationsRepository {
        private val settings = MutableStateFlow(ReminderSettings())
        var fail = false
        var updates = 0
        var permission = NotificationPermission.DENIED
        override fun getSettings() = settings.value
        override fun observeSettings(): Flow<ReminderSettings> = settings
        override fun getSettingsOptions() = ReminderSettingsOptions(ReminderFrequency.entries.toList())
        override suspend fun updateSettings(settings: ReminderSettings) {
            check(!fail)
            updates++
            this.settings.value = settings
        }
        override suspend fun getPermission() = permission
        override fun markPermissionPrompted() = Unit
        override fun dismiss(summaryId: String) = Unit
        override fun schedule() = error("Not used")
        override suspend fun show(notification: SummaryNotification) = error("Not used")
        override fun observeOpens(): Flow<String?> = flowOf(null)
        override fun acknowledgeOpen(summaryId: String) = Unit
        fun viewModel() = ReminderSettingsViewModel(
            ObserveReminderSettingsUseCase(this), GetReminderSettingsOptionsUseCase(this),
            UpdateReminderSettingsUseCase(this), GetNotificationPermissionUseCase(this),
        )
    }
}
