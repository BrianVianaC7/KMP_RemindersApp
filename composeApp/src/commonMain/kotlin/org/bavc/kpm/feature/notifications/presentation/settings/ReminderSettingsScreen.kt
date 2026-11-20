package org.bavc.kpm.feature.notifications.presentation.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Preview
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kmp.composeapp.generated.resources.*
import org.bavc.kpm.feature.splash.presentation.rememberNotificationSettingsOpener
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ReminderSettingsScreen(
    onBack: () -> Unit,
    onOpenPreview: () -> Unit,
    viewModel: ReminderSettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentBack by rememberUpdatedState(onBack)
    val currentPreview by rememberUpdatedState(onOpenPreview)
    val currentPermissionSettings by rememberUpdatedState(rememberNotificationSettingsOpener())
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onEvent(ReminderSettingsEvent.OnAppResumed)
    }
    LaunchedEffect(viewModel, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effect.collect { effect ->
                when (effect) {
                    ReminderSettingsEffect.Back -> currentBack()
                    ReminderSettingsEffect.OpenPreview -> currentPreview()
                    ReminderSettingsEffect.OpenPermissionSettings -> currentPermissionSettings()
                }
            }
        }
    }
    ReminderSettingsContent(state, viewModel::onEvent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderSettingsContent(state: ReminderSettingsUiState, onEvent: (ReminderSettingsEvent) -> Unit) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(Res.string.reminder_settings_title), style = MaterialTheme.typography.titleMedium)
                },
                navigationIcon = {
                    IconButton(onClick = { onEvent(ReminderSettingsEvent.OnBackClick) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(Res.string.reminder_settings_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { paddingValues ->
        Column(
            Modifier.fillMaxSize().padding(paddingValues).consumeWindowInsets(paddingValues)
                .verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                stringResource(Res.string.reminder_settings_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (state.hasError) {
                Text(stringResource(Res.string.reminder_settings_error), color = MaterialTheme.colorScheme.error)
            }
            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.extraLarge) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Outlined.Alarm, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(Res.string.reminder_settings_enabled), style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(if (state.settings.enabled) Res.string.reminder_settings_on else Res.string.reminder_settings_off), style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(
                            checked = state.settings.enabled,
                            onCheckedChange = { onEvent(ReminderSettingsEvent.OnEnabledChange(it)) },
                            enabled = !state.isLoading && !state.isSaving,
                        )
                    }
                    HorizontalDivider()
                    Text(stringResource(Res.string.reminder_settings_frequency), style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.frequencies.forEach { frequency ->
                            FilterChip(
                                selected = state.settings.frequency == frequency,
                                onClick = { onEvent(ReminderSettingsEvent.OnFrequencyClick(frequency)) },
                                enabled = state.settings.enabled && !state.isLoading && !state.isSaving,
                                label = { Text(stringResource(Res.string.reminder_settings_hours, frequency.hours)) },
                                border = BorderStroke(
                                    width = if (state.settings.frequency == frequency) 2.dp else 1.dp,
                                    color = if (state.settings.frequency == frequency) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                ),
                            )
                        }
                    }
                    Text(stringResource(Res.string.reminder_settings_frequency_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = MaterialTheme.shapes.extraLarge) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Icon(Icons.Outlined.Preview, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                    Text(stringResource(Res.string.reminder_preview_description), style = MaterialTheme.typography.bodyMedium)
                    OutlinedButton(onClick = { onEvent(ReminderSettingsEvent.OnPreviewClick) }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(Res.string.reminder_preview_button))
                    }
                }
            }
        }
    }
}
