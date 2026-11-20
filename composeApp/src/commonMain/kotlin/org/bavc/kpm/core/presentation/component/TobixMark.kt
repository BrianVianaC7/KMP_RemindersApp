package org.bavc.kpm.core.presentation.component

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path

@Composable
fun TobixMark(modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    Canvas(modifier) {
        val star = Path().apply {
            moveTo(size.width / 2, 0f)
            quadraticTo(size.width * .57f, size.height * .43f, size.width, size.height / 2)
            quadraticTo(size.width * .57f, size.height * .57f, size.width / 2, size.height)
            quadraticTo(size.width * .43f, size.height * .57f, 0f, size.height / 2)
            quadraticTo(size.width * .43f, size.height * .43f, size.width / 2, 0f)
            close()
        }
        drawPath(star, color)
    }
}
