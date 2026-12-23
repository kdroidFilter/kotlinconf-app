package org.jetbrains.kotlinconf.site.components

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.withFrameMillis
import org.w3c.dom.HTMLElement
import org.w3c.dom.asList

/**
 * Draws a long list from what is on screen, then the rest a few items per frame, where a `LazyColumn` would wait for
 * the scroll: all at once, they hold the page for long. An item not drawn yet keeps its place, with its last height or
 * an estimate: [heights] outlives the page, so that coming back finds the same place.
 */
class ItemsDrawing(private val heights: MutableMap<Any, Double>) {
    private val drawn = mutableMapOf<Any, MutableState<Boolean>>()
    private var complete = false

    fun isDrawn(key: Any): Boolean = complete || stateOf(key).value

    fun height(key: Any, estimate: Double): Double = heights[key] ?: estimate

    private fun stateOf(key: Any) = drawn.getOrPut(key) { mutableStateOf(false) }

    /** Before the first frame: the items around [scrollY], or around the item [first] of the list. */
    fun <T> start(items: List<T>, key: (T) -> Any, estimate: (T) -> Double, scrollY: Double, first: Int) {
        var y = 0.0
        val atScroll = items.indexOfFirst { item ->
            y += height(key(item), estimate(item))
            y > scrollY
        }
        val start = (if (scrollY > 0) atScroll else first).coerceAtLeast(0)
        items.subList((start - 1).coerceAtLeast(0), (start + FIRST_ITEMS).coerceAtMost(items.size)).forEach { stateOf(key(it)).value = true }
    }

    /** The rest, downwards first. */
    suspend fun finish(keys: List<Any>, container: () -> HTMLElement?) {
        if (!complete) {
            val start = keys.indexOfFirst { stateOf(it).value }.coerceAtLeast(0)
            val left = keys.drop(start) + keys.take(start).reversed()
            left.filter { !stateOf(it).value }.chunked(ITEMS_PER_FRAME).forEach { items ->
                withFrameMillis { }
                items.forEach { stateOf(it).value = true }
            }
            complete = true
        }
        withFrameMillis { }
        val elements = container()?.children?.asList() ?: return
        if (elements.size == keys.size) keys.zip(elements) { key, element -> heights[key] = element.getBoundingClientRect().height }
    }

    private companion object {
        const val FIRST_ITEMS = 9
        const val ITEMS_PER_FRAME = 3
    }
}
