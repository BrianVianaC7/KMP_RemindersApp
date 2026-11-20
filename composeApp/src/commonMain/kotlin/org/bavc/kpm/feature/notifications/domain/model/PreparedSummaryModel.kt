package org.bavc.kpm.feature.notifications.domain.model

import org.bavc.kpm.feature.summaries.domain.model.SummaryModel
import org.bavc.kpm.feature.summarydetail.domain.model.SummaryDetailModel

data class PreparedSummaryModel(val summary: SummaryModel, val detail: SummaryDetailModel)
