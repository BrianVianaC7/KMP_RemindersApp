package org.bavc.kpm.feature.home.data.provider

import org.bavc.kpm.feature.home.domain.model.HomeMenuAction
import org.bavc.kpm.feature.home.domain.model.HomeMenuIcon
import org.bavc.kpm.feature.home.domain.model.HomeMenuLabel
import org.bavc.kpm.feature.home.domain.model.HomeMenuModel

object HomeMenuProvider {

    fun getMenuItems(): List<HomeMenuModel> = listOf(
        HomeMenuModel(
            label = HomeMenuLabel.MY_COINS,
            selectedIcon = HomeMenuIcon.COINS_SELECTED,
            unselectedIcon = HomeMenuIcon.COINS_UNSELECTED,
            action = HomeMenuAction.MY_COINS,
        ),
        HomeMenuModel(
            label = HomeMenuLabel.EXPLORE,
            selectedIcon = HomeMenuIcon.EXPLORE_SELECTED,
            unselectedIcon = HomeMenuIcon.EXPLORE_UNSELECTED,
            action = HomeMenuAction.EXPLORE,
        ),
        HomeMenuModel(
            label = HomeMenuLabel.SUMMARIES,
            selectedIcon = HomeMenuIcon.SUMMARIES_SELECTED,
            unselectedIcon = HomeMenuIcon.SUMMARIES_UNSELECTED,
            action = HomeMenuAction.SUMMARIES,
        ),
    )
}
