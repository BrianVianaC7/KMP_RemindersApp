package org.bavc.kpm.feature.mycoins.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import kmp.composeapp.generated.resources.reminder_settings_open
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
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
import kmp.composeapp.generated.resources.home_subtitle
import kmp.composeapp.generated.resources.home_title
import kmp.composeapp.generated.resources.my_coins_count
import kmp.composeapp.generated.resources.my_coins_error
import kmp.composeapp.generated.resources.my_coins_partial_error
import kmp.composeapp.generated.resources.my_coins_prices
import kmp.composeapp.generated.resources.my_coins_retry
import org.bavc.kpm.core.presentation.component.TobixScreenHeader
import org.bavc.kpm.feature.mycoins.presentation.component.MyCoinCard
import org.bavc.kpm.feature.mycoins.presentation.component.MyCoinsEmptyState
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MyCoinsScreen(
    onOpenCoin: (String) -> Unit,
    onOpenReminderSettings: () -> Unit,
    myCoinsViewModel: MyCoinsViewModel = koinViewModel(),
) {
    val state by myCoinsViewModel.state.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(myCoinsViewModel, lifecycle, onOpenCoin, onOpenReminderSettings) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            myCoinsViewModel.effect.collect { effect ->
                when (effect) {
                    MyCoinsEffect.NavigateToReminderSettings -> onOpenReminderSettings()
                    is MyCoinsEffect.NavigateToCoinDetail -> onOpenCoin(effect.coinId)
                }
            }
        }
    }

    MyCoinsContent(state = state, onEvent = myCoinsViewModel::onEvent)
}

@Composable
fun MyCoinsContent(state: MyCoinsUiState, onEvent: (MyCoinsEvent) -> Unit) {
    Surface(color = MaterialTheme.colorScheme.background) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "header") {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    TobixScreenHeader(
                        title = stringResource(Res.string.home_title),
                        subtitle = stringResource(Res.string.home_subtitle),
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { onEvent(MyCoinsEvent.OnReminderSettingsClick) }) {
                        Icon(Icons.Outlined.Settings, stringResource(Res.string.reminder_settings_open))
                    }
                }
            }
            item(key = "counter") {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(12.dp)) {
                        Text(
                            stringResource(Res.string.my_coins_count, state.coins.size),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }
            if (state.hasError) {
                item(key = "error") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(Res.string.my_coins_error), style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = { onEvent(MyCoinsEvent.OnRetryClick) }) {
                            Text(stringResource(Res.string.my_coins_retry))
                        }
                    }
                }
            }
            when {
                state.isLoading -> item(key = "loading") {
                    Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                state.coins.isEmpty() && !state.hasError -> item(key = "empty") {
                    MyCoinsEmptyState()
                }
                state.coins.isNotEmpty() -> {
                    item(key = "prices-label") {
                        Text(
                            stringResource(Res.string.my_coins_prices),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (!state.isRefreshing && state.coins.any { it.price == null }) {
                        item(key = "unavailable-notice") {
                            Text(
                                stringResource(Res.string.my_coins_partial_error),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    items(state.coins, key = { it.id }) { coin ->
                        MyCoinCard(coin = coin, isRefreshing = state.isRefreshing, onClick = { onEvent(MyCoinsEvent.OnCoinClick(coin.id)) })
                    }
                }
            }
        }
    }
}
