package org.bavc.kpm.feature.followedcoins.domain.usecase

import org.bavc.kpm.core.domain.model.Coin
import org.bavc.kpm.feature.followedcoins.domain.repository.FollowedCoinsRepository

class FollowCoinUseCase(
    private val repository: FollowedCoinsRepository,
) {
    suspend operator fun invoke(coin: Coin): Boolean = repository.follow(coin, limit = 5)
}
