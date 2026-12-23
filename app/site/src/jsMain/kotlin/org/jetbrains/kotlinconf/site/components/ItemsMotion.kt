package org.jetbrains.kotlinconf.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import kotlin.js.json
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.kotlinconf.site.theme.Motion
import org.jetbrains.compose.web.attributes.AttrsScope
import org.w3c.dom.DOMRect
import org.w3c.dom.HTMLElement
import org.w3c.dom.INSTANT
import org.w3c.dom.ScrollBehavior
import org.w3c.dom.ScrollToOptions

/** The children of a list, one per key in the same order. */
class ItemsMotion {
    var container: HTMLElement? = null
    private var keys: List<Any> = emptyList()

    /** For the list's element. */
    val ref: AttrsScope<HTMLElement>.() -> Unit = {
        ref {
            container = it
            onDispose { container = null }
        }
    }

    private class Shown(val key: Any, val element: HTMLElement, val bounds: DOMRect)

    /** The items on screen, before they change. */
    private fun shown(): List<Shown> {
        val top = headerBottom()
        val children = container?.children ?: return emptyList()
        return keys.take(children.length).mapIndexedNotNull { index, key ->
            val element = children.item(index) as HTMLElement
            val bounds = element.getBoundingClientRect()
            Shown(key, element, bounds).takeIf { bounds.bottom >= top + 1 && bounds.top < window.innerHeight }
        }
    }

    /**
     * What a `LazyColumn` of Compose does when its items change: the first one on screen stays where it is
     * ([keepFirst]), and as with `animateItem`, the others slide to their new place, appear or fade.
     * A change of [layout] moves them too: something opened above them.
     */
    @Composable
    fun Changes(newKeys: List<Any>, keepFirst: Boolean, layout: Any? = null) {
        val before = remember(newKeys, layout) { shown() }
        DisposableEffect(newKeys, layout) {
            keys = newKeys
            val list = container
            if (list != null && before.isNotEmpty()) {
                val now = before.associate { it.key to newKeys.indexOf(it.key) }
                if (keepFirst) {
                    val first = before.first()
                    (list.children.item(now.getValue(first.key)) as HTMLElement?)?.let {
                        val moved = it.getBoundingClientRect().top - first.bounds.top
                        window.scrollTo(ScrollToOptions(top = window.scrollY + moved, behavior = ScrollBehavior.INSTANT))
                    }
                }
                animate(list, before, now)
            }
            onDispose { }
        }
    }

    private fun animate(list: HTMLElement, before: List<Shown>, now: Map<Any, Int>) {
        if (window.matchMedia("(prefers-reduced-motion: reduce)").matches) return
        val known = before.associateBy { it.key }
        shownAfter(list).forEach { (key, element) ->
            val old = known[key]?.bounds
            if (old == null) {
                element.play(json("opacity" to 0), json("opacity" to 1))
            } else {
                val new = element.getBoundingClientRect()
                val (x, y) = old.left - new.left to old.top - new.top
                if (x != 0.0 || y != 0.0) element.play(json("translate" to "${x}px ${y}px"), json("translate" to "0 0"))
            }
        }
        before.filter { now[it.key] == -1 }.forEach { gone ->
            // Compose has let go of the element: it comes back over the page for the time of its exit
            gone.element.style.cssText = "position:fixed;pointer-events:none;margin:0;" +
                "left:${gone.bounds.left}px;top:${gone.bounds.top}px;width:${gone.bounds.width}px"
            gone.element.setAttribute("aria-hidden", "true")
            gone.element.setAttribute("inert", "")
            list.parentElement!!.appendChild(gone.element)
            val exit = gone.element.play(json("opacity" to 1), json("opacity" to 0))
            exit.onfinish = { gone.element.remove() }
        }
    }

    private fun shownAfter(list: HTMLElement): List<Pair<Any, HTMLElement>> =
        keys.mapIndexedNotNull { index, key ->
            val element = list.children.item(index) as HTMLElement? ?: return@mapIndexedNotNull null
            val bounds = element.getBoundingClientRect()
            (key to element).takeIf { bounds.bottom > 0 && bounds.top < window.innerHeight }
        }

    private fun HTMLElement.play(from: Any, to: Any): dynamic {
        val spring = Motion.MediumLow
        return asDynamic().animate(arrayOf(from, to), json("fill" to "backwards", "duration" to spring.milliseconds, "easing" to spring.easing))
    }
}

/** Where the page starts, under its header. */
fun headerBottom(): Double = document.querySelector("header")?.getBoundingClientRect()?.bottom ?: 0.0
