@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package org.bavc.kpm.feature.splash

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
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
import org.bavc.kpm.feature.notifications.domain.usecase.GetNotificationPermissionUseCase
import org.bavc.kpm.feature.notifications.domain.usecase.MarkNotificationPermissionPromptedUseCase
import org.bavc.kpm.feature.splash.presentation.SplashEffect
import org.bavc.kpm.feature.splash.presentation.SplashEvent
import org.bavc.kpm.feature.splash.presentation.SplashViewModel

class SplashViewModelTest {
    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun firstLaunchRequestsOnceAndDoesNotEnterHomeBeforeAcceptance() = runTest {
        val repository = FakeRepository(NotificationPermission.NOT_REQUESTED)
        val viewModel = repository.viewModel()
        viewModel.onEvent(SplashEvent.OnAppResumed)
        advanceUntilIdle()
        assertEquals(SplashEffect.RequestPermission, viewModel.effect.first())
        assertTrue(viewModel.state.value.isRequestingPermission)
        assertFalse(viewModel.state.value.hasNavigated)

        viewModel.onEvent(SplashEvent.OnAppResumed)
        advanceUntilIdle()
        assertEquals(1, repository.promptCount)

        repository.permission = NotificationPermission.DENIED
        viewModel.onEvent(SplashEvent.OnPermissionResult)
        advanceUntilIdle()
        assertTrue(viewModel.state.value.showPermissionDialog)
        assertFalse(viewModel.state.value.hasNavigated)
    }

    @Test
    fun existingPermissionNavigatesOnceWithoutRequestingAgain() = runTest {
        val repository = FakeRepository(NotificationPermission.GRANTED)
        val viewModel = repository.viewModel()
        viewModel.onEvent(SplashEvent.OnAppResumed)
        advanceUntilIdle()
        assertEquals(SplashEffect.NavigateToHome, viewModel.effect.first())
        assertEquals(0, repository.promptCount)
        viewModel.onEvent(SplashEvent.OnAppResumed)
        advanceUntilIdle()
        assertEquals(1, repository.checkCount)
    }

    @Test
    fun denialOffersSettingsAndDismissingThePopupDoesNotBypassTheGate() = runTest {
        val repository = FakeRepository(NotificationPermission.DENIED)
        val viewModel = repository.viewModel()
        viewModel.onEvent(SplashEvent.OnAppResumed)
        advanceUntilIdle()
        assertTrue(viewModel.state.value.showPermissionDialog)
        viewModel.onEvent(SplashEvent.OnDismissPermissionDialog)
        advanceUntilIdle()
        assertFalse(viewModel.state.value.showPermissionDialog)
        assertFalse(viewModel.state.value.hasNavigated)
        viewModel.onEvent(SplashEvent.OnEnablePermissionClick)
        advanceUntilIdle()
        assertEquals(SplashEffect.OpenSettings, viewModel.effect.first())
        assertEquals(0, repository.promptCount)
    }

    @Test
    fun returningFromSettingsRechecksPermissionAndEntersHome() = runTest {
        val repository = FakeRepository(NotificationPermission.DENIED)
        val viewModel = repository.viewModel()
        viewModel.onEvent(SplashEvent.OnAppResumed)
        advanceUntilIdle()
        repository.permission = NotificationPermission.GRANTED
        viewModel.onEvent(SplashEvent.OnAppResumed)
        advanceUntilIdle()
        assertEquals(SplashEffect.NavigateToHome, viewModel.effect.first())
        assertFalse(viewModel.state.value.showPermissionDialog)
    }

    @Test
    fun permissionCheckFailureCanBeRetriedWithoutGettingStuck() = runTest {
        val repository = FakeRepository(NotificationPermission.GRANTED).apply { fail = true }
        val viewModel = repository.viewModel()
        viewModel.onEvent(SplashEvent.OnAppResumed)
        advanceUntilIdle()
        assertTrue(viewModel.state.value.hasError)
        assertFalse(viewModel.state.value.isLoading)
        repository.fail = false
        viewModel.onEvent(SplashEvent.OnRetryClick)
        advanceUntilIdle()
        assertEquals(SplashEffect.NavigateToHome, viewModel.effect.first())
        assertFalse(viewModel.state.value.hasError)
    }

    private class FakeRepository(var permission: NotificationPermission) : NotificationsRepository {
        var promptCount = 0
        var checkCount = 0
        var fail = false

        override suspend fun getPermission(): NotificationPermission {
            checkCount++
            check(!fail)
            return permission
        }
        var reminderSettings = org.bavc.kpm.feature.notifications.domain.model.ReminderSettings()
        override fun getSettings() = reminderSettings
        override fun observeSettings() = flowOf(reminderSettings)
        override fun getSettingsOptions() = org.bavc.kpm.feature.notifications.domain.model.ReminderSettingsOptions(org.bavc.kpm.feature.notifications.domain.model.ReminderFrequency.entries.toList())
        override suspend fun updateSettings(settings: org.bavc.kpm.feature.notifications.domain.model.ReminderSettings) { reminderSettings = settings }
        override fun markPermissionPrompted() { promptCount++ }
        override fun dismiss(summaryId: String) = Unit
        override fun schedule() = Unit
        override suspend fun show(notification: SummaryNotification): Boolean = false
        override fun observeOpens(): Flow<String?> = flowOf(null)
        override fun acknowledgeOpen(summaryId: String) = Unit

        fun viewModel() = SplashViewModel(
            GetNotificationPermissionUseCase(this),
            MarkNotificationPermissionPromptedUseCase(this),
        )
    }
}
