package org.bavc.kpm.core.presentation.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import kmp.composeapp.generated.resources.Res
import kmp.composeapp.generated.resources.tobix_name
import org.jetbrains.compose.resources.stringResource

@Composable
fun TobixScreenHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val brandColor = MaterialTheme.colorScheme.primary
            Canvas(modifier = Modifier.size(26.dp)) {
                val star = Path().apply {
                    moveTo(size.width / 2, 0f)
                    quadraticTo(size.width * .57f, size.height * .43f, size.width, size.height / 2)
                    quadraticTo(size.width * .57f, size.height * .57f, size.width / 2, size.height)
                    quadraticTo(size.width * .43f, size.height * .57f, 0f, size.height / 2)
                    quadraticTo(size.width * .43f, size.height * .43f, size.width / 2, 0f)
                    close()
                }
                drawPath(star, brandColor)
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(Res.string.tobix_name),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(28.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
