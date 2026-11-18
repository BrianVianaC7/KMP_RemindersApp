package org.bavc.kpm.feature.home.presentation

import org.bavc.kpm.feature.home.domain.model.HomeMenuAction
import androidx.compose.ui.graphics.vector.ImageVector
import org.jetbrains.compose.resources.StringResource

data class HomeUiState(
    val menuItems: List<HomeMenuItemUi> = emptyList(),
)

data class HomeMenuItemUi(
    val label: StringResource,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val action: HomeMenuAction,
)

sealed interface HomeEvent {
    data class OnMenuItemClick(val action: HomeMenuAction) : HomeEvent
    data object OnBackClick : HomeEvent
}

sealed interface HomeEffect {
    data class NavigateTo(val action: HomeMenuAction) : HomeEffect
}
