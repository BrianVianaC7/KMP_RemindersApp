package org.bavc.kpm.feature.notifications.data.source

import org.bavc.kpm.core.domain.model.Coin
import org.bavc.kpm.feature.notifications.domain.model.PreparedSummaryModel
import org.bavc.kpm.feature.summaries.data.provider.SummariesProvider
import org.bavc.kpm.feature.summarydetail.data.provider.SummaryDetailProvider

class ProviderSummaryPreparationDataSourceImpl(
    private val summariesProvider: SummariesProvider,
    private val detailProvider: SummaryDetailProvider,
) : SummaryPreparationDataSource {
    override suspend fun prepare(coins: List<Coin>): PreparedSummaryModel? {
        val summary = summariesProvider.getSummaries().maxByOrNull { it.createdAtEpochSeconds } ?: return null
        val detail = detailProvider.getSummaryDetail(summary.id) ?: return null
        return PreparedSummaryModel(summary, detail)
    }
}
