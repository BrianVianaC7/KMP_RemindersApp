package org.bavc.kpm.feature.coindetail.domain.usecase

import org.bavc.kpm.feature.coins.domain.usecase.GetCoinDetailsUseCase
import org.bavc.kpm.feature.followedcoins.domain.usecase.FollowCoinUseCase
import org.bavc.kpm.feature.followedcoins.domain.usecase.UnfollowCoinUseCase
import org.bavc.kpm.feature.followedcoins.domain.usecase.IsFollowingCoinUseCase
import org.bavc.kpm.feature.summarydetail.domain.usecase.GetLatestCoinSummaryUseCase

data class CoinDetailUseCases(
    val getCoinDetailsUseCase: GetCoinDetailsUseCase,
    val isFollowingCoinUseCase: IsFollowingCoinUseCase,
    val followCoinUseCase: FollowCoinUseCase,
    val unfollowCoinUseCase: UnfollowCoinUseCase,
    val getLatestCoinSummaryUseCase: GetLatestCoinSummaryUseCase,
)
