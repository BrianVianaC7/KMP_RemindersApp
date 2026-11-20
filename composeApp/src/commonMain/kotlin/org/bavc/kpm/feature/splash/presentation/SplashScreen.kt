package org.bavc.kpm.feature.splash.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kmp.composeapp.generated.resources.*
import org.bavc.kpm.core.presentation.component.TobixMark
import org.bavc.kpm.feature.notifications.domain.model.NotificationPermission
import org.bavc.kpm.feature.notifications.presentation.rememberNotificationPermissionRequest
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
expect fun rememberNotificationSettingsOpener(): () -> Unit

@Composable
fun SplashScreen(
    onOpenHome: () -> Unit,
    viewModel: SplashViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val requestPermission = rememberNotificationPermissionRequest {
        viewModel.onEvent(SplashEvent.OnPermissionResult)
    }
    val openSettings = rememberNotificationSettingsOpener()
    val currentRequestPermission by rememberUpdatedState(requestPermission)
    val currentOpenSettings by rememberUpdatedState(openSettings)
    val currentOpenHome by rememberUpdatedState(onOpenHome)
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onEvent(SplashEvent.OnAppResumed)
    }
    LaunchedEffect(viewModel, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.effect.collect { effect ->
                when (effect) {
                    SplashEffect.RequestPermission -> currentRequestPermission()
                    SplashEffect.OpenSettings -> currentOpenSettings()
                    SplashEffect.NavigateToHome -> currentOpenHome()
                }
            }
        }
    }

    SplashContent(state, viewModel::onEvent)
}

@Composable
fun SplashContent(state: SplashUiState, onEvent: (SplashEvent) -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(Modifier.fillMaxSize().safeDrawingPadding().padding(28.dp), contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                TobixMark(Modifier.size(68.dp))
                Spacer(Modifier.height(18.dp))
                Text(
                    stringResource(Res.string.tobix_name),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    stringResource(Res.string.splash_tagline),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(36.dp))
                when {
                    state.isLoading || state.isRequestingPermission || state.hasNavigated -> {
                        CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                    }
                    state.hasError -> {
                        Text(stringResource(Res.string.splash_permission_error), textAlign = TextAlign.Center)
                        TextButton(onClick = { onEvent(SplashEvent.OnRetryClick) }) {
                            Text(stringResource(Res.string.splash_retry))
                        }
                    }
                    else -> {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Outlined.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    stringResource(Res.string.splash_permission_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    stringResource(Res.string.splash_permission_description),
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(Modifier.height(20.dp))
                                Button(
                                    onClick = { onEvent(SplashEvent.OnEnablePermissionClick) },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(stringResource(
                                        if (state.permission == NotificationPermission.DENIED) Res.string.splash_open_settings
                                        else Res.string.splash_enable_permission,
                                    ))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { onEvent(SplashEvent.OnDismissPermissionDialog) },
            icon = { Icon(Icons.Outlined.NotificationsActive, contentDescription = null) },
            title = { Text(stringResource(Res.string.splash_permission_title)) },
            text = { Text(stringResource(Res.string.splash_permission_denied)) },
            confirmButton = {
                TextButton(onClick = { onEvent(SplashEvent.OnEnablePermissionClick) }) {
                    Text(stringResource(Res.string.splash_open_settings))
                }
            },
            dismissButton = {
                TextButton(onClick = { onEvent(SplashEvent.OnDismissPermissionDialog) }) {
                    Text(stringResource(Res.string.splash_understood))
                }
            },
        )
    }
}
