package org.jetbrains.kotlinconf.site.components

import com.varabyte.kobweb.silk.style.toModifier
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.CssLayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import kotlinx.browser.document
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.theme.*

/** Names the page in the tab of the browser and in its history. */
@Composable
fun DocumentTitle(title: String) {
    LaunchedEffect(title) { document.title = if (title == SITE_NAME) title else "$title · $SITE_NAME" }
}

private const val SITE_NAME = "KotlinConf"

/** One column where the margins of two blocks add up, as the paddings of Compose do, instead of collapsing. */
@CssLayer("component-styles")
val SumMarginsStyle = CssStyle.base {
    Modifier.display(DisplayStyle.Grid).gridTemplateColumns { minmax(0.px, 1.fr) }
}

/** A page under a section: its title, a way back, and one column. */
@Composable
fun SimplePage(title: String, parent: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    DocumentTitle(title)
    BackHeader(title, parent)
    Div(SumMarginsStyle.toModifier().padding(leftRight = 12.px).then(modifier).toAttrs()) { content() }
}
