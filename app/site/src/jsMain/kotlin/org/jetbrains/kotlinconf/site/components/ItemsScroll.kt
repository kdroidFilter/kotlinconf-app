package org.jetbrains.kotlinconf.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.ui.modifiers.*
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.browser.window
import kotlinx.coroutines.delay
import org.jetbrains.compose.web.css.*
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.theme.*
import org.w3c.dom.DOMRect
import org.w3c.dom.HTMLCollection
import org.w3c.dom.HTMLElement
import org.w3c.dom.INSTANT
import org.w3c.dom.SMOOTH
import org.w3c.dom.ScrollBehavior
import org.w3c.dom.ScrollToOptions
import org.w3c.dom.events.Event

data class VisibleItems(val first: Int = 0, val firstOffset: Int = 0, val last: Int = -1)

/** Which children of [container] the window shows, under the page's header: what a `LazyListState` tells. */
class ItemsScroll {
    var container: HTMLElement? = null
        set(value) {
            observer.disconnect()
            field = value
            value?.let(observer::observe)
            update()
        }
    private val observer = NativeResizeObserver { keepFirst() }

    /** The first item on screen and its place in the page, from the header: a scroll doesn't change it. */
    private var anchor: Pair<HTMLElement, Double>? = null
    var visible by mutableStateOf(VisibleItems())
        private set

    private val top get() = headerBottom()
    private val bottom get() = window.innerHeight - if (WindowSize.isCompact) BottomBarSize else 0

    fun update() {
        val items = container?.children ?: return
        if (items.length == 0) return
        val top = top
        // The window scrolls by whole device pixels: less than one of an item is nothing
        val first = items.firstIndex { it.bottom >= top + 1 }.coerceAtMost(items.length - 1)
        val last = items.firstIndex { it.top >= bottom } - 1
        val element = items.item(first) as HTMLElement
        anchor = element to element.getBoundingClientRect().top - top + window.scrollY
        visible = VisibleItems(first, (top - items.item(first)!!.getBoundingClientRect().top).toInt(), last)
    }

    /** An item above that grows pushes nothing on screen, as in a `LazyColumn`; not all browsers do it by themselves. */
    private fun keepFirst() {
        // At the top, what comes above is to be seen
        anchor?.takeIf { window.scrollY > 0 }?.let { (element, place) ->
            val moved = element.getBoundingClientRect().top - top + window.scrollY - place
            if (element.isConnected && abs(moved) >= 1) {
                window.scrollBy(ScrollToOptions(top = moved, behavior = ScrollBehavior.INSTANT))
            }
        }
        update()
    }

    fun toTop() {
        window.scrollTo(ScrollToOptions(top = 0.0, behavior = ScrollBehavior.INSTANT))
        update()
    }

    /** Puts the item at the top; a [smooth] scroll returns once it is there. */
    suspend fun scrollTo(index: Int, smooth: Boolean) {
        val item = container?.children?.item(index) ?: return
        val target = window.scrollY + item.getBoundingClientRect().top - top
        val calm = window.matchMedia("(prefers-reduced-motion: reduce)").matches
        window.scrollTo(ScrollToOptions(top = target, behavior = if (smooth && !calm) ScrollBehavior.SMOOTH else ScrollBehavior.INSTANT))
        if (!smooth) return update()
        // Until it stops moving: Safari has no `scrollend`
        var last: Double
        do {
            last = window.scrollY
            delay(100.milliseconds)
        } while (window.scrollY != last)
    }

    /** The first index that fits, the items being in order. */
    private inline fun HTMLCollection.firstIndex(fits: (DOMRect) -> Boolean): Int {
        var low = 0
        var high = length
        while (low < high) {
            val middle = (low + high) / 2
            if (fits(item(middle)!!.getBoundingClientRect())) high = middle else low = middle + 1
        }
        return low
    }
}

private const val BottomBarSize = 49

@Composable
fun rememberItemsScroll(): ItemsScroll {
    val scroll = remember { ItemsScroll() }
    DisposableEffect(scroll) {
        var requested = false
        val listener: (Event) -> Unit = {
            if (!requested) {
                requested = true
                window.requestAnimationFrame {
                    requested = false
                    scroll.update()
                }
            }
        }
        window.addEventListener("scroll", listener)
        window.addEventListener("resize", listener)
        onDispose {
            window.removeEventListener("scroll", listener)
            window.removeEventListener("resize", listener)
        }
    }
    return scroll
}
