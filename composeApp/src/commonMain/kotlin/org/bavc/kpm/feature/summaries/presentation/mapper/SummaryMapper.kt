package org.bavc.kpm.feature.summaries.presentation.mapper

import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.bavc.kpm.feature.summaries.domain.model.SummaryModel
import org.bavc.kpm.feature.summaries.presentation.SummaryItemUi

fun SummaryModel.toUi(): SummaryItemUi {
    val dateTime = Instant.fromEpochSeconds(createdAtEpochSeconds)
        .toLocalDateTime(TimeZone.currentSystemDefault())
    return SummaryItemUi(
        id = id,
        date = "${dateTime.day.toString().padStart(2, '0')}/${dateTime.month.ordinal.plus(1).toString().padStart(2, '0')}/${dateTime.year}",
        time = "${dateTime.hour.toString().padStart(2, '0')}:${dateTime.minute.toString().padStart(2, '0')}",
        headline = headline,
        preview = preview,
        coinCount = coinCount,
    )
}
