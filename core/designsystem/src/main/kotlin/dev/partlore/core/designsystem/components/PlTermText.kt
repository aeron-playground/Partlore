package dev.partlore.core.designsystem.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import dev.partlore.core.designsystem.theme.PartloreLayout
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.model.TermLinks
import dev.partlore.core.model.TextPiece

/** Text where each `[[word]]` gets a dotted underline; with [onTerm], a tap sends the word. */
@Composable
fun PlTermText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = PartloreTheme.typography.bodyM,
    color: Color = PartloreTheme.colors.textPrimary,
    onTerm: ((String) -> Unit)? = null,
) {
    if (onTerm == null) {
        Text(TermLinks.plain(text), modifier, style = style, color = color)
        return
    }
    val currentOnTerm by rememberUpdatedState(onTerm)
    val pieces = remember(text) { TermLinks.pieces(text) }
    val annotated =
        remember(pieces, color) {
            // No solid underline: the dotted one is drawn below, from the laid-out lines.
            val linkStyle = TextLinkStyles(SpanStyle(color = color, textDecoration = TextDecoration.None))
            buildAnnotatedString {
                pieces.forEach { piece ->
                    when (piece) {
                        is TextPiece.Plain -> append(piece.text)

                        is TextPiece.Link ->
                            withLink(LinkAnnotation.Clickable(piece.text, linkStyle) { currentOnTerm(piece.text) }) {
                                append(piece.text)
                            }
                    }
                }
            }
        }
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val underline = PartloreTheme.colors.primary
    Text(
        annotated,
        modifier.drawBehind { layout?.let { termUnderlines(it, annotated, underline) } },
        style = style,
        color = color,
        onTextLayout = { layout = it },
    )
}

// One dotted run per line, so a word that wraps is marked on both lines.
private fun DrawScope.termUnderlines(layout: TextLayoutResult, text: AnnotatedString, color: Color) {
    val effect = PathEffect.dashPathEffect(floatArrayOf(PartloreLayout.termDash.toPx(), PartloreLayout.termGap.toPx()))
    text.getLinkAnnotations(0, text.length).forEach { link ->
        val firstChar = link.start
        val lastChar = link.end - 1
        val firstLine = layout.getLineForOffset(firstChar)
        val lastLine = layout.getLineForOffset(lastChar)
        for (line in firstLine..lastLine) {
            val start = if (line == firstLine) layout.getBoundingBox(firstChar).left else layout.getLineLeft(line)
            val end = if (line == lastLine) layout.getBoundingBox(lastChar).right else layout.getLineRight(line)
            val y = layout.getLineBaseline(line) + PartloreLayout.termOffset.toPx()
            drawLine(color, Offset(start, y), Offset(end, y), PartloreLayout.termStroke.toPx(), pathEffect = effect)
        }
    }
}
