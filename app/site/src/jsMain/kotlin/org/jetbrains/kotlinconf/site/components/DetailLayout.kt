package org.jetbrains.kotlinconf.site.components

import com.varabyte.kobweb.silk.style.CssLayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.autoLength
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.theme.*

/** The page of a session or of a speaker: one column, or two on a large screen. */
val DetailStyle = CssStyle {
    base { Modifier.padding(left = 12.px, right = 12.px, bottom = 24.px).display(DisplayStyle.Flex).flexDirection(FlexDirection.Column) }
    mediumUp { Modifier.padding(top = 24.px, bottom = 24.px, left = 80.px, right = 24.px).position(Position.Relative) }
    large {
        Modifier.display(DisplayStyle.Grid).gridTemplateColumns { size(1.fr); size(1.fr) }.columnGap(48.px)
            .alignItems(AlignItems.FlexStart)
    }
}

/** What stays in the middle of a medium screen. */
@CssLayer("component-styles")
val DetailWidthStyle = CssStyle {
    base { Modifier.width(100.percent) }
    mediumUp { Modifier.maxWidth(640.px).margin(leftRight = autoLength) }
    large { Modifier.maxWidth(100.percent) }
}

val DetailTitleStyle = CssStyle(extraModifier = { DetailWidthStyle.toModifier() }) {
    base { Modifier.padding(topBottom = 24.px) }
    mediumUp { Modifier.padding(top = 0.px, bottom = 24.px) }
    large { Modifier.gridColumn(1, 3) }
}

/** One of the two columns; on a smaller screen its parts mix with the other's, by their `order`. */
val DetailColumnStyle = CssStyle(extraModifier = { DetailWidthStyle.toModifier() }) {
    base { Modifier.display(DisplayStyle.Contents) }
    large { Modifier.display(DisplayStyle.Block).minWidth(0.px) }
}

val DetailBackStyle = CssStyle {
    base { Modifier.display(DisplayStyle.None) }
    mediumUp { Modifier.display(DisplayStyle.Block).position(Position.Absolute).left(24.px).top(24.px) }
}

val CompactHeaderStyle = CssStyle {
    mediumUp { Modifier.display(DisplayStyle.None) }
}

@Composable
fun DetailLayout(
    pageName: String,
    parent: String,
    title: @Composable () -> Unit,
    main: @Composable () -> Unit,
    side: @Composable () -> Unit,
) {
    BackHeader(pageName, parent, heading = false, CompactHeaderStyle.toModifier())
    Div(DetailStyle.toModifier().toAttrs()) {
        BackLink(parent, DetailBackStyle.toModifier(), large = true)
        Div(DetailTitleStyle.toModifier().toAttrs()) { title() }
        Div(DetailColumnStyle.toModifier().toAttrs()) { main() }
        Div(DetailColumnStyle.toModifier().toAttrs()) { side() }
    }
}

/** A part of a [DetailLayout], at its [order] in one column. */
@Composable
fun DetailPart(order: Int, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Div(DetailWidthStyle.toModifier().then(SumMarginsStyle.toModifier()).order(order).then(modifier).toAttrs()) { content() }
}
