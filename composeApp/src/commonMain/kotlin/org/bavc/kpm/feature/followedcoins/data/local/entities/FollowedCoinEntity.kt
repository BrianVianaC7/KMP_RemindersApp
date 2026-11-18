package org.bavc.kpm.feature.followedcoins.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class FollowedCoinEntity(
    @PrimaryKey val coinId: String,
    val name: String,
    val symbol: String,
    val iconUrl: String,
    val followedAtEpochSeconds: Long,
)
