package org.bavc.kpm.feature.navigation.presentation.route

import kotlinx.serialization.Serializable

@Serializable
sealed interface MainTabRoute {
    @Serializable
    data object MyCoins : MainTabRoute

    @Serializable
    data object Explore : MainTabRoute

    @Serializable
    data object Summaries : MainTabRoute
}
