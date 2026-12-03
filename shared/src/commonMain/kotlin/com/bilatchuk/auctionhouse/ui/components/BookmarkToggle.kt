package com.bilatchuk.auctionhouse.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.bilatchuk.auctionhouse.ui.theme.Noir

@Composable
fun BookmarkToggle(
    saved: Boolean,
    onToggle: () -> Unit,
    description: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Box(
        modifier
            .size(44.dp)
            .toggleable(value = saved, enabled = enabled, role = Role.Checkbox, onValueChange = { onToggle() })
            .semantics { contentDescription = description }
            .alpha(if (enabled) 1f else 0.5f),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(width = 16.dp, height = 22.dp)) {
            val stroke = 1.5.dp.toPx()
            val inset = stroke / 2
            val path = Path().apply {
                moveTo(inset, inset)
                lineTo(size.width - inset, inset)
                lineTo(size.width - inset, size.height - inset)
                lineTo(size.width / 2, size.height * 0.72f)
                lineTo(inset, size.height - inset)
                close()
            }
            if (saved) drawPath(path, Noir.Gold, style = Fill)
            drawPath(path, Noir.Gold, style = Stroke(width = stroke, join = StrokeJoin.Miter))
        }
    }
}
