package org.bavc.kpm.feature.notifications.data.source

import kotlin.time.Clock
import kotlin.uuid.Uuid
import kotlin.uuid.ExperimentalUuidApi
import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.core.domain.model.Coin
import org.bavc.kpm.feature.analysis.domain.usecase.GenerateAnalysisUseCase
import org.bavc.kpm.feature.notifications.domain.model.PreparedSummaryModel
import org.bavc.kpm.feature.notifications.domain.repository.NotificationsRepository
import org.bavc.kpm.feature.summaries.domain.model.SummaryModel
import org.bavc.kpm.feature.summarydetail.domain.model.SummaryCoinModel
import org.bavc.kpm.feature.summarydetail.domain.model.SummaryDetailModel

class AnalysisSummaryPreparationDataSourceImpl(
    private val generateAnalysisUseCase: GenerateAnalysisUseCase,
    private val notificationsRepository: NotificationsRepository,
) : SummaryPreparationDataSource {
    @OptIn(ExperimentalUuidApi::class)
    override suspend fun prepare(coins: List<Coin>): PreparedSummaryModel? {
        val settings = notificationsRepository.getSettings()
        if (!settings.enabled) return null
        val periodHours = settings.frequency.hours
        return when (val result = generateAnalysisUseCase(coins, periodHours)) {
            is Result.Error -> null
            is Result.Success -> {
                // A disabled reminder must not publish an analysis that was still in flight.
                if (!notificationsRepository.getSettings().enabled) return null
                val id = Uuid.random().toString()
                val createdAt = Clock.System.now().epochSeconds
                val analysis = result.data.analysis
                PreparedSummaryModel(
                    summary = SummaryModel(id, createdAt, analysis.headline, analysis.commentary, coins.size),
                    detail = SummaryDetailModel(
                        summaryId = id,
                        createdAtEpochSeconds = createdAt,
                        headline = analysis.headline,
                        commentary = analysis.commentary,
                        analysisPeriodHours = periodHours,
                        coins = result.data.inputs.map { input ->
                            val text = analysis.coins.single { it.coinId == input.coin.id }
                            SummaryCoinModel(input.coin.id, input.coin.name, input.coin.symbol,
                                input.periodChange, input.change24h, text.commentary, text.scenario)
                        },
                    ),
                )
            }
        }
    }
}
