package org.bavc.kpm.feature.followedcoins.data.mapper

import kotlin.time.Clock
import org.bavc.kpm.core.domain.model.Coin
import org.bavc.kpm.feature.followedcoins.data.local.entities.FollowedCoinEntity

fun FollowedCoinEntity.toDomain(): Coin = Coin(
    id = coinId,
    name = name,
    symbol = symbol,
    iconUrl = iconUrl,
)

fun Coin.toDatabase(): FollowedCoinEntity = FollowedCoinEntity(
    coinId = id,
    name = name,
    symbol = symbol,
    iconUrl = iconUrl,
    followedAtEpochSeconds = Clock.System.now().epochSeconds,
)
