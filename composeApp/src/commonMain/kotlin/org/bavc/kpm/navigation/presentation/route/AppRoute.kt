package org.bavc.kpm.navigation.presentation.route

import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute {
    @Serializable
    data object MainGraph : AppRoute

    @Serializable
    data object Main : AppRoute

    @Serializable
    data class SummaryDetail(val summaryId: String) : AppRoute
}
