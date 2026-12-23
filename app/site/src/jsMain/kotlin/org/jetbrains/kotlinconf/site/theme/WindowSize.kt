package org.jetbrains.kotlinconf.site.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.silk.style.StyleScope
import kotlinx.browser.window
import org.jetbrains.compose.web.css.CSSMediaQuery
import org.w3c.dom.events.Event

/**
 * The window sizes of the app, as media queries: the layout is right in the exported HTML, before the script.
 * Everything else is compact, a phone's.
 */
object WindowSize {
    private const val MEDIUM = "(min-width: 600.02px) and (min-height: 480px)"
    private const val LARGE = "(min-width: 1200.02px) and (min-height: 600px)"

    val MediumUp = CSSMediaQuery.Raw(MEDIUM)
    val Large = CSSMediaQuery.Raw(LARGE)

    val isCompact get() = !window.matchMedia(MEDIUM).matches

    /** For what is only composed at a size, once the data is there. */
    @Composable
    fun isLarge(): Boolean = rememberMediaQuery(LARGE).value
}

fun StyleScope.mediumUp(createModifier: () -> Modifier) = cssRule(WindowSize.MediumUp, createModifier)
fun StyleScope.large(createModifier: () -> Modifier) = cssRule(WindowSize.Large, createModifier)

@Composable
fun rememberMediaQuery(query: String): State<Boolean> {
    val list = remember(query) { window.matchMedia(query) }
    val matches = remember(list) { mutableStateOf(list.matches) }
    DisposableEffect(list) {
        val listener: (Event) -> Unit = { matches.value = list.matches }
        list.addEventListener("change", listener)
        onDispose { list.removeEventListener("change", listener) }
    }
    return matches
}
