package org.jetbrains.kotlinconf.site.components

import com.varabyte.kobweb.silk.style.CssLayer
import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.PointerEvents
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.css.TextDecorationLine
import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.navigation.Anchor
import com.varabyte.kobweb.navigation.BasePath
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.selectors.after
import com.varabyte.kobweb.silk.style.selectors.focusVisible
import com.varabyte.kobweb.silk.style.selectors.hover
import com.varabyte.kobweb.silk.style.toModifier
import kotlinx.browser.document
import org.jetbrains.compose.web.attributes.ButtonType
import org.jetbrains.compose.web.attributes.disabled
import org.jetbrains.compose.web.attributes.target
import org.jetbrains.compose.web.attributes.ATarget
import org.jetbrains.compose.web.attributes.type
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.A
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.ContentBuilder
import org.jetbrains.kotlinconf.site.theme.Palette
import org.w3c.dom.Element
import org.w3c.dom.HTMLAnchorElement
import org.w3c.dom.HTMLButtonElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.pointerevents.PointerEvent
import kotlin.js.json
import kotlin.math.hypot
import kotlin.math.max

// The styles others are built on are in a layer under theirs: in the same one, the order of the names decides

/** What reacts to the pointer as Compose's ripple: a veil when hovered or focused, a wave from where it is pressed. */
@CssLayer("component-styles")
val RippleStyle = CssStyle {
    base { Modifier.position(Position.Relative).overflow(Overflow.Hidden) }
    after {
        Modifier.content("").position(Position.Absolute).inset(0.px).pointerEvents(PointerEvents.None)
            .backgroundColor(com.varabyte.kobweb.compose.ui.graphics.Colors.Black).opacity(0)
            .transition(Transition.of("opacity", 15.ms))
    }
    (hover + after) { Modifier.opacity(0.08) }
    (focusVisible + after) { Modifier.opacity(0.1) }
}

/** What is pressed inside a [RippleStyle] without a wave of its own. */
fun Modifier.noRipple() = attrsModifier { attr("data-no-ripple", "") }

private const val WAVE_ALPHA = 0.1
private const val WAVE_MS = 225.0

/** Draws the waves of the [RippleStyle] elements, all from one listener. */
fun installRipples(enabled: () -> Boolean) {
    document.addEventListener("pointerdown", { event ->
        event as PointerEvent
        val host = (event.target as? Element)?.closest(".ripple, [data-no-ripple]") as? HTMLElement
        if (enabled() && event.button.toInt() == 0 && host != null && !host.hasAttribute("data-no-ripple")) {
            startWave(host, event)
        }
    })
}

private fun startWave(host: HTMLElement, event: PointerEvent) {
    val bounds = host.getBoundingClientRect()
    val endRadius = hypot(bounds.width, bounds.height) / 2 + 10
    val startRadius = max(bounds.width, bounds.height) * 0.3
    val wave = document.createElement("span") as HTMLElement
    wave.style.cssText = "position:absolute;pointer-events:none;border-radius:50%;background:#000;" +
        "width:${endRadius * 2}px;height:${endRadius * 2}px;left:${-endRadius}px;top:${-endRadius}px;opacity:$WAVE_ALPHA"
    host.appendChild(wave)

    val scale = startRadius / endRadius
    wave.asDynamic().animate(
        arrayOf(
            json("transform" to "translate(${event.clientX - bounds.left}px, ${event.clientY - bounds.top}px) scale($scale)"),
            json("transform" to "translate(${bounds.width / 2}px, ${bounds.height / 2}px) scale(1)"),
        ),
        json("duration" to WAVE_MS, "fill" to "forwards"),
    )
    wave.asDynamic().animate(arrayOf(json("opacity" to 0), json("opacity" to WAVE_ALPHA)), json("duration" to 75))

    val ends = listOf("pointerup", "pointercancel", "dragstart")
    lateinit var release: (org.w3c.dom.events.Event) -> Unit
    release = {
        ends.forEach { document.removeEventListener(it, release) }
        // The wave reaches its end before it fades
        val fade = wave.asDynamic().animate(
            arrayOf(json("opacity" to WAVE_ALPHA), json("opacity" to 0)),
            json("duration" to 150, "delay" to max(0.0, WAVE_MS - (it.timeStamp.toDouble() - event.timeStamp.toDouble())), "fill" to "forwards"),
        )
        fade.onfinish = { wave.remove() }
    }
    ends.forEach { document.addEventListener(it, release) }
}

@CssLayer("component-styles")
val LinkStyle = CssStyle.base {
    Modifier.display(DisplayStyle.Block).color(org.jetbrains.compose.web.css.Color.currentColor)
        .textDecorationLine(TextDecorationLine.None)
}

/** A link to a page of the site, through the router. */
@Composable
fun SiteLink(href: String, modifier: Modifier = Modifier, content: ContentBuilder<HTMLAnchorElement>) {
    Anchor(href, LinkStyle.toModifier().then(modifier).toAttrs(), content = content)
}

/** A link that does something else when it is simply clicked; it opens in a new tab as any other. */
@Composable
fun ActionLink(
    href: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: ContentBuilder<HTMLAnchorElement>,
) {
    A(BasePath.prependTo(href), LinkStyle.toModifier().then(modifier).toAttrs {
        onClick { event ->
            if (!event.ctrlKey && !event.metaKey && !event.shiftKey && !event.altKey) {
                event.preventDefault()
                onClick()
            }
        }
    }, content)
}

/** A link to another site, in a new tab. */
@Composable
fun ExternalLink(url: String, modifier: Modifier = Modifier, content: ContentBuilder<HTMLAnchorElement>) {
    A(url, LinkStyle.toModifier().then(modifier).toAttrs {
        target(ATarget.Blank)
        attr("rel", "noopener")
    }, content)
}

@CssLayer("component-styles")
val PlainButtonStyle = CssStyle.base {
    Modifier.display(DisplayStyle.Block).margin(0.px).padding(0.px)
        .border(0.px, LineStyle.None, Palette.PrimaryText.value())
        .backgroundColor(com.varabyte.kobweb.compose.ui.graphics.Colors.Transparent)
        .color(Palette.PrimaryText.value()).textAlign(TextAlign.Start)
}

/** A button without a look of its own. */
@Composable
fun PlainButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: ContentBuilder<HTMLButtonElement>,
) {
    Button(PlainButtonStyle.toModifier().then(modifier).toAttrs {
        type(ButtonType.Button)
        if (!enabled) disabled()
        onClick { onClick() }
    }, content)
}
