package org.bavc.kpm.feature.coindetail.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Button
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
import kmp.composeapp.generated.resources.coin_detail_back
import kmp.composeapp.generated.resources.coin_detail_follow
import kmp.composeapp.generated.resources.coin_detail_follow_hint
import kmp.composeapp.generated.resources.coin_detail_load_error
import kmp.composeapp.generated.resources.coin_detail_retry
import kmp.composeapp.generated.resources.coin_detail_saving
import kmp.composeapp.generated.resources.coin_detail_title
import kmp.composeapp.generated.resources.coin_detail_unfollow
import org.bavc.kpm.feature.coindetail.presentation.component.CoinPriceHeader
import org.bavc.kpm.feature.coindetail.presentation.component.CoinLatestSummary
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun CoinDetailScreen(
    coinId: String,
    onBack: () -> Unit,
    onOpenSummary: (String) -> Unit,
    coinDetailViewModel: CoinDetailViewModel = koinViewModel { parametersOf(coinId) },
) {
    val state by coinDetailViewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(coinDetailViewModel, lifecycle, onBack, onOpenSummary) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            coinDetailViewModel.effect.collect { effect ->
                when (effect) {
                    CoinDetailEffect.NavigateBack -> onBack()
                    is CoinDetailEffect.NavigateToSummary -> onOpenSummary(effect.summaryId)
                    is CoinDetailEffect.ShowMessage -> snackbarHostState.showSnackbar(getString(effect.message))
                }
            }
        }
    }

    CoinDetailContent(state = state, snackbarHostState = snackbarHostState, onEvent = coinDetailViewModel::onEvent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoinDetailContent(
    state: CoinDetailUiState,
    snackbarHostState: SnackbarHostState,
    onEvent: (CoinDetailEvent) -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(state.coin?.symbol ?: stringResource(Res.string.coin_detail_title), style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = { onEvent(CoinDetailEvent.OnBackClick) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.coin_detail_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        bottomBar = {
            if (state.coin != null) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Column(
                        modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 24.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = { onEvent(CoinDetailEvent.OnFollowClick) },
                            enabled = (state.isFollowingReady || state.hasFollowingError) && !state.isChangingFollow,
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(16.dp),
                        ) {
                            Icon(
                                imageVector = if (state.isFollowing) Icons.Outlined.BookmarkAdded else Icons.Outlined.BookmarkAdd,
                                contentDescription = null,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(when {
                                state.hasFollowingError -> Res.string.coin_detail_retry
                                state.isChangingFollow -> Res.string.coin_detail_saving
                                state.isFollowing -> Res.string.coin_detail_unfollow
                                else -> Res.string.coin_detail_follow
                            }))
                        }
                        Text(
                            stringResource(Res.string.coin_detail_follow_hint),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { paddingValues ->
        Box(Modifier.fillMaxSize().padding(paddingValues).consumeWindowInsets(paddingValues)) {
            val coin = state.coin
            when {
                state.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                coin != null -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    item(key = "price") { CoinPriceHeader(coin) }
                    item(key = "summary") { CoinLatestSummary(state = state, onEvent = onEvent) }
                }
                else -> Column(
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(stringResource(Res.string.coin_detail_load_error), style = MaterialTheme.typography.titleMedium)
                    state.error?.let { Text(stringResource(it), style = MaterialTheme.typography.bodyMedium) }
                    Button(onClick = { onEvent(CoinDetailEvent.OnRetryClick) }) {
                        Text(stringResource(Res.string.coin_detail_retry))
                    }
                }
            }
        }
    }
}
