package org.bavc.kpm.coins.domain.repository

import org.bavc.kpm.coins.domain.model.CoinModel
import org.bavc.kpm.coins.domain.model.PriceModel
import org.bavc.kpm.core.domain.error.DataError
import org.bavc.kpm.core.common.result.Result

interface CoinsRepository {

    suspend fun getListOfCoins(): Result<List<CoinModel>, DataError.Remote>

    suspend fun getCoinById(coinId: String): Result<CoinModel, DataError.Remote>

    suspend fun getPriceHistory(coinId: String): Result<List<PriceModel>, DataError.Remote>

}