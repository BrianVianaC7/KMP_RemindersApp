package org.bavc.kpm.feature.summarydetail.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kmp.composeapp.generated.resources.Res
import kmp.composeapp.generated.resources.summaries_sample
import kmp.composeapp.generated.resources.summary_detail_title
import kmp.composeapp.generated.resources.summary_detail_back
import kmp.composeapp.generated.resources.summary_detail_period
import kmp.composeapp.generated.resources.summary_detail_commentary
import kmp.composeapp.generated.resources.summary_detail_coins
import kmp.composeapp.generated.resources.summary_detail_disclaimer
import kmp.composeapp.generated.resources.summary_detail_error
import kmp.composeapp.generated.resources.summary_detail_missing
import org.bavc.kpm.feature.summarydetail.presentation.component.SummaryCoinCard
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun SummaryDetailScreen(
    summaryId: String,
    onBack: () -> Unit,
    summaryDetailViewModel: SummaryDetailViewModel = koinViewModel { parametersOf(summaryId) },
) {
    val state by summaryDetailViewModel.state.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(summaryDetailViewModel, lifecycle, onBack) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            summaryDetailViewModel.effect.collect { effect ->
                when (effect) {
                    SummaryDetailEffect.NavigateBack -> onBack()
                }
            }
        }
    }

    SummaryDetailContent(state = state, onEvent = summaryDetailViewModel::onEvent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryDetailContent(
    state: SummaryDetailUiState,
    onEvent: (SummaryDetailEvent) -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.summary_detail_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { onEvent(SummaryDetailEvent.OnBackClick) }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.summary_detail_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { paddingValues ->
        Box(Modifier.fillMaxSize().padding(paddingValues).consumeWindowInsets(paddingValues)) {
            val detail = state.detail
            when {
                state.isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                detail != null -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 24.dp,
                        end = 24.dp,
                        bottom = 24.dp,
                        top = 12.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    item(key = "heading") {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (detail.isSample) Text(
                                stringResource(Res.string.summaries_sample),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(detail.headline, style = MaterialTheme.typography.headlineLarge)
                            Text(
                                "${detail.date} · ${detail.time}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                stringResource(Res.string.summary_detail_period, detail.analysisPeriodHours),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    item(key = "commentary") {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        ) {
                            Column(
                                Modifier.fillMaxWidth().padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        stringResource(Res.string.summary_detail_commentary),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                Text(detail.commentary, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                    item(key = "coins-heading") {
                        Text(
                            stringResource(Res.string.summary_detail_coins),
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    items(detail.coins, key = { it.coinId }) { coin -> SummaryCoinCard(coin) }
                    item(key = "disclaimer") {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(
                                Icons.Outlined.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                stringResource(Res.string.summary_detail_disclaimer),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                else -> Column(
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Icon(
                        Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        stringResource(if (state.hasError) Res.string.summary_detail_error else Res.string.summary_detail_missing),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    TextButton(onClick = { onEvent(SummaryDetailEvent.OnBackClick) }) {
                        Text(stringResource(Res.string.summary_detail_back))
                    }
                }
            }
        }
    }
}
