package org.bavc.kpm.feature.followedcoins.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.core.domain.model.Coin
import org.bavc.kpm.feature.followedcoins.domain.repository.FollowedCoinsRepository

class GetFollowedCoinsUseCase(
    private val repository: FollowedCoinsRepository,
) {
    operator fun invoke(): Flow<List<Coin>> = repository.getFollowedCoins()
}
