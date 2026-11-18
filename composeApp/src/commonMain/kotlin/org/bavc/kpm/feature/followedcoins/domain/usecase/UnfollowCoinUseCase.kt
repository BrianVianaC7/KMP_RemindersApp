package org.bavc.kpm.feature.followedcoins.domain.usecase

import org.bavc.kpm.feature.followedcoins.domain.repository.FollowedCoinsRepository

class UnfollowCoinUseCase(
    private val repository: FollowedCoinsRepository,
) {
    suspend operator fun invoke(coinId: String) = repository.unfollow(coinId)
}
