package org.jetbrains.kotlinconf.site.components

import kotlin.js.json
import org.w3c.dom.HTMLImageElement
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import com.varabyte.kobweb.compose.css.CSSLengthOrPercentageNumericValue
import com.varabyte.kobweb.compose.css.ObjectFit
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.ariaHidden
import com.varabyte.kobweb.compose.ui.modifiers.ariaLabel
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.flexShrink
import com.varabyte.kobweb.compose.ui.modifiers.objectFit
import com.varabyte.kobweb.compose.ui.modifiers.role
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.navigation.BasePath
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Img
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.kotlinconf.site.resources.IconData

/** An icon of the color of the text around it. */
@Composable
fun Icon(
    icon: IconData,
    modifier: Modifier = Modifier,
    size: CSSLengthOrPercentageNumericValue = 24.px,
    label: String? = null,
) {
    key(icon) {
        Span(
            Modifier.display(DisplayStyle.Block).size(size).flexShrink(0)
                .then(if (label != null) Modifier.role("img").ariaLabel(label) else Modifier.ariaHidden())
                .then(modifier)
                .toAttrs {
                    ref { element ->
                        element.innerHTML = """<svg viewBox="${icon.viewBox}" width="100%" height="100%" """ +
                            """style="display:block">${icon.body}</svg>"""
                        onDispose { }
                    }
                },
        )
    }
}

/** A picture of the site's `images` folder. */
@Composable
fun LocalImage(name: String, modifier: Modifier = Modifier, alt: String = "") {
    Img(BasePath.prependTo("/images/$name"), alt, Modifier.display(DisplayStyle.Block).then(modifier).toAttrs())
}

/** One pixel of the picture on one of the screen, whatever its density, as Compose shows a picture without a size. */
fun Modifier.devicePixels(name: String) = attrsModifier {
    val url = BasePath.prependTo("/images/$name")
    attr("srcset", (1..4).joinToString { "$url ${it}x" })
}

/** A picture of the conference's servers, loaded when it comes near the screen. */
@Composable
fun NetworkImage(
    url: String,
    modifier: Modifier = Modifier,
    alt: String = "",
    fit: ObjectFit = ObjectFit.Contain,
    fadeIn: Boolean = false,
    onError: (() -> Unit)? = null,
) {
    Img(
        url, alt,
        Modifier.display(DisplayStyle.Block).objectFit(fit)
            .attrsModifier {
                attr("loading", "lazy")
                attr("decoding", "async")
                if (fadeIn) ref {
                    (it as HTMLImageElement).takeUnless { image -> image.complete }?.fadeInOnLoad()
                    onDispose { }
                }
                if (onError != null) addEventListener("error") { onError() }
            }
            .then(modifier)
            .toAttrs(),
    )
}

/** What is already in the browser's memory shows at once, as with Coil's `crossfade`. */
private fun HTMLImageElement.fadeInOnLoad() {
    style.opacity = "0"
    addEventListener("load", {
        style.opacity = ""
        asDynamic().animate(arrayOf(json("opacity" to 0), json("opacity" to 1)), json("fill" to "backwards", "duration" to 200))
    }, json("once" to true))
    addEventListener("error", { style.opacity = "" }, json("once" to true))
}
