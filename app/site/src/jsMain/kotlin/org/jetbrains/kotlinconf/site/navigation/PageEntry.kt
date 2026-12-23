package org.jetbrains.kotlinconf.site.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import com.varabyte.kobweb.core.rememberPageContext
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.kotlinconf.site.components.NativeResizeObserver
import org.jetbrains.kotlinconf.site.di.LocalAppGraph
import org.w3c.dom.events.Event
import kotlin.reflect.KClass

/**
 * A page of the browser's history, with what it needs to come back as it was: its view models, its scroll position,
 * and its `rememberSaveable` values, kept under its [id].
 */
class PageEntry(val id: Int) : ViewModelStoreOwner {
    override val viewModelStore = ViewModelStore()
    var scrollY = 0.0
}

val LocalPageEntry = compositionLocalOf<PageEntry> { error("No PageEntry provided") }

private const val MAX_ENTRIES = 30

/** The pages of the history, the last ones seen at the end. */
private object PageEntries {
    private val byKey = linkedMapOf<String, PageEntry>()
    private var lastId = 0

    /** The browser gives a key to each entry of the history; without it, a page is known by its address. */
    private val currentKey: String
        get() = window.asDynamic().navigation?.currentEntry?.key as? String ?: window.location.pathname

    fun current(): PageEntry = (byKey.remove(currentKey) ?: PageEntry(++lastId)).also { byKey[currentKey] = it }

    /** The address changed within the page: a search, for example. */
    fun keepFor(entry: PageEntry) {
        byKey[currentKey] = entry
    }

    fun dropOld(onDrop: (PageEntry) -> Unit) {
        while (byKey.values.distinct().size > MAX_ENTRIES) {
            val oldest = byKey.values.first()
            byKey.entries.filter { it.value === oldest }.forEach { byKey.remove(it.key) }
            oldest.viewModelStore.clear()
            onDrop(oldest)
        }
    }
}

private val userScrolls = listOf("wheel", "touchmove", "keydown", "pointerdown")

/** Gives [content], the current page, its [PageEntry], and puts the scroll back where it was. */
@Composable
fun PageEntryScope(content: @Composable () -> Unit) {
    val route = rememberPageContext().route
    val entry = remember(route.path) { PageEntries.current() }
    val savedStates = rememberSaveableStateHolder()

    CompositionLocalProvider(LocalPageEntry provides entry) {
        savedStates.SaveableStateProvider(entry.id) { content() }
    }

    LaunchedEffect(route.path, route.queryParams) { PageEntries.keepFor(entry) }
    DisposableEffect(entry) {
        PageEntries.dropOld { savedStates.removeState(it.id) }
        window.history.asDynamic().scrollRestoration = "manual"
        val restored = entry.scrollY
        window.scrollTo(0.0, restored)
        // A page whose content comes some frames later is too short for it: again as it grows, before it is painted
        val growth = NativeResizeObserver { if (window.scrollY < restored) window.scrollTo(0.0, restored) }
        val stop: (Event) -> Unit = { growth.disconnect() }
        if (window.scrollY < restored) growth.observe(document.body!!)
        val timeout = window.setTimeout({ growth.disconnect() }, 1000)
        userScrolls.forEach { window.addEventListener(it, stop) }
        val listener: (Event) -> Unit = { entry.scrollY = window.scrollY }
        window.addEventListener("scroll", listener)
        onDispose {
            growth.disconnect()
            window.clearTimeout(timeout)
            userScrolls.forEach { window.removeEventListener(it, stop) }
            window.removeEventListener("scroll", listener)
        }
    }
}

/** A view model of the current page, which lives as long as the page is in the history. */
@Composable
inline fun <reified T : ViewModel> pageViewModel(): T {
    val entry = LocalPageEntry.current
    val factory = LocalAppGraph.current.metroViewModelFactory
    return remember(entry) { ViewModelProvider.create(entry, factory)[T::class] }
}

/** The same with a factory of its own, for a view model that takes parameters. */
@Composable
inline fun <reified T : ViewModel, reified F : ManualViewModelAssistedFactory> pageViewModel(
    key: String,
    crossinline create: F.() -> T,
): T {
    val entry = LocalPageEntry.current
    val factories = LocalAppGraph.current.metroViewModelFactory
    return remember(entry, key) {
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <VM : ViewModel> create(modelClass: KClass<VM>, extras: androidx.lifecycle.viewmodel.CreationExtras): VM =
                factories.createManuallyAssistedFactory(F::class)().create() as VM
        }
        ViewModelProvider.create(entry, factory)[key, T::class]
    }
}
