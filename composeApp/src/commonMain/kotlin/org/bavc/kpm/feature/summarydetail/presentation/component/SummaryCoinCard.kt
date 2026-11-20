package org.bavc.kpm.feature.summarydetail.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kmp.composeapp.generated.resources.Res
import kmp.composeapp.generated.resources.summary_detail_recent
import kmp.composeapp.generated.resources.summary_detail_24h
import kmp.composeapp.generated.resources.summary_detail_scenario
import org.bavc.kpm.feature.summarydetail.presentation.SummaryCoinUi
import org.bavc.kpm.theme.LocalCoinRoutineColorsPalette
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SummaryCoinCard(coin: SummaryCoinUi) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                    Text(coin.symbol, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.labelLarge)
                }
                Column {
                    Text(coin.name, style = MaterialTheme.typography.titleMedium)
                    Text(coin.symbol, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MovementValue(
                    label = stringResource(Res.string.summary_detail_recent, coin.analysisPeriodHours),
                    value = coin.periodChange,
                    positive = coin.isPeriodPositive,
                    modifier = Modifier.weight(1f),
                )
                MovementValue(
                    label = stringResource(Res.string.summary_detail_24h),
                    value = coin.change24h,
                    positive = coin.is24hPositive,
                    modifier = Modifier.weight(1f),
                )
            }
            Text(coin.commentary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(stringResource(Res.string.summary_detail_scenario), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(coin.scenario, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun MovementValue(label: String, value: String, positive: Boolean, modifier: Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    imageVector = if (positive) Icons.AutoMirrored.Outlined.TrendingUp else Icons.AutoMirrored.Outlined.TrendingDown,
                    contentDescription = null,
                    tint = if (positive) LocalCoinRoutineColorsPalette.current.profitGreen else LocalCoinRoutineColorsPalette.current.lossRed,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    value,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (positive) LocalCoinRoutineColorsPalette.current.profitGreen else LocalCoinRoutineColorsPalette.current.lossRed,
                )
            }
        }
    }
}
