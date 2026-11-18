package org.bavc.kpm.feature.summarydetail

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.bavc.kpm.feature.summaries.data.provider.SummariesProvider
import org.bavc.kpm.feature.summarydetail.data.provider.SummaryDetailProvider

class SummaryDetailProviderTest {
    @Test
    fun everyListedSummaryHasMatchingDetail() {
        SummariesProvider.getSummaries().forEach { summary ->
            val detail = assertNotNull(SummaryDetailProvider.getSummaryDetail(summary.id))
            assertEquals(summary.id, detail.summaryId)
            assertEquals(summary.createdAtEpochSeconds, detail.createdAtEpochSeconds)
            assertEquals(summary.headline, detail.headline)
            assertEquals(summary.coinCount, detail.coins.size)
            assertEquals(detail.coins.size, detail.coins.map { it.coinId }.distinct().size)
        }
    }

    @Test
    fun unknownIdDoesNotReturnAnUnrelatedSummary() {
        assertNull(SummaryDetailProvider.getSummaryDetail("unknown-summary"))
    }
}
