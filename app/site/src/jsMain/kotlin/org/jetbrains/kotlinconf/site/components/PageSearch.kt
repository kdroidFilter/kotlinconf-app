package org.jetbrains.kotlinconf.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.browser.uri.encodeURIComponent
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.core.rememberPageContext
import com.varabyte.kobweb.navigation.UpdateHistoryMode
import kotlinx.browser.window
import org.jetbrains.compose.web.css.*
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.theme.*

/**
 * The search of a page, in its address: opening it adds a step to the history, so that Back closes it; typing keeps the
 * address up to date.
 */
class PageSearch(val isOpen: Boolean, val text: String, val open: () -> Unit, val close: () -> Unit, val onText: (String) -> Unit)

private const val QUERY = "q"

@Composable
fun rememberPageSearch(route: String): PageSearch {
    val context = rememberPageContext()
    val query = context.route.queryParams[QUERY]
    var openedHere by rememberSaveable { mutableStateOf(false) }
    fun address(text: String) = "$route?$QUERY=${encodeURIComponent(text)}"
    return PageSearch(
        isOpen = query != null,
        text = query.orEmpty(),
        open = {
            openedHere = true
            context.router.navigateTo(address(""))
        },
        close = {
            if (openedHere) window.history.back() else context.router.navigateTo(route, UpdateHistoryMode.REPLACE)
            openedHere = false
        },
        onText = { context.router.navigateTo(address(it), UpdateHistoryMode.REPLACE) },
    )
}

/** Says how many results there are, aloud too. */
@Composable
fun ResultCount(text: String, modifier: Modifier = Modifier) {
    Text(text, Modifier.color(Palette.SecondaryText.value()).role("status").then(modifier), Text2Style)
}
