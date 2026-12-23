package org.jetbrains.kotlinconf.site.theme

import com.varabyte.kobweb.silk.init.InitSilk
import com.varabyte.kobweb.silk.init.InitSilkContext
import com.varabyte.kobweb.silk.init.registerStyleBase
import com.varabyte.kobweb.silk.setStyleFor
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.silk.style.animation.Keyframes
import kotlinx.browser.document
import kotlinx.coroutines.await
import org.w3c.dom.HTMLElement
import kotlin.js.Promise

val ThemeLeaveKeyframes = Keyframes {
    from { Modifier.styleModifier { property("clip-path", "inset(0)") } }
    to { Modifier.styleModifier { property("clip-path", "inset(100% 0 0 0)") } }
}

private const val SWITCHING = "switching-theme"

@InitSilk
fun initThemeTransition(ctx: InitSilkContext) {
    // The picture of the old theme leaves towards the bottom, over the new one
    ctx.stylesheet.registerStyleBase(".$SWITCHING::view-transition-old(root)") {
        Modifier.styleModifier {
            property("animation", "theme-leave 500ms cubic-bezier(0.5, 1, 0.89, 1) both")
            property("mix-blend-mode", "normal")
            property("z-index", 1)
        }
    }
    ctx.stylesheet.registerStyleBase(".$SWITCHING::view-transition-new(root)") {
        Modifier.styleModifier {
            property("animation", "none")
            property("mix-blend-mode", "normal")
        }
    }
}

/** Shows [mode] under the picture of the page as it was, which leaves. Without view transitions, does nothing. */
suspend fun switchThemeWithTransition(mode: ColorMode) {
    if (document.asDynamic().startViewTransition == undefined) return
    val root = document.documentElement as HTMLElement
    root.classList.add(SWITCHING)
    // The page is frozen in this callback, without a frame for a recomposition: the class is set directly
    val transition = document.asDynamic().startViewTransition { root.setStyleFor(mode) }
    transition.finished.unsafeCast<Promise<Unit>>().then { root.classList.remove(SWITCHING) }
    transition.updateCallbackDone.unsafeCast<Promise<Unit>>().await()
}
