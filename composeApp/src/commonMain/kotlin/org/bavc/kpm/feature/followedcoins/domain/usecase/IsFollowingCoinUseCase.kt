package org.bavc.kpm.feature.followedcoins.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.feature.followedcoins.domain.repository.FollowedCoinsRepository

class IsFollowingCoinUseCase(
    private val repository: FollowedCoinsRepository,
) {
    operator fun invoke(coinId: String): Flow<Boolean> = repository.isFollowing(coinId)
}
