package org.bavc.kpm

import androidx.compose.ui.window.ComposeUIViewController


fun MainViewController() = ComposeUIViewController(
    configure = {
        initializeIosApplication()
    }
) { App() }