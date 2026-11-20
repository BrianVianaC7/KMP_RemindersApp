package org.bavc.kpm.feature.summarydetail.data.mapper

import org.bavc.kpm.feature.summarydetail.data.local.entities.SummaryDetailEntity
import org.bavc.kpm.feature.summarydetail.data.local.entities.SummaryCoinEntity
import org.bavc.kpm.feature.summarydetail.data.local.entities.SummaryDetailWithCoins
import org.bavc.kpm.feature.summarydetail.domain.model.SummaryDetailModel
import org.bavc.kpm.feature.summarydetail.domain.model.SummaryCoinModel

fun SummaryDetailWithCoins.toDomain(): SummaryDetailModel = SummaryDetailModel(
    summaryId = detail.summaryId,
    createdAtEpochSeconds = detail.createdAtEpochSeconds,
    headline = detail.headline,
    commentary = detail.commentary,
    analysisPeriodHours = detail.analysisPeriodHours,
    coins = coins.sortedBy { it.position }.map { it.toDomain() },
)

fun SummaryCoinEntity.toDomain(): SummaryCoinModel = SummaryCoinModel(
    coinId = coinId,
    name = name,
    symbol = symbol,
    periodChange = periodChange,
    change24h = change24h,
    commentary = commentary,
    scenario = scenario,
)

fun SummaryDetailModel.toDatabase(): SummaryDetailEntity = SummaryDetailEntity(
    summaryId = summaryId,
    createdAtEpochSeconds = createdAtEpochSeconds,
    headline = headline,
    commentary = commentary,
    analysisPeriodHours = analysisPeriodHours,
)

fun SummaryCoinModel.toDatabase(summaryId: String, position: Int): SummaryCoinEntity = SummaryCoinEntity(
    summaryId = summaryId,
    coinId = coinId,
    position = position,
    name = name,
    symbol = symbol,
    periodChange = periodChange,
    change24h = change24h,
    commentary = commentary,
    scenario = scenario,
)
