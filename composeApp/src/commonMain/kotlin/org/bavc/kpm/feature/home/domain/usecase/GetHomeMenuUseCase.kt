package org.bavc.kpm.feature.home.domain.usecase

import org.bavc.kpm.feature.home.domain.model.HomeMenuModel
import org.bavc.kpm.feature.home.domain.repository.HomeMenuRepository

class GetHomeMenuUseCase(
    private val homeMenuRepository: HomeMenuRepository,
) {
    operator fun invoke(): List<HomeMenuModel> {
        return homeMenuRepository.getMenuItems()
    }
}
