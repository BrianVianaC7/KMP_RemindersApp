package org.bavc.kpm

import androidx.compose.ui.window.ComposeUIViewController
import org.bavc.kpm.di.initKoin


fun MainViewController() = ComposeUIViewController(
    configure = {
        initKoin()
    }
) { App() }