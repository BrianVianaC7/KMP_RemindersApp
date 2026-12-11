package org.bavc.kpm

import androidx.compose.runtime.Composable
import org.bavc.kpm.feature.navigation.presentation.AppNavGraph
import org.bavc.kpm.core.presentation.theme.TobixTheme
import androidx.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    TobixTheme {
        AppNavGraph()
    }
}
