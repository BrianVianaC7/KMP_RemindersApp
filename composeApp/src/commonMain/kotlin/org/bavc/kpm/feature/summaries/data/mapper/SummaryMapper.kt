package org.bavc.kpm.feature.summaries.data.mapper

import org.bavc.kpm.feature.summaries.data.local.entities.SummaryEntity
import org.bavc.kpm.feature.summaries.domain.model.SummaryModel

fun SummaryEntity.toDomain(): SummaryModel = SummaryModel(
    id = id,
    createdAtEpochSeconds = createdAtEpochSeconds,
    headline = headline,
    preview = preview,
    coinCount = coinCount,
)

fun SummaryModel.toDatabase(): SummaryEntity = SummaryEntity(
    id = id,
    createdAtEpochSeconds = createdAtEpochSeconds,
    headline = headline,
    preview = preview,
    coinCount = coinCount,
)
