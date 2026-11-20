package org.bavc.kpm.feature.notifications.presentation.reminder

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kmp.composeapp.generated.resources.*
import org.bavc.kpm.core.presentation.component.TobixMark
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ReminderScreen(
    summaryId: String,
    title: String,
    onClose: () -> Unit,
    onOpenSummary: (String) -> Unit,
    isPreview: Boolean = false,
    viewModel: ReminderViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentClose by rememberUpdatedState(onClose)
    val currentOpen by rememberUpdatedState(onOpenSummary)
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(viewModel, summaryId, title, isPreview) {
        viewModel.onEvent(ReminderEvent.OnLoad(summaryId, title, isPreview))
    }
    LaunchedEffect(viewModel, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effect.collect { effect ->
                when (effect) {
                    ReminderEffect.Close -> currentClose()
                    is ReminderEffect.OpenSummary -> currentOpen(effect.summaryId)
                }
            }
        }
    }
    BackHandler { viewModel.onEvent(ReminderEvent.OnStopClick) }
    ReminderContent(state, viewModel::onEvent)
}

@Composable
fun ReminderContent(state: ReminderUiState, onEvent: (ReminderEvent) -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(28.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            TobixMark(Modifier.size(64.dp))
            Spacer(Modifier.height(16.dp))
            Text(stringResource(Res.string.tobix_name), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(48.dp))
            Text(stringResource(if (state.isPreview) Res.string.reminder_preview_label else Res.string.reminder_label), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(16.dp))
            Text(stringResource(Res.string.reminder_title), style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
            Spacer(Modifier.height(14.dp))
            Text(stringResource(Res.string.reminder_description), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (state.title.isNotBlank()) {
                Spacer(Modifier.height(24.dp))
                Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = MaterialTheme.shapes.large) {
                    Text(state.title, Modifier.padding(horizontal = 16.dp, vertical = 10.dp), style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                }
            }
            Spacer(Modifier.height(48.dp))
            if (!state.isPreview) {
                Button(
                    onClick = { onEvent(ReminderEvent.OnOpenSummaryClick) },
                    enabled = !state.isClosing && state.summaryId.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(Res.string.reminder_open), Modifier.padding(8.dp)) }
                Spacer(Modifier.height(12.dp))
            }
            OutlinedButton(
                onClick = { onEvent(ReminderEvent.OnStopClick) },
                enabled = !state.isClosing && state.summaryId.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(if (state.isPreview) Res.string.reminder_preview_close else Res.string.reminder_stop), Modifier.padding(8.dp)) }
        }
    }
}
