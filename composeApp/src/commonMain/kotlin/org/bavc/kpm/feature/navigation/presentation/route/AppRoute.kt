package org.bavc.kpm.feature.navigation.presentation.route

import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute {
    @Serializable
    data object Splash : AppRoute

    @Serializable
    data object MainGraph : AppRoute

    @Serializable
    data object Main : AppRoute

    @Serializable
    data object ReminderSettings : AppRoute

    @Serializable
    data object ReminderPreview : AppRoute

    @Serializable
    data class SummaryDetail(val summaryId: String) : AppRoute

    @Serializable
    data class CoinDetail(val coinId: String) : AppRoute
}
