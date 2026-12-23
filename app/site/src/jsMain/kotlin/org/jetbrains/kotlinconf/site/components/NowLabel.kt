package org.jetbrains.kotlinconf.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.modifiers.rotate
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssLayer
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.GeneralKind
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import kotlin.time.Duration.Companion.milliseconds
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.resources.Icons
import org.jetbrains.kotlinconf.site.resources.Strings
import org.jetbrains.kotlinconf.site.theme.*
import org.jetbrains.kotlinconf.ui.components.NowButtonState

@Composable
fun NowLabel(style: CssStyle<GeneralKind> = Text2Style) {
    Row(Modifier.gap(4.px).flexShrink(0).color(Palette.AccentText.value()), verticalAlignment = Alignment.CenterVertically) {
        Dot(Palette.AccentText.value())
        Text(Strings.now, style = style, tag = "span")
    }
}

/** Shows [content] with Compose's default fade. */
@Composable
fun FadingVisibility(visible: Boolean, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible,
        enter = Motion.MediumLow.on("opacity"),
        exit = Motion.MediumLow.on("opacity"),
        exitDuration = 300.milliseconds,
        content = content,
    )
}

val NowButtonStyle = CssStyle(extraModifier = { RippleStyle.toModifier() }) {
    base {
        Modifier
            .display(DisplayStyle.Flex).alignItems(AlignItems.Center).justifyContent(JustifyContent.Center)
            .minWidth(72.px).minHeight(36.px)
            .borderRadius(topRight = 18.px, bottomRight = 18.px)
            .backgroundColor(Brand.Primary).color(Brand.White).padding(left = 6.px)
            .transition(*Motion.Default.on("background-color", "color", "padding-left"))
    }
    cssRule(":disabled") {
        Modifier.backgroundColor(Palette.TileBackground.value()).color(Palette.NoteText.value()).padding(left = 0.px)
    }
    cssRule(":disabled > .now-arrow") { Modifier.width(0.px).opacity(0) }
}

@CssLayer("component-styles")
val NowArrowStyle = CssStyle.base {
    Modifier.width(18.px).padding(left = 2.px).transition(*Motion.MediumLow.on("width", "opacity"))
}

/** Leads to the sessions of now, which are where its arrow points. */
@Composable
fun NowButton(state: NowButtonState, onClick: () -> Unit) {
    PlainButton(onClick, NowButtonStyle.toModifier(), enabled = state != NowButtonState.Current) {
        Text(Strings.now, style = Text2Style, tag = "span")
        Div(NowArrowStyle.toModifier().toAttrs()) {
            Icon(Icons.ArrowDown16, Modifier.thenIf(state == NowButtonState.After) { Modifier.rotate(180.deg) }, 16.px)
        }
    }
}
