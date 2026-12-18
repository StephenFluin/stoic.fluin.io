package io.fluin.stoic.data

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

private val emphasis = Regex("""\*\*(.+?)\*\*|\*(.+?)\*""")

/** The descriptions only use **bold** and *italic*; render those and leave the rest as text. */
fun markdownToAnnotated(text: String): AnnotatedString = buildAnnotatedString {
    var index = 0
    for (match in emphasis.findAll(text)) {
        append(text, index, match.range.first)
        val bold = match.groups[1]?.value
        if (bold != null) {
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(bold) }
        } else {
            withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(match.groups[2]!!.value) }
        }
        index = match.range.last + 1
    }
    append(text, index, text.length)
}

fun markdownToPlain(text: String): String = emphasis.replace(text) { it.groups[1]?.value ?: it.groups[2]!!.value }
