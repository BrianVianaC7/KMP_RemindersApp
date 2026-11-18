package org.bavc.kpm.feature.coins.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import org.jetbrains.compose.resources.getString
import kmp.composeapp.generated.resources.explore_refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import kmp.composeapp.generated.resources.Res
import kmp.composeapp.generated.resources.explore_currency
import kmp.composeapp.generated.resources.explore_empty
import kmp.composeapp.generated.resources.explore_error_title
import kmp.composeapp.generated.resources.explore_loading
import kmp.composeapp.generated.resources.explore_period
import kmp.composeapp.generated.resources.explore_subtitle
import kmp.composeapp.generated.resources.explore_title
import kmp.composeapp.generated.resources.tobix_name
import org.bavc.kpm.theme.LocalCoinRoutineColorsPalette
import org.bavc.kpm.theme.TobixTheme
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CoinsScreen(
    onOpenCoin: (String) -> Unit,
    coinsListViewModel: CoinsViewModel = koinViewModel(),
) {
    val state by coinsListViewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(coinsListViewModel, lifecycle, onOpenCoin) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            coinsListViewModel.effect.collect { effect ->
                when (effect) {
                    is CoinsEffect.NavigateToCoinDetail -> onOpenCoin(effect.coinId)
                    is CoinsEffect.ShowMessage -> snackbarHostState.showSnackbar(getString(effect.message))
                }
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.background) {
            CoinsListContent(
                modifier = Modifier,
                state = state,
                onEvent = coinsListViewModel::onEvent,
            )
        }
        SnackbarHost(snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
fun CoinsListContent(
    modifier: Modifier,
    state: CoinsUiState,
    onEvent: (CoinsEvent) -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (state.coins.isNotEmpty()) {
            CoinsList(
                coins = state.coins,
                onCoinClicked = { onEvent(CoinsEvent.CoinClicked(it)) },
                isRefreshing = state.isRefreshing,
                onRefresh = { onEvent(CoinsEvent.OnRefreshClick) },
            )
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                ExploreHeader(isRefreshing = state.isRefreshing, onRefresh = { onEvent(CoinsEvent.OnRefreshClick) })
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(30.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = stringResource(Res.string.explore_loading),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else if (state.error != null) {
                        Text(
                            text = stringResource(Res.string.explore_error_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = stringResource(state.error),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                    } else {
                        Text(
                            text = stringResource(Res.string.explore_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExploreHeader(isRefreshing: Boolean, onRefresh: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        val brandColor = MaterialTheme.colorScheme.primary
        Canvas(modifier = Modifier.size(26.dp)) {
            val star = Path().apply {
                moveTo(size.width / 2, 0f)
                quadraticTo(size.width * .57f, size.height * .43f, size.width, size.height / 2)
                quadraticTo(size.width * .57f, size.height * .57f, size.width / 2, size.height)
                quadraticTo(size.width * .43f, size.height * .57f, 0f, size.height / 2)
                quadraticTo(size.width * .43f, size.height * .43f, size.width / 2, 0f)
                close()
            }
            drawPath(star, brandColor)
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(Res.string.tobix_name),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.weight(1f))
        IconButton(enabled = !isRefreshing, onClick = onRefresh) {
            if (isRefreshing) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            } else {
                Icon(Icons.Outlined.Refresh, contentDescription = stringResource(Res.string.explore_refresh))
            }
        }
    }
    Spacer(Modifier.height(28.dp))
    Text(
        text = stringResource(Res.string.explore_title),
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.onBackground,
    )
    Spacer(Modifier.height(6.dp))
    Text(
        text = stringResource(Res.string.explore_subtitle),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
fun CoinsList(
    coins: List<CoinUiState>,
    onCoinClicked: (String) -> Unit,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
) {
    LazyColumn(
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "explore-header") {
            Column {
                ExploreHeader(isRefreshing = isRefreshing, onRefresh = onRefresh)
                Spacer(Modifier.height(28.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(Res.string.explore_currency),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(Res.string.explore_period),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(4.dp))
            }
        }
        items(coins, key = { "coin-${it.id}" }) { coin ->
            CoinListItem(
                coin = coin,
                onCoinClicked = onCoinClicked,
            )
        }

    }
}

@Composable
fun CoinListItem(
    coin: CoinUiState,
    onCoinClicked: (String) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onCoinClicked(coin.id) },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
            ) {
                Text(
                    text = coin.symbol.take(1),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                AsyncImage(
                    model = coin.iconUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = coin.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = coin.symbol,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = coin.formattedPrice,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (coin.isPositive) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.errorContainer,
                ) {
                    Text(
                        text = coin.formattedChange,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (coin.isPositive) LocalCoinRoutineColorsPalette.current.profitGreen
                        else LocalCoinRoutineColorsPalette.current.lossRed,
                    )
                }
            }
        }
    }
}

private val previewCoins = listOf(
    CoinUiState("bitcoin", "Bitcoin", "BTC", "", "$67,482.30", "+2.41%", true),
    CoinUiState("ethereum", "Ethereum", "ETH", "", "$3,518.72", "−1.18%", false),
    CoinUiState("solana", "Solana", "SOL", "", "$148.65", "+4.76%", true),
)

@Preview
@Composable
private fun ExploreLightPreview() {
    TobixTheme(darkTheme = false) {
        CoinsListContent(
            modifier = Modifier,
            state = CoinsUiState(coins = previewCoins, isLoading = false),
            onEvent = {},
        )
    }
}

@Preview
@Composable
private fun ExploreDarkPreview() {
    TobixTheme(darkTheme = true) {
        CoinsListContent(
            modifier = Modifier,
            state = CoinsUiState(coins = previewCoins, isLoading = false),
            onEvent = {},
        )
    }
}
