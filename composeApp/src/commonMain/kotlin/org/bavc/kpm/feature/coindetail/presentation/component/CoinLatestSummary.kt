package org.bavc.kpm.feature.coindetail.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kmp.composeapp.generated.resources.Res
import kmp.composeapp.generated.resources.coin_detail_summary_empty
import kmp.composeapp.generated.resources.coin_detail_summary_error
import kmp.composeapp.generated.resources.coin_detail_summary_open
import kmp.composeapp.generated.resources.coin_detail_summary_title
import org.bavc.kpm.feature.coindetail.presentation.CoinDetailUiState
import org.bavc.kpm.feature.coindetail.presentation.CoinDetailEvent
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CoinLatestSummary(state: CoinDetailUiState, onEvent: (CoinDetailEvent) -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(stringResource(Res.string.coin_detail_summary_title), style = MaterialTheme.typography.titleMedium)
            }
            val summary = state.latestSummary
            when {
                state.isSummaryLoading -> CircularProgressIndicator(Modifier.size(24.dp))
                state.hasSummaryError -> Text(stringResource(Res.string.coin_detail_summary_error), style = MaterialTheme.typography.bodyMedium)
                summary == null -> Text(stringResource(Res.string.coin_detail_summary_empty), style = MaterialTheme.typography.bodyMedium)
                else -> {
                    Text(summary.dateTime, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(summary.headline, style = MaterialTheme.typography.titleLarge)
                    Text(summary.commentary, style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = { onEvent(CoinDetailEvent.OnSummaryClick) }, contentPadding = PaddingValues(0.dp)) {
                        Text(stringResource(Res.string.coin_detail_summary_open))
                    }
                }
            }
        }
    }
}
