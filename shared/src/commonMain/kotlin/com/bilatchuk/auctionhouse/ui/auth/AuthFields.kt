package com.bilatchuk.auctionhouse.ui.auth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bilatchuk.auctionhouse.ui.theme.Noir

@Composable
internal fun AuthField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    modifier: Modifier = Modifier,
    error: String? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    labelAction: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val border = when {
        error != null -> Noir.Danger
        focused -> Noir.Gold
        else -> Noir.GoldLineStrong
    }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelMedium, color = Noir.Muted)
            labelAction?.invoke()
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Noir.Ink, fontSize = 15.sp),
            cursorBrush = SolidColor(Noir.Gold),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
            interactionSource = interaction,
            decorationBox = { input ->
                Row(
                    Modifier
                        .heightIn(min = 52.dp)
                        .background(Noir.Surface)
                        .border(1.dp, border)
                        .padding(start = 16.dp, end = if (trailing == null) 16.dp else 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) {
                            Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = Noir.Faint)
                        }
                        input()
                    }
                    trailing?.invoke()
                }
            },
        )
        if (error != null) AuthError(error)
    }
}

@Composable
internal fun AuthError(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 18.sp), color = Noir.Danger)
}

@Composable
internal fun PasswordToggle(visible: Boolean, description: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(44.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        EyeIcon(if (visible) Noir.Gold else Noir.Muted)
    }
}

@Composable
private fun EyeIcon(color: Color) {
    Canvas(Modifier.size(20.dp)) {
        val unit = size.width / 24f
        val outline = Path().apply {
            moveTo(2 * unit, 12 * unit)
            cubicTo(2 * unit, 12 * unit, 5.5f * unit, 5 * unit, 12 * unit, 5 * unit)
            cubicTo(18.5f * unit, 5 * unit, 22 * unit, 12 * unit, 22 * unit, 12 * unit)
            cubicTo(22 * unit, 12 * unit, 18.5f * unit, 19 * unit, 12 * unit, 19 * unit)
            cubicTo(5.5f * unit, 19 * unit, 2 * unit, 12 * unit, 2 * unit, 12 * unit)
            close()
        }
        val stroke = Stroke(1.5f * unit)
        drawPath(outline, color, style = stroke)
        drawCircle(color, 3 * unit, Offset(12 * unit, 12 * unit), style = stroke)
    }
}

@Composable
internal fun AuthCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: @Composable () -> Unit,
) {
    Row(
        modifier.fillMaxWidth().toggleable(checked, role = Role.Checkbox, onValueChange = onCheckedChange),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier
                .padding(top = 1.dp)
                .size(18.dp)
                .background(if (checked) Noir.Gold else Noir.Surface)
                .border(1.dp, if (checked) Noir.Gold else Noir.GoldLineStrong),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                Canvas(Modifier.size(12.dp)) {
                    val tick = Path().apply {
                        moveTo(size.width * 0.1f, size.height * 0.55f)
                        lineTo(size.width * 0.4f, size.height * 0.82f)
                        lineTo(size.width * 0.9f, size.height * 0.2f)
                    }
                    drawPath(tick, Noir.Background, style = Stroke(1.8.dp.toPx()))
                }
            }
        }
        label()
    }
}

@Composable
internal fun SentIcon(modifier: Modifier = Modifier) {
    Canvas(modifier.size(124.dp)) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = 48.dp.toPx()
        drawCircle(Noir.Gold.copy(alpha = 0.06f), size.width / 2)
        drawCircle(Noir.Background, radius)
        drawCircle(Noir.GoldLineStrong, radius, style = Stroke(1.dp.toPx()))

        val unit = 40.dp.toPx() / 24f
        val origin = Offset(center.x - 12 * unit, center.y - 12 * unit)
        val stroke = Stroke(1.3f * unit)
        drawRect(Noir.Gold, origin + Offset(3 * unit, 6 * unit), Size(18 * unit, 12 * unit), style = stroke)
        val flap = Path().apply {
            moveTo(origin.x + 3 * unit, origin.y + 6 * unit)
            lineTo(origin.x + 12 * unit, origin.y + 13 * unit)
            lineTo(origin.x + 21 * unit, origin.y + 6 * unit)
        }
        drawPath(flap, Noir.Gold, style = stroke)
    }
}
