package org.jetbrains.kotlinconf.site.pages

import androidx.compose.runtime.remember
import com.varabyte.kobweb.silk.style.base
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.PageContext
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.screens.licenses.LicensesViewModel
import org.jetbrains.kotlinconf.screens.licenses.author
import org.jetbrains.kotlinconf.screens.licenses.licenseName
import org.jetbrains.kotlinconf.site.components.*
import org.jetbrains.kotlinconf.site.navigation.SiteRoutes
import org.jetbrains.kotlinconf.site.navigation.pageViewModel
import org.jetbrains.kotlinconf.site.resources.Icons
import org.jetbrains.kotlinconf.site.resources.Strings
import org.jetbrains.kotlinconf.site.theme.*

val LicenseCardStyle = CssStyle.base(extraModifier = { RippleStyle.toModifier() }) {
    Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).gap(4.px).padding(12.px).borderRadius(16.px)
        .backgroundColor(Palette.TileBackground.value()).color(Palette.PrimaryText.value())
}

@Page("/licenses")
@Composable
fun LicensesPage() {
    val viewModel = pageViewModel<LicensesViewModel>()
    val search = rememberPageSearch(SiteRoutes.LICENSES)
    val libraries by viewModel.licensesState.collectAsState()
    LaunchedEffect(search.text) { viewModel.setSearchText(search.text) }

    DocumentTitle(Strings.licensesTitle)
    SearchableHeader(
        searching = search.isOpen,
        title = {
            TitleBar(
                Strings.licensesTitle,
                start = { BackLink(SiteRoutes.ABOUT_APP) },
                end = { MenuButton(Icons.Search24, Strings.mainHeaderSearchHint, onClick = search.open) },
            )
        },
        search = { SearchBar(search.text, search.onText, search.close) },
    )
    Div(Modifier.display(DisplayStyle.Grid).gap(8.px).padding(12.px).toAttrs()) {
        if (search.isOpen) {
            ResultCount(Strings.licensesNumberOfResults(libraries.size), Modifier.margin(left = 12.px, right = 12.px, bottom = 4.px))
        }
        val motion = remember { ItemsMotion() }
        motion.Changes(remember(libraries) { libraries.map { it.library.uniqueId } }, keepFirst = false)
        Div(Modifier.display(DisplayStyle.Grid).gap(8.px).toAttrs(motion.ref)) {
            libraries.forEach { shown ->
                val library = shown.library
                key(library.uniqueId) {
                    SiteLink(SiteRoutes.license(library.licenseName), LicenseCardStyle.toModifier()) {
                        Row(Modifier.gap(8.px), verticalAlignment = Alignment.CenterVertically) {
                            Text(library.name, Modifier.flex(1, 1, 0.px), H3Style, "h2", shown.nameHighlights)
                            Text(library.artifactVersion.orEmpty(), Modifier.color(Palette.SecondaryText.value()).maxLines(1), Text2Style)
                        }
                        Text(library.author, Modifier.color(Palette.SecondaryText.value()), Text2Style, highlights = shown.authorHighlights)
                        Text(library.licenseName, style = Text2Style, highlights = shown.licenseHighlights)
                    }
                }
            }
        }
    }
}

@Page("/licenses/{name}")
@Composable
fun LicensePage(ctx: PageContext) {
    val name = ctx.route.params.getValue("name")
    val libraries by pageViewModel<LicensesViewModel>().licensesState.collectAsState()
    val text = libraries.firstOrNull { it.library.licenseName == name }?.library?.licenses?.firstOrNull()?.licenseContent
    SimplePage(name, SiteRoutes.LICENSES) {
        Text(text.orEmpty(), Modifier.color(Palette.SecondaryText.value()).preserveLines().margin(topBottom = 12.px), Text2Style)
    }
}
