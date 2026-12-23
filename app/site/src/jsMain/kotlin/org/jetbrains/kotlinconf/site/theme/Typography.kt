package org.jetbrains.kotlinconf.site.theme

import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.fontSize
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.lineHeight
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.cssRem

/** Compose's sp: it follows the text size chosen in the browser. */
val Number.sp get() = (toDouble() / 16).cssRem

/**
 * Compose cuts the line height above the first line and under the last one. `text-box` does the same cut, to the same
 * pixel; a browser without it (Firefox) leaves a few pixels more around the texts.
 */
fun textStyle(fontSize: Int, lineHeight: Int, weight: FontWeight = FontWeight.Normal): Modifier =
    Modifier
        .display(DisplayStyle.Block)
        .fontSize(fontSize.sp)
        .lineHeight(lineHeight.sp)
        .fontWeight(weight)
        .styleModifier { property("text-box", "trim-both text") } // no type for text-box

val H1Style = CssStyle.base { textStyle(30, 32, FontWeight.SemiBold) }
val H2Style = CssStyle.base { textStyle(22, 28, FontWeight.SemiBold) }
val H3Style = CssStyle.base { textStyle(16, 24, FontWeight.SemiBold) }
val H4Style = CssStyle.base { textStyle(13, 20, FontWeight.SemiBold) }
val Text1Style = CssStyle.base { textStyle(16, 24) }
val Text2Style = CssStyle.base { textStyle(13, 20) }
