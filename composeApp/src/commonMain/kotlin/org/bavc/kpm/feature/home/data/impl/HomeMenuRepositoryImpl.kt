package org.bavc.kpm.feature.home.data.impl

import org.bavc.kpm.feature.home.data.provider.HomeMenuProvider
import org.bavc.kpm.feature.home.domain.model.HomeMenuModel
import org.bavc.kpm.feature.home.domain.repository.HomeMenuRepository

class HomeMenuRepositoryImpl(
    private val homeMenuProvider: HomeMenuProvider,
) : HomeMenuRepository {

    override fun getMenuItems(): List<HomeMenuModel> {
        return homeMenuProvider.getMenuItems()
    }
}
