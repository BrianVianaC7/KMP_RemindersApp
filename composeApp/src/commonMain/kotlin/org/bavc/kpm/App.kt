package org.bavc.kpm

import androidx.compose.runtime.Composable
import org.bavc.kpm.navigation.presentation.AppNavGraph
import org.bavc.kpm.theme.TobixTheme
import androidx.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    TobixTheme {
        AppNavGraph()
    }
}
