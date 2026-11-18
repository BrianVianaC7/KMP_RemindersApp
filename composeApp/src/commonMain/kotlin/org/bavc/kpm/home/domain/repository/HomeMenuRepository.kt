package org.bavc.kpm.home.domain.repository

import org.bavc.kpm.home.domain.model.HomeMenuModel

interface HomeMenuRepository {
    fun getMenuItems(): List<HomeMenuModel>
}
