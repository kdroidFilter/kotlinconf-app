package org.jetbrains.kotlinconf.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.theme.*

val CardTagStyle = CssStyle {
    base {
        Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center)
            .minHeight(20.px).padding(leftRight = 4.px).borderRadius(4.px)
            .backgroundColor(Palette.TileBackground.value()).color(Palette.SecondaryText.value())
            .transition(*Motion.Default.on("background-color", "color"))
    }
    cssRule(".selected") { Modifier.backgroundColor(Brand.Primary).color(Brand.White) }
    cssRule(".large") { Modifier.minHeight(24.px).padding(leftRight = 8.px) }
}

@Composable
fun CardTag(label: String, selected: Boolean = false, large: Boolean = false) {
    Div(
        CardTagStyle.toModifier()
            .thenIf(selected) { Modifier.classNames("selected") }
            .thenIf(large) { Modifier.classNames("large") }
            .toAttrs(),
    ) { Text(label, style = Text2Style, tag = "span") }
}

@Composable
fun TagList(tags: Collection<String>, selected: Collection<String> = emptyList(), modifier: Modifier = Modifier) {
    Row(Modifier.flexWrap(FlexWrap.Wrap).gap(4.px).then(modifier)) {
        tags.forEach { CardTag(it, it in selected) }
    }
}
