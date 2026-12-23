package org.jetbrains.kotlinconf.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.TextOverflow
import com.varabyte.kobweb.compose.css.WhiteSpace
import com.varabyte.kobweb.compose.dom.GenericTag
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.overflow
import com.varabyte.kobweb.compose.ui.modifiers.textOverflow
import com.varabyte.kobweb.compose.ui.modifiers.whiteSpace
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.GeneralKind
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.kotlinconf.site.theme.Brand
import org.jetbrains.kotlinconf.site.theme.Text1Style
import org.w3c.dom.HTMLElement
import org.jetbrains.compose.web.dom.Text as DomText

/** A text in a [style] of the theme, with its [highlights]; [tag] says what it is: a heading, a paragraph… */
@Composable
fun Text(
    text: String,
    modifier: Modifier = Modifier,
    style: CssStyle<GeneralKind> = Text1Style,
    tag: String = "div",
    highlights: List<IntRange> = emptyList(),
) {
    GenericTag<HTMLElement>(tag, attrs = style.toModifier().then(modifier).toAttrs()) {
        HighlightedText(text, highlights)
    }
}

/** The same for any [content]: a link in a heading, an icon before the text… */
@Composable
fun Text(style: CssStyle<GeneralKind>, modifier: Modifier = Modifier, tag: String = "div", content: @Composable () -> Unit) {
    GenericTag<HTMLElement>(tag, attrs = style.toModifier().then(modifier).toAttrs()) { content() }
}

@Composable
fun HighlightedText(text: String, highlights: List<IntRange>) {
    var end = 0
    highlights.filter { !it.isEmpty() && it.first >= end && it.last in text.indices }.forEach { range ->
        if (range.first > end) DomText(text.substring(end, range.first))
        GenericTag<HTMLElement>("mark", attrs = HighlightStyle.toModifier().toAttrs()) { DomText(text.substring(range)) }
        end = range.last + 1
    }
    if (end < text.length) DomText(text.substring(end))
}

val HighlightStyle = CssStyle.base { Modifier.color(Brand.White).backgroundColor(Brand.Primary) }

/** Lines and spaces as they are in the text. */
fun Modifier.preserveLines() = whiteSpace(WhiteSpace.PreWrap)

/** At most [lines] lines, then "…". */
fun Modifier.maxLines(lines: Int) =
    if (lines == 1) {
        whiteSpace(WhiteSpace.NoWrap).overflow(Overflow.Hidden).textOverflow(TextOverflow.Ellipsis)
    } else {
        overflow(Overflow.Hidden).styleModifier {
            // No type for line-clamp, which still works through the old flexible box
            property("display", "-webkit-box")
            property("-webkit-box-orient", "vertical")
            property("-webkit-line-clamp", lines)
        }
    }
