package org.bavc.kpm.feature.summarydetail.presentation.mapper

import kotlin.math.abs
import kotlin.math.roundToLong
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.bavc.kpm.feature.summarydetail.domain.model.SummaryDetailModel
import org.bavc.kpm.feature.summarydetail.domain.model.SummaryCoinModel
import org.bavc.kpm.feature.summarydetail.presentation.SummaryDetailUi
import org.bavc.kpm.feature.summarydetail.presentation.SummaryCoinUi

fun SummaryDetailModel.toUi(): SummaryDetailUi {
    val dateTime = Instant.fromEpochSeconds(createdAtEpochSeconds)
        .toLocalDateTime(TimeZone.currentSystemDefault())
    return SummaryDetailUi(
        date = "${dateTime.day.toString().padStart(2, '0')}/${(dateTime.month.ordinal + 1).toString().padStart(2, '0')}/${dateTime.year}",
        time = "${dateTime.hour.toString().padStart(2, '0')}:${dateTime.minute.toString().padStart(2, '0')}",
        headline = headline,
        analysisPeriodHours = analysisPeriodHours,
        isSample = summaryId.startsWith("sample-"),
        commentary = commentary,
        coins = coins.map { it.toUi(analysisPeriodHours) },
    )
}

fun SummaryCoinModel.toUi(analysisPeriodHours: Int): SummaryCoinUi = SummaryCoinUi(
    coinId = coinId,
    name = name,
    symbol = symbol,
    periodChange = periodChange.toPercentage(),
    analysisPeriodHours = analysisPeriodHours,
    change24h = change24h.toPercentage(),
    isPeriodPositive = periodChange >= 0,
    is24hPositive = change24h >= 0,
    commentary = commentary,
    scenario = scenario,
)

private fun Double.toPercentage(): String {
    val tenths = (this * 10).roundToLong()
    val sign = if (tenths > 0) "+" else if (tenths < 0) "−" else ""
    return "$sign${abs(tenths) / 10}.${abs(tenths) % 10}%"
}
