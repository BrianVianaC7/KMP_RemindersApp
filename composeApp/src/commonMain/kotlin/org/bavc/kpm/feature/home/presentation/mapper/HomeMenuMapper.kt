package org.bavc.kpm.feature.home.presentation.mapper

import kmp.composeapp.generated.resources.Res
import kmp.composeapp.generated.resources.explore_title
import kmp.composeapp.generated.resources.home_title
import kmp.composeapp.generated.resources.summaries_title
import org.bavc.kpm.feature.home.domain.model.HomeMenuIcon
import org.bavc.kpm.feature.home.domain.model.HomeMenuLabel
import org.bavc.kpm.feature.home.domain.model.HomeMenuModel
import org.bavc.kpm.feature.home.presentation.HomeMenuItemUi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.ui.graphics.vector.ImageVector

fun HomeMenuModel.toUi(): HomeMenuItemUi = HomeMenuItemUi(
    label = when (label) {
        HomeMenuLabel.MY_COINS -> Res.string.home_title
        HomeMenuLabel.EXPLORE -> Res.string.explore_title
        HomeMenuLabel.SUMMARIES -> Res.string.summaries_title
    },
    selectedIcon = selectedIcon.toImageVector(),
    unselectedIcon = unselectedIcon.toImageVector(),
    action = action,
)

private fun HomeMenuIcon.toImageVector(): ImageVector = when (this) {
    HomeMenuIcon.COINS_SELECTED -> Icons.Filled.BarChart
    HomeMenuIcon.COINS_UNSELECTED -> Icons.Outlined.BarChart
    HomeMenuIcon.EXPLORE_SELECTED -> Icons.Filled.Explore
    HomeMenuIcon.EXPLORE_UNSELECTED -> Icons.Outlined.Explore
    HomeMenuIcon.SUMMARIES_SELECTED -> Icons.AutoMirrored.Filled.Article
    HomeMenuIcon.SUMMARIES_UNSELECTED -> Icons.AutoMirrored.Outlined.Article
}
