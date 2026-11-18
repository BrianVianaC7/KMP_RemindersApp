package org.bavc.kpm.feature.coindetail.presentation.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import kmp.composeapp.generated.resources.Res
import kmp.composeapp.generated.resources.coin_detail_period
import kmp.composeapp.generated.resources.coin_detail_price
import org.bavc.kpm.feature.coindetail.presentation.CoinDetailUi
import org.bavc.kpm.theme.LocalCoinRoutineColorsPalette
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CoinPriceHeader(coin: CoinDetailUi) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.size(56.dp)) {
                SubcomposeAsyncImage(
                    model = coin.iconUrl,
                    contentDescription = null,
                    modifier = Modifier.padding(8.dp),
                    contentScale = ContentScale.Fit,
                    loading = { Box(contentAlignment = Alignment.Center) { Text(coin.symbol.take(3), style = MaterialTheme.typography.labelMedium) } },
                    error = { Box(contentAlignment = Alignment.Center) { Text(coin.symbol.take(3), style = MaterialTheme.typography.labelMedium) } },
                )
            }
            Column {
                Text(coin.name, style = MaterialTheme.typography.headlineMedium)
                Text(coin.symbol, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(Res.string.coin_detail_price), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(coin.price, style = MaterialTheme.typography.headlineLarge)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val changeColor = if (coin.isPositive) LocalCoinRoutineColorsPalette.current.profitGreen else LocalCoinRoutineColorsPalette.current.lossRed
                Icon(
                    imageVector = if (coin.isPositive) Icons.AutoMirrored.Outlined.TrendingUp else Icons.AutoMirrored.Outlined.TrendingDown,
                    contentDescription = null,
                    tint = changeColor,
                    modifier = Modifier.size(20.dp),
                )
                Text(coin.change24h, style = MaterialTheme.typography.titleMedium, color = changeColor)
                Text("· " + stringResource(Res.string.coin_detail_period), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
