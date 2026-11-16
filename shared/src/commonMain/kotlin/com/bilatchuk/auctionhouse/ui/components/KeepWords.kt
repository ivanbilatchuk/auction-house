package com.bilatchuk.auctionhouse.ui.components

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.modifiers.TextAutoSizeLayoutScope
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em

object KeepWords : TextAutoSize {

    override fun TextAutoSizeLayoutScope.getFontSize(constraints: Constraints, text: AnnotatedString): TextUnit {
        for (step in 20 downTo 8) {
            val scale = step / 20f
            val layout = performLayout(constraints, text, scale.em)
            if (!layout.didOverflowWidth && !layout.breaksWord(text.text)) return scale.em
        }
        return 0.4f.em
    }

    private fun TextLayoutResult.breaksWord(text: String): Boolean =
        (0 until lineCount - 1).any { line ->
            val end = getLineEnd(line)
            end in 1 until text.length && !text[end - 1].isWhitespace() && text[end - 1] != '-' && !text[end].isWhitespace()
        }

    override fun equals(other: Any?): Boolean = other === this

    override fun hashCode(): Int = 0
}
