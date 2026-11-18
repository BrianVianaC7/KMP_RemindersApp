package org.bavc.kpm.feature.home.domain.repository

import org.bavc.kpm.feature.home.domain.model.HomeMenuModel

interface HomeMenuRepository {
    fun getMenuItems(): List<HomeMenuModel>
}
