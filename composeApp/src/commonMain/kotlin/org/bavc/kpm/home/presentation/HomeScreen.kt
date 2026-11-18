package org.bavc.kpm.home.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kmp.composeapp.generated.resources.Res
import kmp.composeapp.generated.resources.home_subtitle
import kmp.composeapp.generated.resources.home_title
import org.bavc.kpm.core.presentation.component.TobixScreenHeader
import org.jetbrains.compose.resources.stringResource

@Composable
fun HomeScreen() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            TobixScreenHeader(
                title = stringResource(Res.string.home_title),
                subtitle = stringResource(Res.string.home_subtitle),
            )
        }
    }
}
