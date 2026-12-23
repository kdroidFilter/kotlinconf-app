package org.jetbrains.kotlinconf.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.compose.web.css.*
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.theme.*
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.HTMLCanvasElement

val SwitcherItemStyle = CssStyle(extraModifier = { RippleStyle.toModifier() }) {
    base {
        Modifier
            .flex(1, 1, 0.px).minWidth(0.px).minHeight(40.px).padding(topBottom = 6.px, leftRight = 14.px)
            .display(DisplayStyle.Flex).alignItems(AlignItems.Center).justifyContent(JustifyContent.Center)
            .borderRadius(PillRadius).border(2.px, LineStyle.Solid, Colors.Transparent)
            .background { color(Palette.TileBackground.value()); clip(com.varabyte.kobweb.compose.css.BackgroundClip.BorderBox) }
            .color(Palette.SecondaryText.value())
            .transition(*Motion.Default.on("background-color", "border-color", "color"))
    }
    cssRule("[aria-selected=true]") {
        Modifier.backgroundColor(Colors.Transparent).color(Palette.PrimaryText.value())
            .border { color(Palette.StrokeAccent.value()) }
    }
}

/** One choice among [items]; all of them take their [shortItems] name when one doesn't fit. */
@Composable
fun Switcher(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    shortItems: List<String>? = null,
) {
    var useShort by remember(items) { mutableStateOf(false) }
    Row(
        Modifier.gap(4.px).role("tablist").then(modifier),
        ref = com.varabyte.kobweb.compose.dom.disposableRef(items, shortItems) { row ->
            val observer = NativeResizeObserver {
                val itemWidth = (row.clientWidth - 4.0 * (items.size - 1)) / items.size - 32
                useShort = shortItems != null && items.any { textWidth(it) > itemWidth }
            }
            observer.observe(row)
            onDispose { observer.disconnect() }
        },
    ) {
        (shortItems.takeIf { useShort } ?: items).forEachIndexed { index, label ->
            PlainButton(
                onClick = { onSelect(index) },
                SwitcherItemStyle.toModifier().role("tab").ariaSelected(index == selectedIndex).ariaLabel(items[index]),
            ) { Text(label, Modifier.maxLines(1), tag = "span") }
        }
    }
}

private val measuringContext by lazy {
    (document.createElement("canvas") as HTMLCanvasElement).getContext("2d") as CanvasRenderingContext2D
}

/** The width of a text in the style of [Text1Style]. */
private fun textWidth(text: String): Double {
    measuringContext.font = "${window.getComputedStyle(document.documentElement!!).fontSize} 'JetBrains Sans'"
    return measuringContext.measureText(text).width
}

/** The browser's own: Kobweb's throws in Safari. */
@JsName("ResizeObserver")
external class NativeResizeObserver(onResize: () -> Unit) {
    fun observe(target: org.w3c.dom.Element)
    fun disconnect()
}
