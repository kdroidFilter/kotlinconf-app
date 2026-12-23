package org.jetbrains.kotlinconf.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.modifiers.rotate
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.resources.IconData
import org.jetbrains.kotlinconf.site.resources.Icons
import org.jetbrains.kotlinconf.site.theme.*

/** A radius that makes ends round whatever the height. */
val PillRadius = 999.px

val ButtonStyle = CssStyle(extraModifier = { RippleStyle.toModifier() }) {
    base {
        Modifier
            .display(DisplayStyle.Flex).alignItems(AlignItems.Center).justifyContent(JustifyContent.Center)
            .minHeight(56.px).padding(leftRight = 32.px).borderRadius(PillRadius).textAlign(TextAlign.Center)
            .border(1.px, LineStyle.Solid, Palette.StrokeHalf.value())
            .transition(*Motion.Default.on("background-color", "border-color", "color", "opacity"))
    }
    cssRule(".primary") {
        Modifier.color(Brand.White).backgroundColor(Brand.Primary).border { color(Colors.Transparent) }
    }
    cssRule(":disabled") { Modifier.opacity(0.5) }
}

@Composable
fun Button(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    enabled: Boolean = true,
) {
    PlainButton(
        onClick,
        ButtonStyle.toModifier().thenIf(primary) { Modifier.classNames("primary") }.then(modifier),
        enabled,
    ) { Text(label, tag = "span") }
}

/** A text and the icon of what it does. */
@Composable
fun ActionContent(label: String, icon: IconData, large: Boolean, iconRotation: Int = 0) {
    Row(Modifier.gap(8.px), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.maxLines(1), if (large) H3Style else H4Style, tag = "span")
        Icon(icon, Modifier.rotate(iconRotation.deg).transition(*Motion.Default.on("rotate")), if (large) 24.px else 20.px)
    }
}

val ActionStyle = CssStyle {
    base { Modifier.transition(*Motion.Default.on("color")) }
    cssRule(":disabled") { Modifier.color(Palette.NoteText.value()) }
}

@Composable
fun Action(
    label: String,
    icon: IconData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    large: Boolean = true,
    enabled: Boolean = true,
    iconRotation: Int = 0,
) {
    PlainButton(onClick, ActionStyle.toModifier().then(modifier), enabled) {
        ActionContent(label, icon, large, iconRotation)
    }
}

val OverlayButtonStyle = CssStyle(extraModifier = { RippleStyle.toModifier() }) {
    base {
        Modifier
            .display(DisplayStyle.Flex).alignItems(AlignItems.Center).justifyContent(JustifyContent.Center)
            .minHeight(48.px).minWidth(48.px).borderRadius(PillRadius)
            .border(1.px, LineStyle.Solid, Palette.StrokeHalf.value())
            .backgroundColor(Palette.MainBackground.value()).color(Palette.PrimaryText.value())
            .transition(*Motion.Default.on("border-color", "color"))
    }
    cssRule(":disabled") {
        Modifier.color(Palette.PlaceholderText.value()).border { color(Palette.StrokePale.value()) }
    }
}

/** A round button over the content. */
@Composable
fun OverlayIconButton(icon: IconData, label: String, enabled: Boolean, onClick: () -> Unit) {
    PlainButton(onClick, OverlayButtonStyle.toModifier().ariaLabel(label), enabled) { Icon(icon) }
}

val PageMenuItemStyle = CssStyle.base(extraModifier = { RippleStyle.toModifier() }) {
    Modifier
        .display(DisplayStyle.Flex).alignItems(AlignItems.Center).width(100.percent)
        .padding(16.px).borderRadius(16.px)
        .backgroundColor(Palette.TileBackground.value()).color(Palette.PrimaryText.value())
}

/** A line that leads to a page: of the site for a path, or of another one. */
@Composable
fun PageMenuItem(
    label: String,
    href: String,
    modifier: Modifier = Modifier,
    image: String? = null,
) {
    val external = !href.startsWith("/")
    val style = PageMenuItemStyle.toModifier().then(modifier)
    val content = @Composable {
        if (image != null) LocalImage(image, Modifier.size(24.px).margin(right = 8.px))
        Text(label, Modifier.flexGrow(1), H3Style, tag = "span")
        Icon(if (external) Icons.ArrowUpRight24 else Icons.ArrowRight24)
    }
    if (external) ExternalLink(href, style) { content() } else SiteLink(href, style) { content() }
}
