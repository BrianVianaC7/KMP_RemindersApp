package org.bavc.kpm.core.presentation.component

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun TobixMark(modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    Canvas(modifier) {
        // Match the launcher outline and keep its rounded stroke inside the drawing bounds.
        val strokeWidth = size.minDimension * 3.5f / 57.5f
        val side = size.minDimension - strokeWidth
        val left = (size.width - side) / 2
        val top = (size.height - side) / 2
        val star = Path().apply {
            moveTo(left, top + side / 2)
            quadraticTo(left + side * .43f, top + side * .43f, left + side / 2, top)
            quadraticTo(left + side * .57f, top + side * .43f, left + side, top + side / 2)
            quadraticTo(left + side * .57f, top + side * .57f, left + side / 2, top + side)
        }
        drawPath(star, color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
