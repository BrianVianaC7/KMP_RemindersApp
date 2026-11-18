package org.bavc.kpm.feature.mycoins.domain.usecase

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.transformLatest
import org.bavc.kpm.feature.coins.domain.usecase.ObserveCoinPricesUseCase
import org.bavc.kpm.feature.coins.domain.usecase.GetCoinDetailsUseCase
import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.feature.followedcoins.domain.usecase.GetFollowedCoinsUseCase
import org.bavc.kpm.feature.mycoins.domain.model.MyCoinModel
import org.bavc.kpm.feature.mycoins.domain.model.MyCoinsModel

class GetMyCoinsUseCase(
    private val getFollowedCoinsUseCase: GetFollowedCoinsUseCase,
    private val getCoinDetailsUseCase: GetCoinDetailsUseCase,
    private val observeCoinPricesUseCase: ObserveCoinPricesUseCase,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<MyCoinsModel> = getFollowedCoinsUseCase()
        .transformLatest { followedCoins ->
            emit(MyCoinsModel(coins = followedCoins.map { MyCoinModel(coin = it) }, isRefreshing = followedCoins.isNotEmpty()))
            if (followedCoins.isEmpty()) return@transformLatest

            emit(MyCoinsModel(coins = coroutineScope {
                followedCoins.map { coin ->
                    async {
                        when (val result = getCoinDetailsUseCase(coin.id)) {
                            is Result.Success -> MyCoinModel(coin = coin, price = result.data.price, change24h = result.data.change)
                            is Result.Error -> MyCoinModel(coin = coin)
                        }
                    }
                }.awaitAll()
            }))
        }
        .combine(observeCoinPricesUseCase()) { result, prices ->
            result.copy(coins = result.coins.map { coin ->
                prices[coin.coin.id]?.let { quote ->
                    coin.copy(price = quote.price, change24h = quote.change)
                } ?: coin
            })
        }
}
