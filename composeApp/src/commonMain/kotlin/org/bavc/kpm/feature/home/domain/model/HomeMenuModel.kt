package org.bavc.kpm.feature.home.domain.model

data class HomeMenuModel(
    val label: HomeMenuLabel,
    val selectedIcon: HomeMenuIcon,
    val unselectedIcon: HomeMenuIcon,
    val action: HomeMenuAction,
)

enum class HomeMenuLabel {
    MY_COINS,
    EXPLORE,
    SUMMARIES,
}

enum class HomeMenuIcon {
    COINS_SELECTED,
    COINS_UNSELECTED,
    EXPLORE_SELECTED,
    EXPLORE_UNSELECTED,
    SUMMARIES_SELECTED,
    SUMMARIES_UNSELECTED,
}

enum class HomeMenuAction {
    MY_COINS,
    EXPLORE,
    SUMMARIES,
}
