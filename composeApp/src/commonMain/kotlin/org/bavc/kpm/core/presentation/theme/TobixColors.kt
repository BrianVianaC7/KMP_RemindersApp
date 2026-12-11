package org.bavc.kpm.core.presentation.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class TobixColorsPalette(
    val profitGreen: Color = Color.Unspecified,
    val lossRed: Color = Color.Unspecified,
)

val ProfitGreenColor = Color(color = 0xFF287446)
val LossRedColor = Color(color = 0xFFAA4B42)

val DarkProfitGreenColor = Color(color = 0xFFA9D5A0)
val DarkLossRedColor = Color(color = 0xFFF1B1A6)

val LightTobixColorsPalette = TobixColorsPalette(
    profitGreen = ProfitGreenColor,
    lossRed = LossRedColor,
)

val DarkTobixColorsPalette = TobixColorsPalette(
    profitGreen = DarkProfitGreenColor,
    lossRed = DarkLossRedColor,
)

val LocalTobixColorsPalette = compositionLocalOf { TobixColorsPalette() }