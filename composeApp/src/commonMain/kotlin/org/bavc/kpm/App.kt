package org.bavc.kpm


import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import org.bavc.kpm.coins.presentation.CoinsScreen
import org.bavc.kpm.theme.CoinRoutineTheme

@Composable
@Preview
fun App() {
    CoinRoutineTheme {
        CoinsScreen()
    }
}