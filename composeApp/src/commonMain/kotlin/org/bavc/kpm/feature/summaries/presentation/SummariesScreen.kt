package org.bavc.kpm.feature.summaries.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import kmp.composeapp.generated.resources.summaries_refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kmp.composeapp.generated.resources.Res
import kmp.composeapp.generated.resources.summaries_title
import kmp.composeapp.generated.resources.summaries_subtitle
import kmp.composeapp.generated.resources.summaries_sample
import kmp.composeapp.generated.resources.summaries_previous
import org.bavc.kpm.core.presentation.component.TobixScreenHeader
import org.bavc.kpm.feature.summaries.presentation.component.SummaryCard
import org.bavc.kpm.feature.summaries.presentation.component.SummariesEmptyState
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SummariesScreen(
    onOpenSummary: (String) -> Unit,
    summariesViewModel: SummariesViewModel = koinViewModel(),
) {
    val state by summariesViewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(summariesViewModel, lifecycle, onOpenSummary) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            summariesViewModel.effect.collect { effect ->
                when (effect) {
                    is SummariesEffect.NavigateToSummary -> onOpenSummary(effect.summaryId)
                    is SummariesEffect.ShowMessage -> snackbarHostState.showSnackbar(getString(effect.message))
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        SummariesContent(state = state, onEvent = summariesViewModel::onEvent)
        SnackbarHost(snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
fun SummariesContent(
    state: SummariesUiState,
    onEvent: (SummariesEvent) -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.background) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "header") {
                TobixScreenHeader(
                    title = stringResource(Res.string.summaries_title),
                    subtitle = stringResource(Res.string.summaries_subtitle),
                )
            }
            if (state.isLoading) {
                item(key = "loading") {
                    Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else if (state.summaries.isEmpty()) {
                item(key = "empty") { SummariesEmptyState() }
            } else {
                item(key = "sample-notice") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(Res.string.summaries_sample),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(enabled = !state.isRefreshing, onClick = { onEvent(SummariesEvent.OnRefreshClick) }) {
                            Icon(Icons.Outlined.Refresh, contentDescription = stringResource(Res.string.summaries_refresh))
                        }
                    }
                }
                itemsIndexed(state.summaries, key = { _, summary -> summary.id }) { index, summary ->
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        if (index == 1) {
                            Text(
                                text = stringResource(Res.string.summaries_previous),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                        SummaryCard(summary = summary, isLatest = index == 0, onClick = { onEvent(SummariesEvent.OnSummaryClick(summary.id)) })
                    }
                }
            }
        }
    }
}

